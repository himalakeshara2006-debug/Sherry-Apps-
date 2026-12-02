package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalJahutaStrings
import com.example.model.ArtistMediaItem
import com.example.model.ArtistMediaType
import com.example.model.ArtistProfile
import com.example.model.CloudArtistProfile
import com.example.model.CloudArtistType
import com.example.model.EntityReview
import com.example.model.MediaSourcePlatform
import com.example.model.UiState
import com.example.ui.components.CulturalFilterChip
import com.example.ui.components.CulturalMediaImage
import com.example.ui.components.InAppMediaViewerDialog
import com.example.ui.components.KandyanFiligreeDivider
import com.example.ui.components.RatingAndCommentsSection
import com.example.ui.components.RatingSummaryPill
import com.example.ui.components.compressPickedImageToDataUri
import com.example.ui.components.computeBlendedRating
import com.example.ui.components.dialPhoneNumber
import com.example.ui.components.youtubeThumbnailUrl
import com.example.ui.theme.CeremonialCrimson
import com.example.ui.theme.CeremonialCrimsonContainer
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.KandyanGold
import com.example.ui.theme.KandyanGoldBright
import com.example.ui.theme.KandyanGoldSubtle
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.WarmSandInk

private data class ArtistMediaPlayable(
    val title: String,
    val url: String,
    val platform: MediaSourcePlatform
)

