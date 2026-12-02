package com.example.ui.components

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.media.LocalAmbienceEngine
import com.example.media.VideoCloudTranscoder
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.KandyanGold
import com.example.ui.theme.KandyanGoldBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.WarmSandInk
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.ceil

data class PreparedVideoPayload(
    val mimeType: String,
    val durationSeconds: Int,
    val previewData: String,
    val chunks: List<String>,
    val localFilePath: String,
    val originalSizeBytes: Long
)

data class PreparedMp3Payload(
    val mimeType: String,
    val chunks: List<String>
)

private const val MEDIA_CHUNK_SIZE = 480_000
private const val MAX_MEDIA_CHUNKS = 38
private const val MAX_RAW_CLOUD_BYTES = 13_500_000L
private const val MAX_RAW_AUDIO_BYTES = 8_500_000
private const val MAX_VIDEO_DURATION_MS = 30_500L

fun formatFileSizeMb(bytes: Long): String {
    if (bytes <= 0L) return ""
    val mb = bytes.toDouble() / (1024.0 * 1024.0)
    return if (mb >= 0.1) {
        String.format(Locale.US, "%.1f MB", mb)
    } else {
        "${(bytes / 1024L).coerceAtLeast(1L)} KB"
    }
}

fun compressBitmapToHdDataUri(
    bitmap: Bitmap,
    maxDimPx: Int = 1280,
    maxChars: Int = 650_000
): String? {
    return runCatching {
        val ratio = minOf(maxDimPx.toFloat() / bitmap.width, maxDimPx.toFloat() / bitmap.height, 1f)
        val scaled = if (ratio < 1f) {
            Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * ratio).toInt().coerceAtLeast(1),
                (bitmap.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        } else {
            bitmap
        }

        var quality = 88
        var encoded: String
        do {
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            encoded = "data:image/jpeg;base64,$b64"
            quality -= 10
        } while (encoded.length > maxChars && quality >= 38)

        if (scaled !== bitmap) scaled.recycle()
        encoded.takeIf { it.length <= maxChars }
    }.getOrNull()
}

fun compressPickedImageToHdDataUri(
    context: Context,
    uri: Uri,
    maxDimPx: Int = 1280,
    maxChars: Int = 650_000
): String? {
    return runCatching {
        val resolver = context.contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val origW = boundsOpts.outWidth
        val origH = boundsOpts.outHeight
        if (origW <= 0 || origH <= 0) return null

        var sample = 1
        while ((origW / sample) > maxDimPx * 2 || (origH / sample) > maxDimPx * 2) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

        val result = compressBitmapToHdDataUri(decoded, maxDimPx = maxDimPx, maxChars = maxChars)
        decoded.recycle()
        result
    }.getOrNull()
}

