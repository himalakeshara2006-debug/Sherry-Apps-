package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.CloudDramaGroup
import com.example.model.ShowcaseMediaComment
import com.example.model.ShowcaseMediaItem
import com.example.model.UiState
import com.example.ui.components.MediaShowcaseSection
import java.io.File

@Composable
fun MusicScreen(
    currentUserId: String,
    showcaseMediaState: UiState<List<ShowcaseMediaItem>>,
    cloudDramaGroups: List<CloudDramaGroup>,
    showcaseCommentsState: UiState<List<ShowcaseMediaComment>> = UiState.Success(emptyList()),
    selectedMediaIdForComments: String? = null,
    onToggleShowcaseLike: (String) -> Unit = {},
    onOpenShowcaseComments: (String) -> Unit = {},
    onCloseShowcaseComments: () -> Unit = {},
    onSubmitShowcaseComment: (mediaId: String, text: String) -> Unit = { _, _ -> },
    onUploadShowcasePhoto: (title: String, description: String, hdPhotoDataUri: String, onSuccess: () -> Unit) -> Unit,
    onUploadShowcaseVideo: (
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
    onLoadShowcaseVideoFile: (Context, ShowcaseMediaItem, onLoaded: (String) -> Unit, onError: (String) -> Unit) -> Unit,
    onDownloadShowcaseVideo: (Context, ShowcaseMediaItem, onNeedSafUri: (File, String) -> Unit) -> Unit,
    onCompleteSafDownload: (Context, String, Uri) -> Unit,
    onDeleteShowcaseMediaItem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MediaShowcaseSection(
                currentUserId = currentUserId,
                showcaseMediaState = showcaseMediaState,
                cloudDramaGroups = cloudDramaGroups,
                showcaseCommentsState = showcaseCommentsState,
                selectedMediaIdForComments = selectedMediaIdForComments,
                onToggleLike = onToggleShowcaseLike,
                onOpenComments = onOpenShowcaseComments,
                onCloseComments = onCloseShowcaseComments,
                onSubmitComment = onSubmitShowcaseComment,
                onUploadPhoto = onUploadShowcasePhoto,
                onUploadVideo = onUploadShowcaseVideo,
                onLoadVideoFile = onLoadShowcaseVideoFile,
                onDownloadVideo = onDownloadShowcaseVideo,
                onCompleteSafDownload = onCompleteSafDownload,
                onDeleteMediaItem = onDeleteShowcaseMediaItem
            )
        }
    }
}