@Composable
private fun artistFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = KandyanGold,
    unfocusedBorderColor = HairlineGold,
    focusedLabelColor = KandyanGoldBright,
    unfocusedLabelColor = WarmSandInk,
    focusedTextColor = IvoryInk,
    unfocusedTextColor = IvoryInk,
    cursorColor = KandyanGoldBright
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudArtistDetailSheet(
    artist: CloudArtistProfile,
    currentUserId: String,
    isOwner: Boolean,
    isFollowing: Boolean,
    mediaState: UiState<List<ArtistMediaItem>>,
    reviewsState: UiState<List<EntityReview>>,
    onToggleFollow: () -> Unit,
    onEditArtist: () -> Unit,
    onDeleteArtist: () -> Unit,
    onAddMediaItem: (mediaType: ArtistMediaType, title: String, mediaUrl: String) -> Unit,
    onDeleteMediaItem: (mediaId: String) -> Unit,
    onSubmitReview: (rating: Int, comment: String) -> Unit,
    onMessageArtist: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    var mediaFilter by remember { mutableStateOf<ArtistMediaType?>(null) }
    var showAddMediaDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var activePlayable by remember { mutableStateOf<ArtistMediaPlayable?>(null) }

    val mediaItems = (mediaState as? UiState.Success)?.data.orEmpty()
    val reviews = (reviewsState as? UiState.Success)?.data.orEmpty()
    val filteredMedia = remember(mediaItems, mediaFilter) {
        if (mediaFilter == null) mediaItems else mediaItems.filter { it.mediaTypeEnum() == mediaFilter }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ObsidianSurface,
        contentColor = IvoryInk
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Artist Profile Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(2.dp, KandyanGoldBright),
                    color = ObsidianBlack,
                    modifier = Modifier.size(84.dp)
                ) {
                    CulturalMediaImage(
                        imageSource = artist.photoUrl,
                        fallbackRes = R.drawable.img_jahuta_drama_scene,
                        contentDescription = artist.name,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = artist.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = KandyanGoldBright
                    )
                    Surface(
                        color = CeremonialCrimson,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = artist.roleTitle.ifBlank { artist.artistTypeEnum().label.get(lang) },
                            style = MaterialTheme.typography.labelMedium,
                            color = KandyanGoldBright,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = KandyanGold, modifier = Modifier.size(14.dp))
                        Text(
                            text = artist.district,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    RatingSummaryPill(
                        average = artist.ratingAverage,
                        count = artist.ratingCount.toInt()
                    )
                }
            }

            // Follow + Owner Edit/Delete Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FollowButton(
                    isFollowing = isFollowing,
                    onClick = onToggleFollow,
                    modifier = Modifier.weight(1f),
                    testTag = "detail_follow_cloud_artist_${artist.id}"
                )
                if (!isOwner && artist.ownerId.isNotBlank() && artist.ownerId != currentUserId) {
                    OutlinedButton(
                        onClick = onMessageArtist,
                        border = BorderStroke(1.dp, KandyanGold),
                        modifier = Modifier.height(48.dp).testTag("artist_detail_message_button")
                    ) {
                        Icon(Icons.Filled.Chat, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isSi) "මැසෙජ්" else "Message", color = KandyanGoldBright)
                    }
                }
                if (isOwner) {
                    OutlinedButton(
                        onClick = onEditArtist,
                        border = BorderStroke(1.dp, KandyanGold),
                        modifier = Modifier.height(48.dp).testTag("edit_cloud_artist_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isSi) "සංස්කරණය" else "Edit", color = KandyanGoldBright)
                    }
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("delete_cloud_artist_button")
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = CeremonialCrimson)
                    }
                }
            }

            // 2. Contact Number Card (Direct Call)
            if (artist.contactPhone.isNotBlank()) {
                Surface(
                    color = KandyanGoldSubtle.copy(alpha = 0.42f),
                    border = BorderStroke(1.2.dp, KandyanGold),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = KandyanGoldBright,
                            shape = CircleShape,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Call, contentDescription = null, tint = ObsidianBlack)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isSi) "සම්බන්ධ කර ගැනීමට (Contact)" else "Direct Contact Number",
                                style = MaterialTheme.typography.labelMedium,
                                color = KandyanGold
                            )
                            Text(
                                text = artist.contactPhone,
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryInk
                            )
                        }
                        Button(
                            onClick = { dialPhoneNumber(context, artist.contactPhone) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KandyanGold,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp).testTag("call_cloud_artist_button")
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isSi) "අමතන්න" else "Call")
                        }
                    }
                }
            }

            if (artist.bio.isNotBlank()) {
                Text(
                    text = artist.bio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = IvoryInk
                )
            }

            // 3. Social Media Links
            SocialLinksSection(
                whatsappLink = artist.whatsappLink,
                youtubeLink = artist.youtubeLink,
                tiktokLink = artist.tiktokLink,
                facebookLink = artist.facebookLink
            )

            KandyanFiligreeDivider()

            // 4. Social Video Links & Photo Previews
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isSi) "වීඩියෝ සහ ඡායාරූප පෙරදසුන්" else "Videos & Photos Preview",
                        style = MaterialTheme.typography.titleMedium,
                        color = KandyanGoldBright,
                        modifier = Modifier.weight(1f)
                    )
                    if (isOwner) {
                        Button(
                            onClick = { showAddMediaDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KandyanGold,
                                contentColor = ObsidianBlack
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("add_artist_media_button")
                        ) {
                            Icon(Icons.Filled.AddLink, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isSi) "සබැඳි / ඡායාරූප" else "Add Media",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        CulturalFilterChip(
                            label = if (isSi) "සියල්ල (${mediaItems.size})" else "All (${mediaItems.size})",
                            selected = mediaFilter == null,
                            onClick = { mediaFilter = null },
                            testTag = "artist_media_filter_all"
                        )
                    }
                    items(ArtistMediaType.entries) { type ->
                        val count = mediaItems.count { it.mediaTypeEnum() == type }
                        CulturalFilterChip(
                            label = "${type.label.get(lang)} ($count)",
                            selected = mediaFilter == type,
                            onClick = { mediaFilter = type },
                            testTag = "artist_media_filter_${type.name.lowercase()}"
                        )
                    }
                }

                if (filteredMedia.isEmpty()) {
                    Surface(
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, HairlineGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isSi) {
                                    if (isOwner) "ඔබේ සමාජ මාධ්‍ය වීඩියෝ ලින්ක් හෝ ඡායාරූප මෙහි එක් කරන්න." else "තවමත් වීඩියෝ හෝ ඡායාරූප එක් කර නොමැත."
                                } else {
                                    "No social media video links or photos added yet."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmSandInk,
                                textAlign = TextAlign.Center
                            )
                            if (isOwner) {
                                OutlinedButton(
                                    onClick = { showAddMediaDialog = true },
                                    border = BorderStroke(1.dp, KandyanGold)
                                ) {
                                    Icon(Icons.Filled.AddLink, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isSi) "වීඩියෝ / ඡායාරූප එක් කරන්න" else "Add Video or Photo", color = KandyanGoldBright)
                                }
                            }
                        }
                    }
                } else {
                    filteredMedia.forEach { item ->
                        ArtistMediaPreviewCard(
                            item = item,
                            canDelete = isOwner,
                            onPreviewClick = {
                                activePlayable = ArtistMediaPlayable(
                                    title = item.title,
                                    url = item.mediaUrl,
                                    platform = item.platformEnum()
                                )
                            },
                            onDeleteClick = { onDeleteMediaItem(item.id) }
                        )
                    }
                }
            }

            KandyanFiligreeDivider()

            // 5. Rate & Comments Section
            RatingAndCommentsSection(
                averageRating = artist.ratingAverage,
                ratingCount = artist.ratingCount.toInt(),
                reviews = reviews,
                currentUserId = currentUserId,
                onSubmitReview = onSubmitReview,
                testTagPrefix = "cloud_artist_review"
            )
        }
    }

    if (showAddMediaDialog) {
        AddArtistMediaDialog(
            onDismiss = { showAddMediaDialog = false },
            onSubmit = { type, title, url ->
                onAddMediaItem(type, title, url)
                showAddMediaDialog = false
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = ObsidianSurface,
            title = { Text(if (isSi) "ශිල්පී පිටුව මකන්නද?" else "Delete Artist Profile?", color = KandyanGoldBright) },
            text = {
                Text(
                    if (isSi) "ඔබේ මෙම ශිල්පී පිටුව ස්ථිරවම ඉවත් වනු ඇත." else "This artist profile will be permanently removed.",
                    color = IvoryInk
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteArtist()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CeremonialCrimson, contentColor = IvoryInk)
                ) {
                    Text(if (isSi) "මකන්න" else "Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(if (isSi) "අවලංගු කරන්න" else "Cancel", color = WarmSandInk)
                }
            }
        )
    }

    activePlayable?.let { media ->
        InAppMediaViewerDialog(
            title = media.title,
            mediaUrl = media.url,
            platform = media.platform,
            onDismiss = { activePlayable = null }
        )
    }
}

