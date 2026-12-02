package com.example.ui.components

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.LocalAppLanguage
import com.example.model.CloudDramaGroup
import com.example.model.MediaSourcePlatform
import com.example.model.ShowcaseMediaComment
import com.example.model.ShowcaseMediaItem
import com.example.model.ShowcaseMediaType
import com.example.model.UiState
import com.example.ui.theme.CeremonialCrimson
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.KandyanGold
import com.example.ui.theme.KandyanGoldBright
import com.example.ui.theme.KandyanGoldSubtle
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.WarmSandInk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private enum class ShowcaseFilter {
    VIDEOS, PHOTOS
}

@Composable
fun MediaShowcaseSection(
    currentUserId: String,
    showcaseMediaState: UiState<List<ShowcaseMediaItem>>,
    cloudDramaGroups: List<CloudDramaGroup> = emptyList(),
    showcaseCommentsState: UiState<List<ShowcaseMediaComment>> = UiState.Success(emptyList()),
    selectedMediaIdForComments: String? = null,
    onToggleLike: (String) -> Unit = {},
    onOpenComments: (String) -> Unit = {},
    onCloseComments: () -> Unit = {},
    onSubmitComment: (mediaId: String, text: String) -> Unit = { _, _ -> },
    onUploadPhoto: (title: String, description: String, hdPhotoDataUri: String, onSuccess: () -> Unit) -> Unit,
    onUploadVideo: (
        title: String,
        description: String,
        durationSeconds: Int,
        previewData: String,
        mimeType: String,
        chunks: List<String>,
        localFilePath: String,
        originalSizeBytes: Long,
        onSuccess: () -> Unit
    ) -> Unit,
    onLoadVideoFile: (Context, ShowcaseMediaItem, onLoaded: (String) -> Unit, onError: (String) -> Unit) -> Unit,
    onDownloadVideo: (Context, ShowcaseMediaItem, onNeedSafUri: (File, String) -> Unit) -> Unit,
    onCompleteSafDownload: (Context, String, Uri) -> Unit,
    onDeleteMediaItem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    var filter by remember { mutableStateOf(ShowcaseFilter.VIDEOS) }
    var showUploadDialog by remember { mutableStateOf(false) }
    var activePhotoViewer by remember { mutableStateOf<ShowcaseMediaItem?>(null) }
    var activeVideoItem by remember { mutableStateOf<ShowcaseMediaItem?>(null) }
    var activeVideoPath by remember { mutableStateOf<String?>(null) }
    var isVideoLoading by remember { mutableStateOf(false) }
    var videoLoadError by remember { mutableStateOf<String?>(null) }
    var pendingSafSourcePath by remember { mutableStateOf<String?>(null) }

    val triggerChime = LocalTouchEffects.current

    val safSaveLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("video/mp4")
    ) { destUri ->
        val srcPath = pendingSafSourcePath
        pendingSafSourcePath = null
        if (destUri != null && srcPath != null) {
            onCompleteSafDownload(context, srcPath, destUri)
        }
    }

    val items = (showcaseMediaState as? UiState.Success)?.data.orEmpty()
    val videoItems = remember(items) {
        items.filter { it.mediaTypeEnum() == ShowcaseMediaType.VIDEO_20S }
    }
    val photoItems = remember(items) {
        items.filter { it.mediaTypeEnum() == ShowcaseMediaType.HD_PHOTO }
    }
    val filteredItems = if (filter == ShowcaseFilter.VIDEOS) videoItems else photoItems
    val commentTargetItem = remember(items, selectedMediaIdForComments) {
        selectedMediaIdForComments?.let { id -> items.firstOrNull { it.id == id } }
    }

    val triggerVideoDownload: (ShowcaseMediaItem) -> Unit = { item ->
        triggerChime?.invoke()
        onDownloadVideo(context, item) { file, suggestedName ->
            pendingSafSourcePath = file.absolutePath
            safSaveLauncher.launch(suggestedName)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isSi) "මාධ්‍ය — වීඩියෝ සහ ඡායාරූප" else "Media — Videos & Photos",
                    style = MaterialTheme.typography.titleLarge,
                    color = KandyanGoldBright
                )
                Text(
                    text = if (isSi) {
                        "තත්පර 30 ට අඩු ඕනෑම MB වීඩියෝ සහ HD ඡායාරූප"
                    } else {
                        "Upload ≤30s videos (any MB, stored on phone) & HD photos"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmSandInk
                )
            }
            Button(
                onClick = rememberCinematicAction { showUploadDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = KandyanGold,
                    contentColor = ObsidianBlack
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.height(48.dp).testTag("open_showcase_upload_button")
            ) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isSi) "එක් කරන්න" else "Upload",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Two clean category pills: <=30s Videos and Photos
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CulturalFilterChip(
                label = if (isSi) "වීඩියෝ (${videoItems.size})" else "Videos (${videoItems.size})",
                selected = filter == ShowcaseFilter.VIDEOS,
                onClick = { filter = ShowcaseFilter.VIDEOS },
                testTag = "showcase_filter_videos",
                modifier = Modifier.weight(1f)
            )
            CulturalFilterChip(
                label = if (isSi) "ඡායාරූප (${photoItems.size})" else "Photos (${photoItems.size})",
                selected = filter == ShowcaseFilter.PHOTOS,
                onClick = { filter = ShowcaseFilter.PHOTOS },
                testTag = "showcase_filter_photos",
                modifier = Modifier.weight(1f)
            )
        }

        if (filteredItems.isEmpty()) {
            CulturalEmptyState(
                icon = if (filter == ShowcaseFilter.VIDEOS) Icons.Filled.Videocam else Icons.Filled.PhotoLibrary,
                title = if (filter == ShowcaseFilter.VIDEOS) {
                    if (isSi) "තවමත් වීඩියෝ එක් කර නැත" else "No ≤30s Videos Yet"
                } else {
                    if (isSi) "තවමත් ඡායාරූප එක් කර නැත" else "No Photos Yet"
                },
                subtitle = if (isSi) {
                    "ඉහත 'එක් කරන්න' බොත්තම ඔබා තත්පර 30 ට අඩු වීඩියෝ (දුරකථනයේ සුරැකේ) හෝ HD ඡායාරූප උඩුගත කරන්න."
                } else {
                    "Tap Upload above to share a ≤30s video (saved on phone storage) or HD photo."
                }
            )
        } else {
            filteredItems.forEach { item ->
                val resolvedGroup = item.authorGroupName?.takeIf { it.isNotBlank() }
                    ?: cloudDramaGroups.firstOrNull { it.ownerId == item.authorId }?.groupName
                val localVideoFile = remember(item.id) {
                    if (item.mediaTypeEnum() == ShowcaseMediaType.VIDEO_20S) {
                        getLocalShowcaseVideoFile(context, item.id)
                    } else {
                        null
                    }
                }
                ShowcaseMediaCard(
                    item = item,
                    currentUserId = currentUserId,
                    resolvedGroupName = resolvedGroup,
                    localFileBytes = localVideoFile?.length() ?: item.localFileSizeBytes,
                    isSavedOnDevice = localVideoFile != null,
                    canDelete = item.authorId == currentUserId,
                    isSi = isSi,
                    onOpen = {
                        if (item.mediaTypeEnum() == ShowcaseMediaType.HD_PHOTO) {
                            activePhotoViewer = item
                        } else {
                            activeVideoItem = item
                            activeVideoPath = null
                            videoLoadError = null
                            isVideoLoading = true
                            onLoadVideoFile(
                                context,
                                item,
                                { path ->
                                    isVideoLoading = false
                                    activeVideoPath = path
                                },
                                { err ->
                                    isVideoLoading = false
                                    videoLoadError = err
                                }
                            )
                        }
                    },
                    onToggleLike = {
                        triggerChime?.invoke()
                        onToggleLike(item.id)
                    },
                    onOpenComments = {
                        triggerChime?.invoke()
                        onOpenComments(item.id)
                    },
                    onDownloadVideo = { triggerVideoDownload(item) },
                    onDelete = {
                        triggerChime?.invoke()
                        onDeleteMediaItem(item.id)
                    }
                )
            }
        }
    }

    if (showUploadDialog) {
        UploadShowcaseMediaDialog(
            onDismiss = { showUploadDialog = false },
            onUploadPhoto = onUploadPhoto,
            onUploadVideo = onUploadVideo
        )
    }

    activePhotoViewer?.let { item ->
        InAppMediaViewerDialog(
            title = item.title,
            mediaUrl = item.previewData,
            platform = MediaSourcePlatform.IMAGE,
            onDismiss = { activePhotoViewer = null }
        )
    }

    activeVideoItem?.let { item ->
        InAppVideoPlayerDialog(
            title = item.title,
            subtitle = "${item.description} • ${item.authorName}",
            videoPath = activeVideoPath,
            isLoading = isVideoLoading,
            errorMessage = videoLoadError,
            onDownloadClick = { triggerVideoDownload(item) },
            onDismiss = {
                activeVideoItem = null
                activeVideoPath = null
                isVideoLoading = false
                videoLoadError = null
            }
        )
    }

    commentTargetItem?.let { mediaItem ->
        ShowcaseCommentsBottomSheet(
            mediaTitle = mediaItem.title,
            commentsState = showcaseCommentsState,
            onSubmitComment = { text -> onSubmitComment(mediaItem.id, text) },
            onDismiss = onCloseComments
        )
    }
}

