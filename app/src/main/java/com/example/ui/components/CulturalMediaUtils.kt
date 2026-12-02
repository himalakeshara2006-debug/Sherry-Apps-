package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.localization.AppLanguage
import com.example.localization.LocalAppLanguage
import com.example.model.EntityReview
import com.example.model.MediaSourcePlatform
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.KandyanGold
import com.example.ui.theme.KandyanGoldBright
import com.example.ui.theme.KandyanGoldSubtle
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.WarmSandInk
import java.io.ByteArrayOutputStream
import java.net.URLEncoder
import java.util.Locale

fun compressPickedImageToDataUri(
    context: Context,
    uri: Uri,
    maxDimPx: Int = 440,
    maxChars: Int = 110_000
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

        val ratio = minOf(maxDimPx.toFloat() / decoded.width, maxDimPx.toFloat() / decoded.height, 1f)
        val scaled = if (ratio < 1f) {
            Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * ratio).toInt().coerceAtLeast(1),
                (decoded.height * ratio).toInt().coerceAtLeast(1),
                true
            ).also { if (it !== decoded) decoded.recycle() }
        } else {
            decoded
        }

        var quality = 68
        var encoded: String
        do {
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            encoded = "data:image/jpeg;base64,$b64"
            quality -= 14
        } while (encoded.length > maxChars && quality >= 24)

        scaled.recycle()
        encoded.takeIf { it.length <= maxChars }
    }.getOrNull()
}