fun prepareOriginalVideoForUpload(
    context: Context,
    uri: Uri,
    isSinhala: Boolean
): Result<PreparedVideoPayload> {
    return runCatching {
        val localVideosDir = File(context.filesDir, "jahuta_videos").apply { mkdirs() }
        val pendingFile = File(localVideosDir, "pending_${System.currentTimeMillis()}.mp4")

        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(pendingFile).use { output ->
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    output.write(buffer, 0, read)
                }
                output.flush()
            }
        } ?: throw IllegalStateException("Could not read selected video file")

        val originalSizeBytes = pendingFile.length()
        if (originalSizeBytes <= 0L) {
            pendingFile.delete()
            throw IllegalStateException("Selected video file is empty")
        }

        val retriever = MediaMetadataRetriever()
        val durationMs: Long
        val previewData: String
        try {
            retriever.setDataSource(pendingFile.absolutePath)
            val durStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            durationMs = durStr?.toLongOrNull() ?: 0L
            if (durationMs > MAX_VIDEO_DURATION_MS) {
                pendingFile.delete()
                throw IllegalArgumentException(
                    if (isSinhala) {
                        "වීඩියෝව තත්පර 30කට වඩා දිග වැඩිය (${(durationMs / 1000)}s). කරුණාකර තත්පර 30 හෝ ඊට අඩු වීඩියෝවක් තෝරන්න."
                    } else {
                        "Video is longer than 30 seconds (${durationMs / 1000}s). Please choose a 30s or shorter clip."
                    }
                )
            }
            val frame = retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            previewData = if (frame != null) {
                val thumb = compressBitmapToHdDataUri(frame, maxDimPx = 720, maxChars = 160_000)
                frame.recycle()
                thumb ?: "data:image/jpeg;base64,/9j/4AAQ"
            } else {
                "data:image/jpeg;base64,/9j/4AAQ"
            }
        } catch (t: Throwable) {
            pendingFile.delete()
            throw t
        } finally {
            runCatching { retriever.release() }
        }

        val durSec = ceil(durationMs / 1000.0).toInt().coerceIn(1, 30)
        var tempCompressedFile: File? = null
        val cloudSourceFile: File = if (originalSizeBytes <= MAX_RAW_CLOUD_BYTES) {
            pendingFile
        } else {
            val tempOut = File(context.cacheDir, "compressed_cloud_${System.currentTimeMillis()}.mp4")
            val transcoded = VideoCloudTranscoder.transcodeToCloudFit(
                inputFile = pendingFile,
                outputFile = tempOut,
                targetMaxBytes = MAX_RAW_CLOUD_BYTES,
                durationSeconds = durSec
            ).getOrElse { err ->
                tempOut.delete()
                pendingFile.delete()
                throw IllegalArgumentException(
                    if (isSinhala) {
                        "වීඩියෝව දුරකථනයේ සුරකින නමුත් සම්පීඩනය අසාර්ථක විය (${err.localizedMessage ?: "codec"})."
                    } else {
                        "Could not compress oversized video for sharing (${err.localizedMessage ?: "codec"})."
                    }
                )
            }
            tempCompressedFile = transcoded
            transcoded
        }

        try {
            if (cloudSourceFile.length() > MAX_RAW_CLOUD_BYTES) {
                pendingFile.delete()
                throw IllegalArgumentException(
                    if (isSinhala) {
                        "සම්පීඩනයෙන් පසුවත් වීඩියෝව ක්ලවුඩ් සීමාව (13.5 MB) ඉක්මවයි."
                    } else {
                        "Compressed video still exceeds the 13.5 MB sharing limit."
                    }
                )
            }

            val cloudBytes = cloudSourceFile.readBytes()
            val b64 = Base64.encodeToString(cloudBytes, Base64.NO_WRAP)
            val chunks = b64.chunked(MEDIA_CHUNK_SIZE)
            if (chunks.isEmpty() || chunks.size > MAX_MEDIA_CHUNKS) {
                pendingFile.delete()
                throw IllegalArgumentException(
                    if (isSinhala) "වීඩියෝ ගොනුව උඩුගත කළ නොහැක." else "Video file cannot be uploaded."
                )
            }

            val mime = if (tempCompressedFile != null) {
                "video/mp4"
            } else {
                context.contentResolver.getType(uri)?.take(80) ?: "video/mp4"
            }
            PreparedVideoPayload(
                mimeType = mime,
                durationSeconds = durSec,
                previewData = previewData,
                chunks = chunks,
                localFilePath = pendingFile.absolutePath,
                originalSizeBytes = originalSizeBytes
            )
        } finally {
            tempCompressedFile?.delete()
        }
    }
}

fun promoteLocalVideoToPersistent(context: Context, pendingPath: String, mediaId: String): File? {
    return runCatching {
        val src = File(pendingPath)
        if (!src.exists() || src.length() <= 0L) return null
        val dir = File(context.filesDir, "jahuta_videos").apply { mkdirs() }
        val dest = File(dir, "vid_$mediaId.mp4")
        if (dest.exists()) dest.delete()
        if (!src.renameTo(dest)) {
            src.copyTo(dest, overwrite = true)
            src.delete()
        }
        dest
    }.getOrNull()
}

fun getLocalShowcaseVideoFile(context: Context, mediaId: String): File? {
    val file = File(File(context.filesDir, "jahuta_videos"), "vid_$mediaId.mp4")
    return if (file.exists() && file.length() > 0L) file else null
}

fun prepareOriginalMp3ForUpload(
    context: Context,
    uri: Uri,
    isSinhala: Boolean
): Result<PreparedMp3Payload> {
    return runCatching {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Could not read selected MP3 file")
        if (rawBytes.size > MAX_RAW_AUDIO_BYTES) {
            throw IllegalArgumentException(
                if (isSinhala) {
                    "MP3 ගොනුව ඉතා විශාලයි (උපරිම 8.5 MB)."
                } else {
                    "MP3 file exceeds 8.5 MB limit."
                }
            )
        }
        val b64 = Base64.encodeToString(rawBytes, Base64.NO_WRAP)
        val chunks = b64.chunked(MEDIA_CHUNK_SIZE)
        if (chunks.isEmpty() || chunks.size > MAX_MEDIA_CHUNKS) {
            throw IllegalArgumentException(
                if (isSinhala) "MP3 ගොනුව උඩුගත කළ නොහැක." else "MP3 file cannot be uploaded."
            )
        }
        val mime = context.contentResolver.getType(uri)?.take(80) ?: "audio/mpeg"
        PreparedMp3Payload(mimeType = mime, chunks = chunks)
    }
}