@Composable
private fun ArtistMediaPreviewCard(
    item: ArtistMediaItem,
    canDelete: Boolean,
    onPreviewClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI
    val platform = item.platformEnum()
    val isPhoto = item.mediaTypeEnum() == ArtistMediaType.PHOTO || platform == MediaSourcePlatform.IMAGE
    val previewImage = remember(item.mediaUrl, isPhoto) {
        if (isPhoto) item.mediaUrl else youtubeThumbnailUrl(item.mediaUrl)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.72f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPreviewClick)
            .testTag("artist_media_card_${item.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
                    .background(ObsidianBlack),
                contentAlignment = Alignment.Center
            ) {
                if (!previewImage.isNullOrBlank()) {
                    CulturalMediaImage(
                        imageSource = previewImage,
                        fallbackRes = R.drawable.img_jahuta_stage_hero,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (!isPhoto) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ObsidianBlack.copy(alpha = 0.35f))
                        )
                    }
                } else {
                    // Stylish video preview card for Facebook / TikTok / web social video links
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        CeremonialCrimsonContainer,
                                        ObsidianBlack,
                                        KandyanGoldSubtle.copy(alpha = 0.45f)
                                    )
                                )
                            )
                    )
                }

                if (!isPhoto) {
                    Surface(
                        color = KandyanGold.copy(alpha = 0.92f),
                        shape = CircleShape,
                        border = BorderStroke(2.dp, IvoryInk),
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Play Preview",
                                tint = ObsidianBlack,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                Surface(
                    color = ObsidianBlack.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, KandyanGold),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isPhoto) Icons.Filled.Photo else Icons.Filled.OndemandVideo,
                            contentDescription = null,
                            tint = KandyanGoldBright,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = platform.badgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = KandyanGoldBright
                        )
                    }
                }

                if (canDelete) {
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .background(ObsidianBlack.copy(alpha = 0.7f), CircleShape)
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = CeremonialCrimson)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = IvoryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isPhoto) {
                            if (isSi) "ඡායාරූපය විශාල කර බැලීමට ඔබන්න" else "Tap to view photo preview"
                        } else {
                            if (isSi) "ඇප් එක තුළ වීඩියෝව නැරඹීමට ඔබන්න" else "Tap to play video in app"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmSandInk
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SampleArtistDetailSheet(
    artist: ArtistProfile,
    currentUserId: String,
    reviews: List<EntityReview>,
    isFollowing: Boolean,
    onToggleFollow: () -> Unit,
    onSubmitReview: (rating: Int, comment: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val strings = LocalJahutaStrings.current
    val isSi = lang == AppLanguage.SI

    val (blendedAvg, blendedCount) = remember(artist, reviews) {
        computeBlendedRating(artist.baseRating, artist.baseRatingCount, reviews)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ObsidianSurface,
        contentColor = IvoryInk
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(2.dp, KandyanGold),
                    modifier = Modifier.size(76.dp)
                ) {
                    CulturalMediaImage(
                        imageSource = null,
                        fallbackRes = artist.portraitRes,
                        contentDescription = artist.name.get(lang),
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = artist.name.get(lang),
                        style = MaterialTheme.typography.headlineSmall,
                        color = KandyanGoldBright
                    )
                    Text(
                        text = "${artist.role.label.get(lang)} • ${artist.yearsActive} yrs",
                        style = MaterialTheme.typography.labelLarge,
                        color = KandyanGold
                    )
                    Text(
                        text = artist.district.get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSandInk
                    )
                    RatingSummaryPill(average = blendedAvg, count = blendedCount)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FollowButton(
                    isFollowing = isFollowing,
                    onClick = onToggleFollow,
                    modifier = Modifier.weight(1f),
                    testTag = "detail_follow_artist_${artist.id}"
                )
                if (artist.contactPhone.isNotBlank()) {
                    OutlinedButton(
                        onClick = { dialPhoneNumber(context, artist.contactPhone) },
                        border = BorderStroke(1.dp, KandyanGold),
                        modifier = Modifier.height(40.dp).testTag("call_sample_artist_${artist.id}")
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isSi) "අමතන්න" else "Call", color = KandyanGoldBright)
                    }
                }
            }

            Text(
                text = strings.biography,
                style = MaterialTheme.typography.titleMedium,
                color = KandyanGoldBright
            )
            Text(
                text = artist.biography.get(lang),
                style = MaterialTheme.typography.bodyMedium,
                color = IvoryInk
            )

            Text(
                text = strings.signatureWorks,
                style = MaterialTheme.typography.titleMedium,
                color = KandyanGoldBright
            )
            artist.signatureWorks.forEach { work ->
                Surface(
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, HairlineGold),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "• ${work.get(lang)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryInk,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            SocialLinksSection(
                whatsappLink = artist.contactPhone.takeIf { it.isNotBlank() },
                youtubeLink = artist.youtubeLink,
                tiktokLink = null,
                facebookLink = artist.facebookLink
            )

            KandyanFiligreeDivider()

            RatingAndCommentsSection(
                averageRating = blendedAvg,
                ratingCount = blendedCount,
                reviews = reviews,
                currentUserId = currentUserId,
                onSubmitReview = onSubmitReview,
                testTagPrefix = "sample_artist_review"
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEditArtistSheet(
    existingArtist: CloudArtistProfile?,
    defaultName: String,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        artistType: CloudArtistType,
        roleTitle: String,
        district: String,
        contactPhone: String,
        bio: String,
        photoUrl: String?,
        whatsappLink: String?,
        youtubeLink: String?,
        tiktokLink: String?,
        facebookLink: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    var name by remember { mutableStateOf(existingArtist?.name ?: defaultName) }
    var selectedType by remember {
        mutableStateOf(existingArtist?.artistTypeEnum() ?: CloudArtistType.PERFORMER)
    }
    var customRoleTitle by remember {
        mutableStateOf(existingArtist?.roleTitle ?: CloudArtistType.PERFORMER.label.get(lang))
    }
    var district by remember { mutableStateOf(existingArtist?.district ?: "") }
    var contactPhone by remember { mutableStateOf(existingArtist?.contactPhone ?: "") }
    var bio by remember { mutableStateOf(existingArtist?.bio ?: "") }
    var photoUrl by remember { mutableStateOf(existingArtist?.photoUrl ?: "") }
    var whatsappLink by remember { mutableStateOf(existingArtist?.whatsappLink ?: "") }
    var youtubeLink by remember { mutableStateOf(existingArtist?.youtubeLink ?: "") }
    var tiktokLink by remember { mutableStateOf(existingArtist?.tiktokLink ?: "") }
    var facebookLink by remember { mutableStateOf(existingArtist?.facebookLink ?: "") }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            compressPickedImageToDataUri(context, uri, maxDimPx = 400, maxChars = 120_000)?.let {
                photoUrl = it
            }
        }
    }

    val isValid = name.trim().isNotEmpty() && district.trim().isNotEmpty()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ObsidianSurface,
        contentColor = IvoryInk
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existingArtist == null) {
                    if (isSi) "ඔබේ කලා ශිල්පී පිටුව සාදන්න" else "Create Your Artist Profile"
                } else {
                    if (isSi) "ශිල්පී තොරතුරු සංස්කරණය කරන්න" else "Edit Artist Profile"
                },
                style = MaterialTheme.typography.titleLarge,
                color = KandyanGoldBright
            )

            Surface(
                color = ObsidianCard,
                border = BorderStroke(1.dp, KandyanGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                    .testTag("pick_cloud_artist_photo")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CulturalMediaImage(
                        imageSource = photoUrl.takeIf { it.isNotBlank() },
                        fallbackRes = R.drawable.img_jahuta_drama_scene,
                        contentDescription = null,
                        modifier = Modifier.size(58.dp).clip(CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSi) "ශිල්පියාගේ ඡායාරූපය එක් කරන්න" else "Upload Artist Portrait",
                            style = MaterialTheme.typography.titleSmall,
                            color = KandyanGoldBright
                        )
                        Text(
                            text = if (isSi) "ගැලරියෙන් ඡායාරූපයක් තෝරන්න" else "Tap to choose photo",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandInk
                        )
                    }
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = KandyanGoldBright)
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 80) name = it },
                label = { Text(if (isSi) "ශිල්පියාගේ නම *" else "Artist Name *") },
                singleLine = true,
                colors = artistFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_cloud_artist_name")
            )

            Text(
                text = if (isSi) "ඔබ මොන ශිල්පියෙක්ද? *" else "Artist Category / Role *",
                style = MaterialTheme.typography.labelMedium,
                color = KandyanGold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CloudArtistType.entries) { type ->
                    CulturalFilterChip(
                        label = type.label.get(lang),
                        selected = selectedType == type,
                        onClick = {
                            selectedType = type
                            customRoleTitle = type.label.get(lang)
                        },
                        testTag = "select_artist_type_${type.name.lowercase()}"
                    )
                }
            }

            OutlinedTextField(
                value = customRoleTitle,
                onValueChange = { if (it.length <= 60) customRoleTitle = it },
                label = { Text(if (isSi) "ශිල්පී තනතුර / විශේෂත්වය" else "Specialty Title") },
                singleLine = true,
                colors = artistFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_cloud_artist_role_title")
            )

            OutlinedTextField(
                value = district,
                onValueChange = { if (it.length <= 80) district = it },
                label = { Text(if (isSi) "ප්‍රදේශය / දිස්ත්‍රික්කය *" else "District / Province *") },
                singleLine = true,
                colors = artistFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_cloud_artist_district")
            )

            OutlinedTextField(
                value = contactPhone,
                onValueChange = { if (it.length <= 30) contactPhone = it },
                label = { Text(if (isSi) "දුරකථන අංකය (Contact Number)" else "Contact Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                colors = artistFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_cloud_artist_phone")
            )

            OutlinedTextField(
                value = bio,
                onValueChange = { if (it.length <= 500) bio = it },
                label = { Text(if (isSi) "කලා ශිල්පියා පිළිබඳ විස්තර" else "About / Experience") },
                minLines = 2,
                maxLines = 4,
                colors = artistFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_cloud_artist_bio")
            )

            KandyanFiligreeDivider()
            Text(
                text = if (isSi) "සමාජ මාධ්‍ය ගිණුම් සබැඳි (Social Links)" else "Social Media Profile Links",
                style = MaterialTheme.typography.titleMedium,
                color = KandyanGoldBright
            )
            OutlinedTextField(
                value = whatsappLink,
                onValueChange = { if (it.length <= 300) whatsappLink = it },
                label = { Text("WhatsApp Link / Number") },
                singleLine = true,
                colors = artistFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_cloud_artist_wa")
            )
            OutlinedTextField(
                value = youtubeLink,
                onValueChange = { if (it.length <= 300) youtubeLink = it },
                label = { Text("YouTube Channel / Video Link") },
                singleLine = true,
                colors = artistFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_cloud_artist_yt")
            )
            OutlinedTextField(
                value = tiktokLink,
                onValueChange = { if (it.length <= 300) tiktokLink = it },
                label = { Text("TikTok Profile Link") },
                singleLine = true,
                colors = artistFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_cloud_artist_tt")
            )
            OutlinedTextField(
                value = facebookLink,
                onValueChange = { if (it.length <= 300) facebookLink = it },
                label = { Text("Facebook Page / Profile Link") },
                singleLine = true,
                colors = artistFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_cloud_artist_fb")
            )

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    onSave(
                        name.trim(),
                        selectedType,
                        customRoleTitle.trim().ifEmpty { selectedType.label.get(lang) },
                        district.trim(),
                        contactPhone.trim(),
                        bio.trim(),
                        photoUrl.takeIf { it.isNotBlank() },
                        whatsappLink.trim().takeIf { it.isNotEmpty() },
                        youtubeLink.trim().takeIf { it.isNotEmpty() },
                        tiktokLink.trim().takeIf { it.isNotEmpty() },
                        facebookLink.trim().takeIf { it.isNotEmpty() }
                    )
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(containerColor = KandyanGold, contentColor = ObsidianBlack),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_cloud_artist_button")
            ) {
                Icon(Icons.Filled.Person, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isSi) "ශිල්පී පිටුව සුරකින්න" else "Save Artist Profile",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun AddArtistMediaDialog(
    onDismiss: () -> Unit,
    onSubmit: (mediaType: ArtistMediaType, title: String, mediaUrl: String) -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    var mediaType by remember { mutableStateOf(ArtistMediaType.VIDEO) }
    var title by remember { mutableStateOf("") }
    var mediaUrl by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            compressPickedImageToDataUri(context, uri, maxDimPx = 500, maxChars = 140_000)?.let {
                mediaUrl = it
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = {
            Text(
                if (isSi) "වීඩියෝ හෝ ඡායාරූප එක් කරන්න" else "Add Social Video or Photo",
                color = KandyanGoldBright
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ArtistMediaType.entries) { type ->
                        CulturalFilterChip(
                            label = type.label.get(lang),
                            selected = mediaType == type,
                            onClick = { mediaType = type },
                            testTag = "add_artist_media_type_${type.name.lowercase()}"
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 100) title = it },
                    label = { Text(if (isSi) "මාතෘකාව / විස්තරය *" else "Title *") },
                    singleLine = true,
                    colors = artistFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_artist_media_title")
                )
                OutlinedTextField(
                    value = if (mediaUrl.startsWith("data:image/")) "[Gallery Photo Selected]" else mediaUrl,
                    onValueChange = { if (it.length <= 2000) mediaUrl = it },
                    label = {
                        Text(
                            if (mediaType == ArtistMediaType.VIDEO) {
                                if (isSi) "YouTube / Facebook / TikTok වීඩියෝ ලින්ක් *" else "YouTube / FB / TikTok Link *"
                            } else {
                                if (isSi) "ඡායාරූප ලින්ක් (URL) හෝ තෝරන්න *" else "Photo URL or Pick from Device *"
                            }
                        )
                    },
                    singleLine = true,
                    colors = artistFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_artist_media_url")
                )
                if (mediaType == ArtistMediaType.PHOTO) {
                    OutlinedButton(
                        onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        border = BorderStroke(1.dp, KandyanGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (isSi) "දුරකථනයෙන් ඡායාරූපයක් තෝරන්න" else "Pick Photo from Device",
                            color = KandyanGoldBright
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().isNotEmpty() && mediaUrl.trim().isNotEmpty()) {
                        onSubmit(mediaType, title.trim(), mediaUrl.trim())
                    }
                },
                enabled = title.trim().isNotEmpty() && mediaUrl.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = KandyanGold, contentColor = ObsidianBlack),
                modifier = Modifier.testTag("submit_artist_media_button")
            ) {
                Text(if (isSi) "සුරකින්න" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isSi) "අවලංගු කරන්න" else "Cancel", color = WarmSandInk)
            }
        }
    )
}