@Composable
fun CulturalMediaImage(
    imageSource: String?,
    @DrawableRes fallbackRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val clean = imageSource?.trim().orEmpty()
    val decodedBitmap = remember(clean) {
        if (clean.startsWith("data:image/")) {
            runCatching {
                val base64Part = clean.substringAfter("base64,", "")
                if (base64Part.isNotEmpty()) {
                    val bytes = Base64.decode(base64Part, Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                } else null
            }.getOrNull()
        } else {
            null
        }
    }

    when {
        decodedBitmap != null -> {
            Image(
                bitmap = decodedBitmap.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
        clean.startsWith("http://") || clean.startsWith("https://") -> {
            AsyncImage(
                model = clean,
                contentDescription = contentDescription,
                contentScale = contentScale,
                placeholder = painterResource(id = fallbackRes),
                error = painterResource(id = fallbackRes),
                modifier = modifier
            )
        }
        else -> {
            Image(
                painter = painterResource(id = fallbackRes),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
    }
}

fun dialPhoneNumber(context: Context, phone: String) {
    val clean = phone.trim().replace(" ", "")
    if (clean.isEmpty()) return
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

fun openExternalUrl(context: Context, rawUrl: String, isWhatsApp: Boolean = false) {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return
    val normalized = if (isWhatsApp && !trimmed.startsWith("http")) {
        val digits = trimmed.filter { it.isDigit() }
        val intl = when {
            digits.startsWith("94") -> digits
            digits.startsWith("0") -> "94" + digits.drop(1)
            else -> digits
        }
        "https://wa.me/$intl"
    } else if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
        "https://$trimmed"
    } else {
        trimmed
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

fun extractYouTubeVideoId(url: String): String? {
    val trimmed = url.trim()
    if (trimmed.isEmpty()) return null
    val patterns = listOf(
        Regex("""youtu\.be/([a-zA-Z0-9_-]{11})"""),
        Regex("""youtube\.com/watch\?.*v=([a-zA-Z0-9_-]{11})"""),
        Regex("""youtube\.com/shorts/([a-zA-Z0-9_-]{11})"""),
        Regex("""youtube\.com/live/([a-zA-Z0-9_-]{11})"""),
        Regex("""youtube\.com/embed/([a-zA-Z0-9_-]{11})""")
    )
    return patterns.firstNotNullOfOrNull { regex ->
        regex.find(trimmed)?.groupValues?.getOrNull(1)
    }
}

fun youtubeThumbnailUrl(url: String): String? {
    val id = extractYouTubeVideoId(url) ?: return null
    return "https://img.youtube.com/vi/$id/hqdefault.jpg"
}

fun computeBlendedRating(
    baseAverage: Double,
    baseCount: Int,
    liveReviews: List<EntityReview>
): Pair<Double, Int> {
    val liveSum = liveReviews.sumOf { it.rating }
    val totalCount = baseCount + liveReviews.size
    if (totalCount <= 0) return 0.0 to 0
    val totalSum = (baseAverage * baseCount) + liveSum.toDouble()
    val avg = Math.round((totalSum / totalCount.toDouble()) * 10.0) / 10.0
    return avg to totalCount
}

@Composable
fun RatingSummaryPill(
    average: Double,
    count: Int,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI
    val formatted = if (count > 0) String.format(Locale.US, "%.1f", average) else "0.0"

    Surface(
        color = KandyanGoldSubtle.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 7.dp else 9.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = KandyanGoldBright,
                modifier = Modifier.size(if (compact) 13.dp else 15.dp)
            )
            Text(
                text = if (count > 0) {
                    if (compact) "$formatted ($count)" else "$formatted ★ ($count)"
                } else {
                    if (isSi) "0.0 (නව)" else "0.0 (New)"
                },
                style = MaterialTheme.typography.labelSmall,
                color = KandyanGoldBright
            )
        }
    }
}

@Composable
fun RatingAndCommentsSection(
    averageRating: Double,
    ratingCount: Int,
    reviews: List<EntityReview>,
    currentUserId: String,
    onSubmitReview: (rating: Int, comment: String) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "entity"
) {
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    val existingMine = remember(reviews, currentUserId) {
        reviews.firstOrNull { it.authorId == currentUserId }
    }
    var selectedStars by remember(existingMine?.id, existingMine?.rating) {
        mutableIntStateOf(existingMine?.rating?.toInt()?.coerceIn(1, 5) ?: 5)
    }
    var commentText by remember(existingMine?.id, existingMine?.comment) {
        mutableStateOf(existingMine?.comment ?: "")
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isSi) "රේටින් සහ අදහස් (Rate & Comments)" else "Ratings & Comments",
                style = MaterialTheme.typography.titleMedium,
                color = KandyanGoldBright,
                modifier = Modifier.weight(1f)
            )
            RatingSummaryPill(average = averageRating, count = ratingCount)
        }

        Surface(
            color = ObsidianCard,
            border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.7f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (existingMine != null) {
                        if (isSi) "ඔබේ රේටින් සහ අදහස යාවත්කාලීන කරන්න" else "Update your rating & comment"
                    } else {
                        if (isSi) "තරු රේටින් ලබා දී අදහසක් එක් කරන්න" else "Tap stars to rate & leave a comment"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = IvoryInk
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (star in 1..5) {
                        val filled = star <= selectedStars
                        IconButton(
                            onClick = { selectedStars = star },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("${testTagPrefix}_star_$star")
                        ) {
                            Icon(
                                imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = "$star stars",
                                tint = if (filled) KandyanGoldBright else WarmSandInk,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "$selectedStars / 5 ★",
                        style = MaterialTheme.typography.titleSmall,
                        color = KandyanGoldBright
                    )
                }

                OutlinedTextField(
                    value = commentText,
                    onValueChange = { if (it.length <= 300) commentText = it },
                    label = {
                        Text(if (isSi) "ඔබේ අදහස / කමෙන්ට් එක (විකල්ප)" else "Your comment (optional)")
                    },
                    minLines = 2,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KandyanGold,
                        unfocusedBorderColor = HairlineGold,
                        focusedLabelColor = KandyanGoldBright,
                        unfocusedLabelColor = WarmSandInk,
                        focusedTextColor = IvoryInk,
                        unfocusedTextColor = IvoryInk,
                        cursorColor = KandyanGoldBright
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("${testTagPrefix}_review_comment_input")
                )

                Button(
                    onClick = { onSubmitReview(selectedStars, commentText.trim()) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KandyanGold,
                        contentColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("${testTagPrefix}_submit_review_button")
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (existingMine != null) {
                            if (isSi) "රේටින් යාවත්කාලීන කරන්න" else "Update Rating"
                        } else {
                            if (isSi) "රේටින් සහ කමෙන්ට් එක් කරන්න" else "Submit Rating & Comment"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        if (reviews.isEmpty()) {
            Text(
                text = if (isSi) "තවමත් කමෙන්ට් එක් කර නොමැත. පළමු රේටින් එක ලබා දෙන්න!" else "No reviews yet. Be the first to rate!",
                style = MaterialTheme.typography.bodySmall,
                color = WarmSandInk
            )
        } else {
            reviews.forEach { review ->
                Surface(
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, HairlineGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = review.authorName,
                                style = MaterialTheme.typography.labelLarge,
                                color = KandyanGoldBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                repeat(review.rating.toInt().coerceIn(1, 5)) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = KandyanGoldBright,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                        if (review.comment.isNotBlank()) {
                            Text(
                                text = review.comment,
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryInk
                            )
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppMediaViewerDialog(
    title: String,
    mediaUrl: String,
    platform: MediaSourcePlatform,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isImage = platform == MediaSourcePlatform.IMAGE ||
        mediaUrl.startsWith("data:image/") ||
        mediaUrl.lowercase().let {
            it.endsWith(".jpg") || it.endsWith(".jpeg") || it.endsWith(".png") || it.endsWith(".webp")
        }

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
                .testTag("in_app_media_viewer")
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
                        Text(
                            text = platform.badgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = IvoryInk.copy(alpha = 0.75f)
                        )
                    }
                    if (!mediaUrl.startsWith("data:image/")) {
                        OutlinedButton(
                            onClick = { openExternalUrl(context, mediaUrl) },
                            border = BorderStroke(1.dp, HairlineGold),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                tint = KandyanGoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (lang == AppLanguage.SI) "බාහිරව" else "Open",
                                style = MaterialTheme.typography.labelSmall,
                                color = KandyanGoldBright
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_media_viewer")) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = IvoryInk)
                    }
                }

                if (isImage && !mediaUrl.contains("facebook.com")) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                            .background(ObsidianBlack),
                        contentAlignment = Alignment.Center
                    ) {
                        CulturalMediaImage(
                            imageSource = mediaUrl,
                            fallbackRes = com.example.R.drawable.img_jahuta_drama_scene,
                            contentDescription = title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().padding(8.dp)
                        )
                    }
                } else {
                    val youtubeId = remember(mediaUrl) { extractYouTubeVideoId(mediaUrl) }
                    val embedTargetUrl = remember(mediaUrl, youtubeId, platform) {
                        when {
                            youtubeId != null -> "youtube_embed:$youtubeId"
                            platform == MediaSourcePlatform.FACEBOOK && !mediaUrl.contains("plugins/") -> {
                                val encoded = URLEncoder.encode(mediaUrl.trim(), "UTF-8")
                                "https://www.facebook.com/plugins/video.php?href=$encoded&show_text=false&autoplay=true"
                            }
                            else -> if (mediaUrl.startsWith("http")) mediaUrl else "https://$mediaUrl"
                        }
                    }

                    val webViewRef = remember { arrayOfNulls<WebView>(1) }
                    DisposableEffect(Unit) {
                        onDispose {
                            webViewRef[0]?.apply {
                                stopLoading()
                                loadUrl("about:blank")
                                destroy()
                            }
                            webViewRef[0] = null
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .background(ObsidianBlack)
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.mediaPlaybackRequiresUserGesture = false
                                    settings.loadWithOverviewMode = true
                                    settings.useWideViewPort = true
                                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                    webChromeClient = WebChromeClient()
                                    webViewClient = object : WebViewClient() {
                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?,
                                            request: WebResourceRequest?
                                        ): Boolean = false
                                    }
                                    if (embedTargetUrl.startsWith("youtube_embed:")) {
                                        val id = embedTargetUrl.removePrefix("youtube_embed:")
                                        val html = """
                                            <!DOCTYPE html>
                                            <html>
                                            <body style="margin:0;padding:0;background:#000;">
                                            <iframe width="100%" height="100%" style="position:fixed;top:0;left:0;width:100%;height:100%;border:0;"
                                              src="https://www.youtube.com/embed/$id?autoplay=1&playsinline=1&rel=0"
                                              allow="autoplay; encrypted-media; fullscreen" allowfullscreen>
                                            </iframe>
                                            </body>
                                            </html>
                                        """.trimIndent()
                                        loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "utf-8", null)
                                    } else {
                                        loadUrl(embedTargetUrl)
                                    }
                                    webViewRef[0] = this
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}