@Composable
private fun ShowcaseMediaCard(
    item: ShowcaseMediaItem,
    currentUserId: String,
    resolvedGroupName: String?,
    localFileBytes: Long,
    isSavedOnDevice: Boolean,
    canDelete: Boolean,
    isSi: Boolean,
    onOpen: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onDownloadVideo: () -> Unit,
    onDelete: () -> Unit
) {
    val isVideo = item.mediaTypeEnum() == ShowcaseMediaType.VIDEO_20S
    val isLiked = currentUserId in item.likedByUids
    val displayLikes = maxOf(item.likeCount, item.likedByUids.size.toLong())
    val sizeText = remember(localFileBytes) { formatFileSizeMb(localFileBytes) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .cinematicClickable(onClick = onOpen)
            .testTag("showcase_card_${item.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(186.dp)
            ) {
                CulturalMediaImage(
                    imageSource = item.previewData,
                    fallbackRes = R.drawable.img_jahuta_stage_hero,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianBlack.copy(alpha = 0.1f), ObsidianBlack.copy(alpha = 0.75f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (isVideo) CeremonialCrimson else KandyanGold,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isVideo) Icons.Filled.Videocam else Icons.Filled.Hd,
                                contentDescription = null,
                                tint = if (isVideo) KandyanGoldBright else ObsidianBlack,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isVideo) "${item.durationSeconds}s HD" else "HD",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isVideo) KandyanGoldBright else ObsidianBlack
                            )
                        }
                    }
                    if (isVideo && (isSavedOnDevice || sizeText.isNotBlank())) {
                        Surface(
                            color = ObsidianBlack.copy(alpha = 0.82f),
                            border = BorderStroke(1.dp, HairlineGold),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PhoneAndroid,
                                    contentDescription = null,
                                    tint = KandyanGoldBright,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = buildString {
                                        if (isSavedOnDevice) append(if (isSi) "දුරකථනයේ" else "On Phone")
                                        if (isSavedOnDevice && sizeText.isNotBlank()) append(" • ")
                                        if (sizeText.isNotBlank()) append(sizeText)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KandyanGoldBright
                                )
                            }
                        }
                    }
                }
                if (canDelete) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .testTag("delete_showcase_${item.id}")
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = CeremonialCrimson)
                    }
                }
                if (isVideo) {
                    Surface(
                        color = KandyanGold.copy(alpha = 0.92f),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = if (isSi) "වීඩියෝව බලන්න" else "Play Video",
                                tint = ObsidianBlack,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = KandyanGoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.description.isNotBlank()) {
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Heart, Comment, and Video Download actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onToggleLike,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("like_showcase_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (isSi) "හාට්" else "Heart",
                            tint = if (isLiked) CeremonialCrimson else WarmSandInk,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "$displayLikes",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isLiked) KandyanGoldBright else WarmSandInk
                        )
                    }

                    TextButton(
                        onClick = onOpenComments,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("comment_showcase_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChatBubbleOutline,
                            contentDescription = if (isSi) "කමෙන්ට්" else "Comments",
                            tint = WarmSandInk,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "${item.commentCount}",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmSandInk
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    if (isVideo) {
                        OutlinedButton(
                            onClick = onDownloadVideo,
                            border = BorderStroke(1.dp, KandyanGold),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("download_showcase_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = if (isSi) "වීඩියෝව බාගන්න" else "Download Video",
                                tint = KandyanGoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isSi) "ඩවුන්ලෝඩ්" else "Download",
                                style = MaterialTheme.typography.labelSmall,
                                color = KandyanGoldBright
                            )
                        }
                    }
                }

                // Compact uploader attribution below the media: profile photo + name + drama group name
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianSurface.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!item.authorPhotoUrl.isNullOrBlank()) {
                        CulturalMediaImage(
                            imageSource = item.authorPhotoUrl,
                            fallbackRes = R.drawable.img_jahuta_drama_scene,
                            contentDescription = item.authorName,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .border(1.dp, KandyanGold, CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(KandyanGoldSubtle)
                                .border(1.dp, KandyanGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = KandyanGoldBright,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.authorName,
                            style = MaterialTheme.typography.labelMedium,
                            color = IvoryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!resolvedGroupName.isNullOrBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TheaterComedy,
                                    contentDescription = null,
                                    tint = KandyanGoldBright,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = resolvedGroupName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KandyanGoldBright,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShowcaseCommentsBottomSheet(
    mediaTitle: String,
    commentsState: UiState<List<ShowcaseMediaComment>>,
    onSubmitComment: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI
    var commentText by remember { mutableStateOf("") }
    val chime = LocalTouchEffects.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ObsidianSurface,
        contentColor = IvoryInk
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isSi) "කමෙන්ට් — $mediaTitle" else "Comments — $mediaTitle",
                style = MaterialTheme.typography.titleMedium,
                color = KandyanGoldBright,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            when (commentsState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = KandyanGold, modifier = Modifier.size(28.dp))
                    }
                }
                is UiState.Error -> {
                    Text(
                        text = commentsState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = CeremonialCrimson
                    )
                }
                is UiState.Success -> {
                    if (commentsState.data.isEmpty()) {
                        Text(
                            text = if (isSi) "තවමත් කමෙන්ට් නොමැත. පළමු කමෙන්ට් එක එක් කරන්න." else "No comments yet. Be the first to comment.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandInk,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 280.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(commentsState.data, key = { it.id }) { comment ->
                                Surface(
                                    color = ObsidianCard,
                                    border = BorderStroke(1.dp, HairlineGold),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = comment.authorName,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = KandyanGoldBright
                                        )
                                        Text(
                                            text = comment.text,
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { if (it.length <= 300) commentText = it },
                    placeholder = {
                        Text(
                            text = if (isSi) "ඔබේ අදහස ලියන්න..." else "Write a comment...",
                            color = WarmSandInk
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KandyanGold,
                        unfocusedBorderColor = HairlineGold,
                        focusedTextColor = IvoryInk,
                        unfocusedTextColor = IvoryInk,
                        cursorColor = KandyanGoldBright
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("showcase_comment_input")
                )
                IconButton(
                    onClick = {
                        val trimmed = commentText.trim()
                        if (trimmed.isNotEmpty()) {
                            chime?.invoke()
                            onSubmitComment(trimmed)
                            commentText = ""
                        }
                    },
                    enabled = commentText.trim().isNotEmpty(),
                    modifier = Modifier
                        .size(48.dp)
                        .background(KandyanGold, CircleShape)
                        .testTag("showcase_comment_submit")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = if (isSi) "යවන්න" else "Send Comment",
                        tint = ObsidianBlack
                    )
                }
            }
        }
    }
}

@Composable
private fun UploadShowcaseMediaDialog(
    onDismiss: () -> Unit,
    onUploadPhoto: (title: String, description: String, hdPhotoDataUri: String, onSuccess: () -> Unit) -> Unit,
    onUploadVideo: (
        title: String,
        description: String,
        durationSeconds: Int,
        previewData: String,
        mimeType: String,
        chunks: List<String>,
        localFilePath: String,
        originalSizeBytes: Long,
        onSuccess: () -> Unit
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI
    val chime = LocalTouchEffects.current

    var mediaType by remember { mutableStateOf(ShowcaseMediaType.VIDEO_20S) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var hdPhotoUri by remember { mutableStateOf<String?>(null) }
    var videoPayload by remember { mutableStateOf<PreparedVideoPayload?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            errorMessage = null
            isProcessing = true
            scope.launch {
                val compressed = withContext(Dispatchers.IO) {
                    compressPickedImageToHdDataUri(context, uri, maxDimPx = 1280, maxChars = 650_000)
                }
                isProcessing = false
                if (compressed != null) {
                    hdPhotoUri = compressed
                    videoPayload = null
                } else {
                    errorMessage = if (isSi) "HD ඡායාරූපය කියවීමට නොහැකි විය." else "Could not process selected photo."
                }
            }
        }
    }

    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            errorMessage = null
            isProcessing = true
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    prepareOriginalVideoForUpload(context, uri, isSi)
                }
                isProcessing = false
                result.onSuccess { payload ->
                    videoPayload = payload
                    hdPhotoUri = null
                }.onFailure { e ->
                    videoPayload = null
                    errorMessage = e.message ?: "Failed to read video"
                }
            }
        }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = KandyanGold,
        unfocusedBorderColor = HairlineGold,
        focusedLabelColor = KandyanGoldBright,
        unfocusedLabelColor = WarmSandInk,
        focusedTextColor = IvoryInk,
        unfocusedTextColor = IvoryInk,
        cursorColor = KandyanGoldBright
    )

    val hasSelectedMedia = when (mediaType) {
        ShowcaseMediaType.HD_PHOTO -> !hdPhotoUri.isNullOrBlank()
        ShowcaseMediaType.VIDEO_20S -> videoPayload != null
    }
    val canSubmit = !isProcessing && title.trim().isNotEmpty() && hasSelectedMedia

    AlertDialog(
        onDismissRequest = { if (!isProcessing) onDismiss() },
        containerColor = ObsidianSurface,
        title = {
            Text(
                text = if (isSi) "වීඩියෝ හෝ ඡායාරූප උඩුගත කරන්න" else "Upload ≤30s Video or HD Photo",
                color = KandyanGoldBright
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CulturalFilterChip(
                        label = ShowcaseMediaType.VIDEO_20S.label.get(lang),
                        selected = mediaType == ShowcaseMediaType.VIDEO_20S,
                        onClick = {
                            mediaType = ShowcaseMediaType.VIDEO_20S
                            errorMessage = null
                        },
                        testTag = "upload_type_video_20s"
                    )
                    CulturalFilterChip(
                        label = ShowcaseMediaType.HD_PHOTO.label.get(lang),
                        selected = mediaType == ShowcaseMediaType.HD_PHOTO,
                        onClick = {
                            mediaType = ShowcaseMediaType.HD_PHOTO
                            errorMessage = null
                        },
                        testTag = "upload_type_hd_photo"
                    )
                }

                OutlinedButton(
                    onClick = {
                        chime?.invoke()
                        if (mediaType == ShowcaseMediaType.HD_PHOTO) {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        } else {
                            videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                        }
                    },
                    enabled = !isProcessing,
                    border = BorderStroke(1.dp, KandyanGold),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_showcase_media_button")
                ) {
                    Icon(
                        imageVector = if (mediaType == ShowcaseMediaType.HD_PHOTO) Icons.Filled.AddPhotoAlternate else Icons.Filled.VideoCall,
                        contentDescription = null,
                        tint = KandyanGoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (mediaType == ShowcaseMediaType.HD_PHOTO) {
                            if (isSi) "HD ඡායාරූපයක් තෝරන්න" else "Pick HD Photo"
                        } else {
                            if (isSi) "තත්. 30 ට අඩු වීඩියෝවක් තෝරන්න" else "Pick ≤30s Video (Any MB)"
                        },
                        color = KandyanGoldBright
                    )
                }

                if (mediaType == ShowcaseMediaType.VIDEO_20S) {
                    Text(
                        text = if (isSi) {
                            "සැ.යු: වීඩියෝ ගොනුවේ සම්පූර්ණ බර ඔබේ දුරකථන ස්ටෝරේජ් එකේ සුරැකෙන අතර තත්පර 30 ට අඩු ඕනෑම MB වීඩියෝවක් එක් කළ හැක."
                        } else {
                            "Full file weight is saved on your phone storage; any MB ≤30s video is automatically prepared for sharing."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmSandInk
                    )
                }

                if (isProcessing) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(color = KandyanGold, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text(
                            text = if (isSi) "දුරකථනයේ සුරකිමින් හා සකසමින් පවතී..." else "Saving on phone & preparing media...",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandInk
                        )
                    }
                }

                if (mediaType == ShowcaseMediaType.HD_PHOTO && hdPhotoUri != null) {
                    CulturalMediaImage(
                        imageSource = hdPhotoUri,
                        fallbackRes = R.drawable.img_jahuta_stage_hero,
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp))
                    )
                } else if (mediaType == ShowcaseMediaType.VIDEO_20S && videoPayload != null) {
                    val vp = videoPayload!!
                    Surface(
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, KandyanGold),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CulturalMediaImage(
                                imageSource = vp.previewData,
                                fallbackRes = R.drawable.img_jahuta_stage_hero,
                                contentDescription = null,
                                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp))
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (isSi) {
                                        "✓ තත්පර ${vp.durationSeconds} වීඩියෝව සූදානම්"
                                    } else {
                                        "✓ ${vp.durationSeconds}s Video Ready"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = KandyanGoldBright
                                )
                                Text(
                                    text = if (isSi) {
                                        "දුරකථන ගබඩාව: ${formatFileSizeMb(vp.originalSizeBytes)}"
                                    } else {
                                        "Phone storage: ${formatFileSizeMb(vp.originalSizeBytes)}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmSandInk
                                )
                            }
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = CeremonialCrimson
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 80) title = it },
                    label = { Text(if (isSi) "ටයිටල් එක (Title) *" else "Title *") },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("input_showcase_title")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= 30) description = it },
                    label = { Text(if (isSi) "කෙටි විස්තරය (උපරිම අකුරු 30)" else "Short Description (Max 30 chars)") },
                    supportingText = {
                        Text(
                            text = "${description.length}/30",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (description.length >= 30) KandyanGoldBright else WarmSandInk
                        )
                    },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("input_showcase_description")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    chime?.invoke()
                    val cleanTitle = title.trim()
                    val cleanDesc = description.trim().take(30)
                    if (mediaType == ShowcaseMediaType.HD_PHOTO && hdPhotoUri != null) {
                        isProcessing = true
                        onUploadPhoto(cleanTitle, cleanDesc, hdPhotoUri!!) {
                            isProcessing = false
                            onDismiss()
                        }
                    } else if (mediaType == ShowcaseMediaType.VIDEO_20S && videoPayload != null) {
                        val vp = videoPayload!!
                        isProcessing = true
                        onUploadVideo(
                            cleanTitle,
                            cleanDesc,
                            vp.durationSeconds,
                            vp.previewData,
                            vp.mimeType,
                            vp.chunks,
                            vp.localFilePath,
                            vp.originalSizeBytes
                        ) {
                            isProcessing = false
                            onDismiss()
                        }
                    }
                },
                enabled = canSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = KandyanGold, contentColor = ObsidianBlack),
                modifier = Modifier.testTag("submit_showcase_upload_button")
            ) {
                Text(if (isSi) "පළ කරන්න" else "Upload")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isProcessing) {
                Text(if (isSi) "අවලංගු කරන්න" else "Cancel", color = WarmSandInk)
            }
        }
    )
}