fun getCachedMediaFile(context: Context, cacheKey: String, ext: String): File? {
    val persistentVideo = File(File(context.filesDir, "jahuta_videos"), "$cacheKey.$ext")
    if (persistentVideo.exists() && persistentVideo.length() > 0L) return persistentVideo
    val dir = File(context.cacheDir, "jahuta_media")
    val file = File(dir, "$cacheKey.$ext")
    return if (file.exists() && file.length() > 0L) file else null
}

fun saveChunksToCacheFile(
    context: Context,
    cacheKey: String,
    ext: String,
    chunks: List<String>
): File {
    val dir = if (cacheKey.startsWith("vid_")) {
        File(context.filesDir, "jahuta_videos").apply { mkdirs() }
    } else {
        File(context.cacheDir, "jahuta_media").apply { mkdirs() }
    }
    val target = File(dir, "$cacheKey.$ext")
    val joined = chunks.joinToString(separator = "")
    val bytes = Base64.decode(joined, Base64.DEFAULT)
    target.writeBytes(bytes)
    return target
}

fun saveVideoFileToDownloads(
    context: Context,
    sourceFile: File,
    title: String
): Result<String> {
    return runCatching {
        val safeTitle = title.trim().replace(Regex("[^a-zA-Z0-9_\\- ]"), "_")
            .trim('_').ifEmpty { "jahuta_video" }.take(40)
        val fileName = "${safeTitle}_${System.currentTimeMillis()}.mp4"
        val resolver = context.contentResolver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/JAHUTA")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Could not create video entry in MediaStore")
            resolver.openOutputStream(uri)?.use { out ->
                sourceFile.inputStream().use { input -> input.copyTo(out) }
            } ?: throw IllegalStateException("Could not open output stream")
            values.clear()
            values.put(MediaStore.Video.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            fileName
        } else {
            throw UnsupportedOperationException("Use SAF CreateDocument on API < 29")
        }
    }
}

fun writeFileToUri(
    context: Context,
    sourceFile: File,
    destUri: Uri
): Result<Unit> {
    return runCatching {
        context.contentResolver.openOutputStream(destUri)?.use { out ->
            sourceFile.inputStream().use { input -> input.copyTo(out) }
        } ?: throw IllegalStateException("Could not write to selected location")
        Unit
    }
}

@Composable
fun InAppVideoPlayerDialog(
    title: String,
    subtitle: String,
    videoPath: String?,
    isLoading: Boolean,
    errorMessage: String?,
    onDownloadClick: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val ambience = LocalAmbienceEngine.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ObsidianBlack,
            border = BorderStroke(1.5.dp, KandyanGold),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .testTag("in_app_video_player_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianSurface)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = KandyanGoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmSandInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (onDownloadClick != null) {
                        IconButton(
                            onClick = {
                                ambience?.playTouchChime()
                                onDownloadClick()
                            },
                            modifier = Modifier.testTag("download_video_player")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = "Download Video",
                                tint = KandyanGoldBright
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            ambience?.playTouchChime()
                            onDismiss()
                        },
                        modifier = Modifier.testTag("close_video_player")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = IvoryInk)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .background(ObsidianBlack),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isLoading -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = KandyanGold, modifier = Modifier.size(34.dp))
                                Text(
                                    text = "Loading HD Video...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmSandInk
                                )
                            }
                        }
                        errorMessage != null -> {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryInk,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                        videoPath != null -> {
                            val holder = androidx.compose.runtime.remember { arrayOfNulls<VideoView>(1) }
                            DisposableEffect(videoPath) {
                                onDispose {
                                    runCatching { holder[0]?.stopPlayback() }
                                    holder[0] = null
                                }
                            }
                            AndroidView(
                                factory = { ctx ->
                                    VideoView(ctx).apply {
                                        val controller = MediaController(ctx)
                                        controller.setAnchorView(this)
                                        setMediaController(controller)
                                        setVideoPath(videoPath)
                                        setOnPreparedListener { mp ->
                                            mp.isLooping = true
                                            start()
                                        }
                                        holder[0] = this
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}
