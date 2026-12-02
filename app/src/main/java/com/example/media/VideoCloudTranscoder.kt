package com.example.media

import android.graphics.SurfaceTexture
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLExt
import android.opengl.EGLSurface
import android.opengl.GLES11Ext
import android.opengl.GLES20
import android.opengl.Matrix
import android.view.Surface
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.roundToInt

/**
 * Hardware-friendly MP4 transcoder that compresses large (<30s) phone videos
 * down to fit inside Firestore's ~13.5 MB chunk budget while the full-resolution
 * original stays stored on the uploader's local device storage.
 */
object VideoCloudTranscoder {

    fun transcodeToCloudFit(
        inputFile: File,
        outputFile: File,
        targetMaxBytes: Long,
        durationSeconds: Int
    ): Result<File> = runCatching {
        if (outputFile.exists()) outputFile.delete()

        val retriever = MediaMetadataRetriever()
        var rotationDegrees = 0
        var srcWidth = 640
        var srcHeight = 360
        try {
            retriever.setDataSource(inputFile.absolutePath)
            rotationDegrees = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION
            )?.toIntOrNull() ?: 0
            srcWidth = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH
            )?.toIntOrNull() ?: 640
            srcHeight = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT
            )?.toIntOrNull() ?: 360
        } finally {
            runCatching { retriever.release() }
        }

        val maxDim = 640
        val scale = minOf(maxDim.toFloat() / srcWidth.coerceAtLeast(1), maxDim.toFloat() / srcHeight.coerceAtLeast(1), 1f)
        val outWidth = (((srcWidth * scale).roundToInt()).coerceAtLeast(16) / 16) * 16
        val outHeight = (((srcHeight * scale).roundToInt()).coerceAtLeast(16) / 16) * 16

        // Leave generous room (~20%) for audio + MP4 container overhead
        val safeTargetBits = ((targetMaxBytes * 8L) * 78L) / 100L
        val audioBitrateAllowance = 96_000L
        val durSec = durationSeconds.coerceIn(1, 30).toLong()
        val videoBitrate = ((safeTargetBits / durSec) - audioBitrateAllowance)
            .toInt()
            .coerceIn(320_000, 1_800_000)

        val extractor = MediaExtractor()
        extractor.setDataSource(inputFile.absolutePath)

        var videoTrackIndex = -1
        var audioTrackIndex = -1
        var videoFormat: MediaFormat? = null
        var audioFormat: MediaFormat? = null

        for (i in 0 until extractor.trackCount) {
            val fmt = extractor.getTrackFormat(i)
            val mime = fmt.getString(MediaFormat.KEY_MIME) ?: continue
            if (mime.startsWith("video/") && videoTrackIndex == -1) {
                videoTrackIndex = i
                videoFormat = fmt
            } else if (mime.startsWith("audio/") && audioTrackIndex == -1) {
                audioTrackIndex = i
                audioFormat = fmt
            }
        }

        require(videoTrackIndex != -1 && videoFormat != null) { "No video track found" }

        val muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        if (rotationDegrees in setOf(90, 180, 270)) {
            muxer.setOrientationHint(rotationDegrees)
        }

        var encoder: MediaCodec? = null
        var decoder: MediaCodec? = null
        var eglHelper: EglSurfaceTranscodeHelper? = null
        var muxerStarted = false
        var muxVideoTrack = -1
        var muxAudioTrack = -1

        try {
            val encodeFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, outWidth, outHeight).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, videoBitrate)
                setInteger(MediaFormat.KEY_FRAME_RATE, 24)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
            }

            encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            encoder.configure(encodeFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val encoderInputSurface = encoder.createInputSurface()
            encoder.start()

            eglHelper = EglSurfaceTranscodeHelper(encoderInputSurface)
            val decoderOutputSurface = eglHelper.createDecoderSurface()

            val inMime = videoFormat.getString(MediaFormat.KEY_MIME)!!
            decoder = MediaCodec.createDecoderByType(inMime)
            decoder.configure(videoFormat, decoderOutputSurface, null, 0)
            decoder.start()

            // Try adding audio track directly if compatible with MP4 muxer (AAC/mp4a)
            val audioMime = audioFormat?.getString(MediaFormat.KEY_MIME)
            val canCopyAudio = audioTrackIndex != -1 && audioFormat != null &&
                (audioMime == MediaFormat.MIMETYPE_AUDIO_AAC || audioMime?.startsWith("audio/mp4") == true)

            extractor.selectTrack(videoTrackIndex)

            val decInfo = MediaCodec.BufferInfo()
            val encInfo = MediaCodec.BufferInfo()
            var inputDone = false
            var decodeDone = false
            var encodeDone = false

            // Only start muxer once both video format and optional audio track are registered.
            // If we don't have audio, start as soon as video INFO_OUTPUT_FORMAT_CHANGED fires.
            val pendingAudioCopy = canCopyAudio

            while (!encodeDone) {
                if (!inputDone) {
                    val inIdx = decoder.dequeueInputBuffer(10_000)
                    if (inIdx >= 0) {
                        val buf = decoder.getInputBuffer(inIdx)!!
                        val sampleSize = extractor.readSampleData(buf, 0)
                        if (sampleSize < 0) {
                            decoder.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            decoder.queueInputBuffer(inIdx, 0, sampleSize, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }

                if (!decodeDone) {
                    val outIdx = decoder.dequeueOutputBuffer(decInfo, 10_000)
                    when {
                        outIdx >= 0 -> {
                            val doRender = decInfo.size != 0
                            decoder.releaseOutputBuffer(outIdx, doRender)
                            if (doRender) {
                                eglHelper.awaitNewFrameAndDraw()
                                eglHelper.setPresentationTime(decInfo.presentationTimeUs * 1000L)
                                eglHelper.swapBuffers()
                            }
                            if ((decInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                decodeDone = true
                                encoder.signalEndOfInputStream()
                            }
                        }
                    }
                }

                var draining = true
                while (draining) {
                    val encIdx = encoder.dequeueOutputBuffer(encInfo, 10_000)
                    when {
                        encIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> draining = false
                        encIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            check(!muxerStarted) { "Muxer already started" }
                            muxVideoTrack = muxer.addTrack(encoder.outputFormat)
                            if (pendingAudioCopy && audioFormat != null) {
                                muxAudioTrack = runCatching { muxer.addTrack(audioFormat) }.getOrDefault(-1)
                            }
                            muxer.start()
                            muxerStarted = true
                        }
                        encIdx >= 0 -> {
                            val encodedBuf = encoder.getOutputBuffer(encIdx)!!
                            if ((encInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                                encInfo.size = 0
                            }
                            if (encInfo.size != 0 && muxerStarted) {
                                encodedBuf.position(encInfo.offset)
                                encodedBuf.limit(encInfo.offset + encInfo.size)
                                muxer.writeSampleData(muxVideoTrack, encodedBuf, encInfo)
                            }
                            encoder.releaseOutputBuffer(encIdx, false)
                            if ((encInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                encodeDone = true
                                draining = false
                            }
                        }
                    }
                }
            }

            // Copy audio track samples if compatible and muxer started
            if (muxerStarted && muxAudioTrack != -1 && audioTrackIndex != -1) {
                extractor.unselectTrack(videoTrackIndex)
                extractor.selectTrack(audioTrackIndex)
                extractor.seekTo(0L, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
                val audioBuf = ByteBuffer.allocate(256 * 1024)
                val audioInfo = MediaCodec.BufferInfo()
                while (true) {
                    val sampleSize = extractor.readSampleData(audioBuf, 0)
                    if (sampleSize < 0) break
                    val pts = extractor.sampleTime
                    if (pts > (durSec + 1) * 1_000_000L) break
                    audioInfo.offset = 0
                    audioInfo.size = sampleSize
                    audioInfo.presentationTimeUs = pts
                    audioInfo.flags = extractor.sampleFlags
                    muxer.writeSampleData(muxAudioTrack, audioBuf, audioInfo)
                    extractor.advance()
                }
            }

            require(muxerStarted && outputFile.exists() && outputFile.length() > 0L) {
                "Transcode produced empty file"
            }
            outputFile
        } finally {
            runCatching { decoder?.stop(); decoder?.release() }
            runCatching { encoder?.stop(); encoder?.release() }
            runCatching { eglHelper?.release() }
            runCatching { if (muxerStarted) muxer.stop() }
            runCatching { muxer.release() }
            runCatching { extractor.release() }
        }
    }

    private class EglSurfaceTranscodeHelper(encoderSurface: Surface) : SurfaceTexture.OnFrameAvailableListener {
        private var eglDisplay: EGLDisplay = EGL14.EGL_NO_DISPLAY
        private var eglContext: EGLContext = EGL14.EGL_NO_CONTEXT
        private var eglSurface: EGLSurface = EGL14.EGL_NO_SURFACE
        private var surfaceTexture: SurfaceTexture? = null
        private var decoderSurface: Surface? = null

        private val frameSyncObject = Object()
        private var frameAvailable = false

        private var textureId = 0
        private var programId = 0
        private var mvpMatrixHandle = 0
        private var stMatrixHandle = 0
        private var posHandle = 0
        private var texHandle = 0

        private val mvpMatrix = FloatArray(16)
        private val stMatrix = FloatArray(16)
        private val triangleVertices: FloatBuffer

        init {
            val verticesData = floatArrayOf(
                -1.0f, -1.0f, 0f, 0f, 0f,
                1.0f, -1.0f, 0f, 1f, 0f,
                -1.0f, 1.0f, 0f, 0f, 1f,
                1.0f, 1.0f, 0f, 1f, 1f
            )
            triangleVertices = ByteBuffer.allocateDirect(verticesData.size * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer()
                .apply {
                    put(verticesData)
                    position(0)
                }

            eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
            require(eglDisplay != EGL14.EGL_NO_DISPLAY) { "Unable to get EGL14 display" }
            val version = IntArray(2)
            require(EGL14.eglInitialize(eglDisplay, version, 0, version, 1)) { "Unable to initialize EGL14" }

            val attribList = intArrayOf(
                EGL14.EGL_RED_SIZE, 8,
                EGL14.EGL_GREEN_SIZE, 8,
                EGL14.EGL_BLUE_SIZE, 8,
                EGL14.EGL_ALPHA_SIZE, 8,
                EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                0x3142, 1, // EGL_RECORDABLE_ANDROID
                EGL14.EGL_NONE
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfigs = IntArray(1)
            require(EGL14.eglChooseConfig(eglDisplay, attribList, 0, configs, 0, 1, numConfigs, 0)) {
                "Unable to choose EGL config"
            }

            val contextAttribs = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE)
            eglContext = EGL14.eglCreateContext(eglDisplay, configs[0], EGL14.EGL_NO_CONTEXT, contextAttribs, 0)
            require(eglContext != EGL14.EGL_NO_CONTEXT) { "Failed to create EGL context" }

            val surfaceAttribs = intArrayOf(EGL14.EGL_NONE)
            eglSurface = EGL14.eglCreateWindowSurface(eglDisplay, configs[0], encoderSurface, surfaceAttribs, 0)
            require(eglSurface != EGL14.EGL_NO_SURFACE) { "Failed to create EGL window surface" }

            require(EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)) {
                "eglMakeCurrent failed"
            }
            initGlShader()
        }

        private fun initGlShader() {
            val vertexShader = """
                uniform mat4 uMVPMatrix;
                uniform mat4 uSTMatrix;
                attribute vec4 aPosition;
                attribute vec4 aTextureCoord;
                varying vec2 vTextureCoord;
                void main() {
                    gl_Position = uMVPMatrix * aPosition;
                    vTextureCoord = (uSTMatrix * aTextureCoord).xy;
                }
            """.trimIndent()

            val fragmentShader = """
                #extension GL_OES_EGL_image_external : require
                precision mediump float;
                varying vec2 vTextureCoord;
                uniform samplerExternalOES sTexture;
                void main() {
                    gl_FragColor = texture2D(sTexture, vTextureCoord);
                }
            """.trimIndent()

            val vs = loadShader(GLES20.GL_VERTEX_SHADER, vertexShader)
            val fs = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentShader)
            programId = GLES20.glCreateProgram()
            GLES20.glAttachShader(programId, vs)
            GLES20.glAttachShader(programId, fs)
            GLES20.glLinkProgram(programId)

            posHandle = GLES20.glGetAttribLocation(programId, "aPosition")
            texHandle = GLES20.glGetAttribLocation(programId, "aTextureCoord")
            mvpMatrixHandle = GLES20.glGetUniformLocation(programId, "uMVPMatrix")
            stMatrixHandle = GLES20.glGetUniformLocation(programId, "uSTMatrix")

            val textures = IntArray(1)
            GLES20.glGenTextures(1, textures, 0)
            textureId = textures[0]
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, textureId)
            GLES20.glTexParameterf(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR.toFloat())
            GLES20.glTexParameterf(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR.toFloat())
            GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
            GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        }

        private fun loadShader(type: Int, source: String): Int {
            val shader = GLES20.glCreateShader(type)
            GLES20.glShaderSource(shader, source)
            GLES20.glCompileShader(shader)
            return shader
        }

        fun createDecoderSurface(): Surface {
            val st = SurfaceTexture(textureId)
            st.setOnFrameAvailableListener(this)
            surfaceTexture = st
            val surf = Surface(st)
            decoderSurface = surf
            return surf
        }

        override fun onFrameAvailable(st: SurfaceTexture?) {
            synchronized(frameSyncObject) {
                frameAvailable = true
                frameSyncObject.notifyAll()
            }
        }

        fun awaitNewFrameAndDraw() {
            synchronized(frameSyncObject) {
                val deadline = System.currentTimeMillis() + 2_500L
                while (!frameAvailable) {
                    val waitMs = (deadline - System.currentTimeMillis()).coerceAtLeast(1L)
                    frameSyncObject.wait(waitMs)
                    if (!frameAvailable && System.currentTimeMillis() >= deadline) {
                        error("Timed out waiting for video frame")
                    }
                }
                frameAvailable = false
            }

            val st = surfaceTexture ?: return
            st.updateTexImage()
            st.getTransformMatrix(stMatrix)

            GLES20.glClearColor(0f, 0f, 0f, 1f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
            GLES20.glUseProgram(programId)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, textureId)

            triangleVertices.position(0)
            GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, 20, triangleVertices)
            GLES20.glEnableVertexAttribArray(posHandle)

            triangleVertices.position(3)
            GLES20.glVertexAttribPointer(texHandle, 2, GLES20.GL_FLOAT, false, 20, triangleVertices)
            GLES20.glEnableVertexAttribArray(texHandle)

            Matrix.setIdentityM(mvpMatrix, 0)
            GLES20.glUniformMatrix4fv(mvpMatrixHandle, 1, false, mvpMatrix, 0)
            GLES20.glUniformMatrix4fv(stMatrixHandle, 1, false, stMatrix, 0)

            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
            GLES20.glFinish()
        }

        fun setPresentationTime(nsecs: Long) {
            EGLExt.eglPresentationTimeANDROID(eglDisplay, eglSurface, nsecs)
        }

        fun swapBuffers() {
            EGL14.eglSwapBuffers(eglDisplay, eglSurface)
        }

        fun release() {
            runCatching { decoderSurface?.release() }
            runCatching { surfaceTexture?.release() }
            if (eglDisplay != EGL14.EGL_NO_DISPLAY) {
                EGL14.eglMakeCurrent(eglDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
                if (eglSurface != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(eglDisplay, eglSurface)
                if (eglContext != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(eglDisplay, eglContext)
                EGL14.eglReleaseThread()
                EGL14.eglTerminate(eglDisplay)
            }
            eglDisplay = EGL14.EGL_NO_DISPLAY
            eglContext = EGL14.EGL_NO_CONTEXT
            eglSurface = EGL14.EGL_NO_SURFACE
        }
    }
}
