package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoLibrary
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
import com.example.model.CloudDramaGroup
import com.example.model.DramaGroup
import com.example.model.EntityReview
import com.example.model.GroupArtistCategory
import com.example.model.GroupArtistMember
import com.example.model.GroupMediaCategory
import com.example.model.GroupMediaItem
import com.example.model.MediaSourcePlatform
import com.example.model.UiState
import com.example.ui.components.CulturalFilterChip
import com.example.ui.components.CulturalMediaImage
import com.example.ui.components.InAppMediaViewerDialog
import com.example.ui.components.KandyanFiligreeDivider
import com.example.ui.components.RatingAndCommentsSection
import com.example.ui.components.RatingSummaryPill
import com.example.ui.components.compressPickedImageToDataUri
import com.example.ui.components.compressPickedImageToHdDataUri
import com.example.ui.components.computeBlendedRating
import com.example.ui.components.dialPhoneNumber
import com.example.ui.components.openExternalUrl
import com.example.ui.components.prepareOriginalMp3ForUpload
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
import java.util.Calendar
import java.util.Locale

private data class PlayableMediaPayload(
    val title: String,
    val url: String,
    val platform: MediaSourcePlatform
)

@Composable
private fun jahutaTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = KandyanGold,
    unfocusedBorderColor = HairlineGold,
    focusedLabelColor = KandyanGoldBright,
    unfocusedLabelColor = WarmSandInk,
    focusedTextColor = IvoryInk,
    unfocusedTextColor = IvoryInk,
    cursorColor = KandyanGoldBright
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CloudDramaGroupDetailSheet(
    group: CloudDramaGroup,
    currentUserId: String,
    isOwner: Boolean,
    isFollowing: Boolean,
    artistsState: UiState<List<GroupArtistMember>>,
    mediaState: UiState<List<GroupMediaItem>>,
    reviewsState: UiState<List<EntityReview>>,
    onToggleFollow: () -> Unit,
    onEditGroup: () -> Unit,
    onDeleteGroup: () -> Unit,
    onAddArtist: (name: String, roleCategory: GroupArtistCategory, roleTitle: String, photoUrl: String?) -> Unit,
    onDeleteArtist: (artistId: String) -> Unit,
    onAddMediaLink: (category: GroupMediaCategory, title: String, mediaUrl: String, chunks: List<String>, mimeType: String?) -> Unit,
    onPlayMp3Media: (GroupMediaItem) -> Unit,
    onUpdateNextShow: (town: String, village: String, showDate: String, showTime: String) -> Unit,
    onDeleteMediaLink: (mediaId: String) -> Unit,
    onSubmitReview: (rating: Int, comment: String) -> Unit,
    onMessageDirector: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    var selectedMediaCategory by remember { mutableStateOf(GroupMediaCategory.SARASWATHI_POOJA) }
    var showAddArtistDialog by remember { mutableStateOf(false) }
    var showAddMediaDialog by remember { mutableStateOf(false) }
    var showNextShowDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var activePlayable by remember { mutableStateOf<PlayableMediaPayload?>(null) }

    val artists = (artistsState as? UiState.Success)?.data.orEmpty()
    val mediaItems = (mediaState as? UiState.Success)?.data.orEmpty()
    val reviews = (reviewsState as? UiState.Success)?.data.orEmpty()
    val categoryMedia = remember(mediaItems, selectedMediaCategory) {
        mediaItems.filter { it.categoryEnum() == selectedMediaCategory }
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
            // 1. Troupe Banner Photo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                CulturalMediaImage(
                    imageSource = group.bannerPhoto,
                    fallbackRes = R.drawable.img_jahuta_stage_hero,
                    contentDescription = group.groupName,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianBlack.copy(alpha = 0.1f), ObsidianBlack.copy(alpha = 0.85f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(color = CeremonialCrimson, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = group.province,
                                style = MaterialTheme.typography.labelMedium,
                                color = KandyanGoldBright,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            color = ObsidianBlack.copy(alpha = 0.8f),
                            border = BorderStroke(1.dp, KandyanGold),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (isSi) "කලාශිල්පීන් ${group.artistCount}" else "${group.artistCount} Artists",
                                style = MaterialTheme.typography.labelMedium,
                                color = KandyanGoldBright,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = group.groupName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = KandyanGoldBright
                    )
                    RatingSummaryPill(
                        average = group.ratingAverage,
                        count = group.ratingCount.toInt()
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
                    testTag = "detail_follow_group_${group.id}"
                )
                if (!isOwner && group.ownerId.isNotBlank() && group.ownerId != currentUserId) {
                    OutlinedButton(
                        onClick = onMessageDirector,
                        border = BorderStroke(1.dp, KandyanGold),
                        modifier = Modifier.height(48.dp).testTag("group_detail_message_button")
                    ) {
                        Icon(Icons.Filled.Chat, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isSi) "මැසෙජ්" else "Message", color = KandyanGoldBright)
                    }
                }
                if (isOwner) {
                    OutlinedButton(
                        onClick = onEditGroup,
                        border = BorderStroke(1.dp, KandyanGold),
                        modifier = Modifier.height(48.dp).testTag("edit_cloud_group_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isSi) "සංස්කරණය" else "Edit", color = KandyanGoldBright)
                    }
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("delete_cloud_group_button")
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = CeremonialCrimson)
                    }
                }
            }

            if (isOwner) {
                Button(
                    onClick = { showNextShowDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CeremonialCrimson,
                        contentColor = KandyanGoldBright
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("next_show_button")
                ) {
                    Icon(Icons.Filled.EventAvailable, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isSi) "ඊළඟ සංදර්ශනය එක් කරන්න / යාවත්කාලීන කරන්න" else "ඊළඟ සංදර්ශනය • Set Next Show",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (group.hasNextShow()) {
                NextShowHighlightCard(
                    town = group.nextShowTown,
                    village = group.nextShowVillage,
                    showDate = group.nextShowDate,
                    showTime = group.nextShowTime,
                    isFollowing = isFollowing,
                    isSi = isSi
                )
            }

            if (group.description.isNotBlank()) {
                Text(
                    text = group.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = IvoryInk
                )
            }

            // 2. Highlighted Gold Director Card
            DirectorHighlightCard(
                directorName = group.directorName,
                directorPhone = group.directorPhone,
                directorPhoto = group.directorPhoto,
                fallbackRes = R.drawable.img_jahuta_drama_scene,
                onCallClick = { dialPhoneNumber(context, group.directorPhone) }
            )

            // 3. Booking Contact Person Card
            if (group.bookingContactName.isNotBlank() || group.bookingContactPhone.isNotBlank()) {
                BookingContactCard(
                    contactName = group.bookingContactName.ifBlank { group.directorName },
                    contactPhone = group.bookingContactPhone,
                    onCallClick = { dialPhoneNumber(context, group.bookingContactPhone) }
                )
            }

            // 4. Troupe Artists (Dialogue Artists, Wikata Comedians, Singers, etc.)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isSi) "දෙබස් කථන, විකට සහ කලා ශිල්පීන්" else "Dialogue, Comedy & Troupe Artists",
                        style = MaterialTheme.typography.titleMedium,
                        color = KandyanGoldBright,
                        modifier = Modifier.weight(1f)
                    )
                    if (isOwner) {
                        OutlinedButton(
                            onClick = { showAddArtistDialog = true },
                            border = BorderStroke(1.dp, KandyanGold),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("add_group_artist_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isSi) "ශිල්පියෙකු එක් කරන්න" else "Add Artist", color = KandyanGoldBright, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                if (artists.isEmpty()) {
                    Surface(
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, HairlineGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isSi) {
                                if (isOwner) "දෙබස් කථන ශිල්පීන්, විකට රංගන ශිල්පීන් සහ කලා ශිල්පිනියන්ගේ ඡායාරූප හා නම් එක් කරන්න."
                                else "තවමත් කලා ශිල්පීන්ගේ ඡායාරූප එක් කර නොමැත."
                            } else {
                                "No featured troupe artist cards added yet."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandInk,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(artists, key = { it.id }) { artist ->
                            GoldArtistPortraitCard(
                                name = artist.name,
                                roleLabel = artist.roleTitle,
                                photoUrl = artist.photoUrl,
                                fallbackRes = R.drawable.img_jahuta_drama_scene,
                                canDelete = isOwner,
                                onDelete = { onDeleteArtist(artist.id) }
                            )
                        }
                    }
                }
            }

            // 5. Social Links Row (WhatsApp, YouTube, TikTok, Facebook)
            SocialLinksSection(
                whatsappLink = group.whatsappLink,
                youtubeLink = group.youtubeLink,
                tiktokLink = group.tiktokLink,
                facebookLink = group.facebookLink
            )

            KandyanFiligreeDivider()

            // 6. Past Shows & Upcoming Locations
            if (group.pastPerformances.isNotEmpty()) {
                ScheduleListCard(
                    icon = Icons.Filled.History,
                    title = if (isSi) "ගිය අවුරුදු වල සම්පූර්ණ සංදර්ශන මාලා" else "Past Complete Performance Series",
                    entries = group.pastPerformances
                )
            }
            if (group.upcomingLocations.isNotEmpty()) {
                ScheduleListCard(
                    icon = Icons.Filled.LocationOn,
                    title = if (isSi) "ඉදිරියේදී ප්‍රසංග ඇති ස්ථාන" else "Upcoming Show Locations",
                    entries = group.upcomingLocations
                )
            }

            KandyanFiligreeDivider()

            // 7. Categorized Videos & Photos (4 categories + Add Link + In-App Playback)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isSi) "සංදර්ශන වීඩියෝ සහ ඡායාරූප" else "Performance Videos & Photos",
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
                            modifier = Modifier.testTag("add_media_link_button")
                        ) {
                            Icon(Icons.Filled.AddLink, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isSi) "සබැඳි එකතු කිරීමට" else "Add Link",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GroupMediaCategory.entries) { cat ->
                        CulturalFilterChip(
                            label = cat.label.get(lang),
                            selected = selectedMediaCategory == cat,
                            onClick = { selectedMediaCategory = cat },
                            testTag = "group_media_tab_${cat.name.lowercase()}"
                        )
                    }
                }

                if (categoryMedia.isEmpty()) {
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
                                text = if (isSi) "මෙම කොටස සඳහා තවමත් සබැඳි එක් කර නොමැත." else "No links or photos added in this category yet.",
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
                                    Text(if (isSi) "සබැඳි එකතු කිරීමට" else "Add YouTube / FB Link", color = KandyanGoldBright)
                                }
                            }
                        }
                    }
                } else {
                    categoryMedia.forEach { item ->
                        val platform = item.platformEnum()
                        val preview = if (platform == MediaSourcePlatform.IMAGE) {
                            item.mediaUrl
                        } else {
                            youtubeThumbnailUrl(item.mediaUrl)
                        }
                        MediaItemRowCard(
                            title = item.title,
                            platform = platform,
                            previewImageUrl = preview,
                            canDelete = isOwner,
                            onPlayClick = {
                                if (platform == MediaSourcePlatform.MP3) {
                                    onPlayMp3Media(item)
                                } else {
                                    activePlayable = PlayableMediaPayload(
                                        title = item.title,
                                        url = item.mediaUrl,
                                        platform = platform
                                    )
                                }
                            },
                            onDeleteClick = { onDeleteMediaLink(item.id) }
                        )
                    }
                }
            }

            KandyanFiligreeDivider()

            // 8. Star Rating & Comments
            RatingAndCommentsSection(
                averageRating = group.ratingAverage,
                ratingCount = group.ratingCount.toInt(),
                reviews = reviews,
                currentUserId = currentUserId,
                onSubmitReview = onSubmitReview,
                testTagPrefix = "cloud_group_review"
            )
        }
    }

    if (showAddArtistDialog) {
        AddGroupArtistDialog(
            onDismiss = { showAddArtistDialog = false },
            onSubmit = { name, cat, roleTitle, photoUrl ->
                onAddArtist(name, cat, roleTitle, photoUrl)
                showAddArtistDialog = false
            }
        )
    }

    if (showNextShowDialog) {
        NextShowScheduleDialog(
            existingTown = group.nextShowTown,
            existingVillage = group.nextShowVillage,
            existingDate = group.nextShowDate,
            existingTime = group.nextShowTime,
            onDismiss = { showNextShowDialog = false },
            onSubmit = { town, village, date, time ->
                onUpdateNextShow(town, village, date, time)
                showNextShowDialog = false
            }
        )
    }

    if (showAddMediaDialog) {
        AddGroupMediaLinkDialog(
            initialCategory = selectedMediaCategory,
            onDismiss = { showAddMediaDialog = false },
            onSubmit = { cat, title, url, chunks, mime ->
                selectedMediaCategory = cat
                onAddMediaLink(cat, title, url, chunks, mime)
                showAddMediaDialog = false
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = ObsidianSurface,
            title = { Text(if (isSi) "කණ්ඩායම මකන්නද?" else "Delete Drama Group?", color = KandyanGoldBright) },
            text = {
                Text(
                    if (isSi) "මෙම නාට්‍ය කණ්ඩායම් පිටුව ස්ථිරවම ඉවත් වනු ඇත." else "This drama group page will be permanently removed.",
                    color = IvoryInk
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteGroup()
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SampleDramaGroupDetailSheet(
    group: DramaGroup,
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

    var selectedMediaCategory by remember { mutableStateOf(GroupMediaCategory.SARASWATHI_POOJA) }
    var activePlayable by remember { mutableStateOf<PlayableMediaPayload?>(null) }
    val (blendedAvg, blendedCount) = remember(group, reviews) {
        computeBlendedRating(group.baseRating, group.baseRatingCount, reviews)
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                CulturalMediaImage(
                    imageSource = null,
                    fallbackRes = group.bannerRes,
                    contentDescription = group.name.get(lang),
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(ObsidianBlack.copy(alpha = 0.1f), ObsidianBlack.copy(alpha = 0.85f))))
                )
                Column(
                    modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(color = CeremonialCrimson, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "${group.originDistrict.get(lang)} • Est. ${group.foundedYear}",
                                style = MaterialTheme.typography.labelMedium,
                                color = KandyanGoldBright,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            color = ObsidianBlack.copy(alpha = 0.8f),
                            border = BorderStroke(1.dp, KandyanGold),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (isSi) "කලාශිල්පීන් ${group.artistCount}" else "${group.artistCount} Artists",
                                style = MaterialTheme.typography.labelMedium,
                                color = KandyanGoldBright,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = group.name.get(lang),
                        style = MaterialTheme.typography.headlineMedium,
                        color = KandyanGoldBright
                    )
                    RatingSummaryPill(average = blendedAvg, count = blendedCount)
                }
            }

            FollowButton(
                isFollowing = isFollowing,
                onClick = onToggleFollow,
                modifier = Modifier.fillMaxWidth(),
                testTag = "detail_follow_group_${group.id}"
            )

            Text(text = group.description.get(lang), style = MaterialTheme.typography.bodyMedium, color = IvoryInk)

            DirectorHighlightCard(
                directorName = group.directorName.get(lang),
                directorPhone = group.directorPhone,
                directorPhoto = null,
                fallbackRes = group.directorPhotoRes,
                onCallClick = { dialPhoneNumber(context, group.directorPhone) }
            )

            BookingContactCard(
                contactName = group.bookingContactName.get(lang),
                contactPhone = group.bookingContactPhone,
                onCallClick = { dialPhoneNumber(context, group.bookingContactPhone) }
            )

            if (group.featuredArtists.isNotEmpty()) {
                Text(
                    text = if (isSi) "දෙබස් කථන, විකට සහ කලා ශිල්පීන්" else "Dialogue, Comedy & Troupe Artists",
                    style = MaterialTheme.typography.titleMedium,
                    color = KandyanGoldBright
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(group.featuredArtists) { artist ->
                        GoldArtistPortraitCard(
                            name = artist.name.get(lang),
                            roleLabel = artist.roleCategory.label.get(lang),
                            photoUrl = null,
                            fallbackRes = artist.portraitRes,
                            canDelete = false,
                            onDelete = {}
                        )
                    }
                }
            }

            SocialLinksSection(
                whatsappLink = group.whatsappLink,
                youtubeLink = group.youtubeLink,
                tiktokLink = group.tiktokLink,
                facebookLink = group.facebookLink
            )

            KandyanFiligreeDivider()

            ScheduleListCard(
                icon = Icons.Filled.History,
                title = strings.performanceHistory,
                entries = group.performanceHistory.map { it.get(lang) }
            )

            if (group.upcomingLocations.isNotEmpty()) {
                ScheduleListCard(
                    icon = Icons.Filled.LocationOn,
                    title = if (isSi) "ඉදිරියේදී ප්‍රසංග ඇති ස්ථාන" else "Upcoming Show Locations",
                    entries = group.upcomingLocations.map { it.get(lang) }
                )
            }

            if (group.sampleMedia.isNotEmpty()) {
                KandyanFiligreeDivider()
                Text(
                    text = if (isSi) "සංදර්ශන වීඩියෝ සහ ඡායාරූප" else "Performance Videos & Photos",
                    style = MaterialTheme.typography.titleMedium,
                    color = KandyanGoldBright
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GroupMediaCategory.entries) { cat ->
                        CulturalFilterChip(
                            label = cat.label.get(lang),
                            selected = selectedMediaCategory == cat,
                            onClick = { selectedMediaCategory = cat },
                            testTag = "sample_group_media_tab_${cat.name.lowercase()}"
                        )
                    }
                }
                val filtered = group.sampleMedia.filter { it.category == selectedMediaCategory }
                if (filtered.isEmpty()) {
                    Text(
                        text = if (isSi) "මෙම කොටසේ සබැඳි නොමැත." else "No links in this category.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSandInk
                    )
                } else {
                    filtered.forEach { item ->
                        MediaItemRowCard(
                            title = item.title.get(lang),
                            platform = item.platform,
                            previewImageUrl = youtubeThumbnailUrl(item.mediaUrl),
                            canDelete = false,
                            onPlayClick = {
                                activePlayable = PlayableMediaPayload(
                                    title = item.title.get(lang),
                                    url = item.mediaUrl,
                                    platform = item.platform
                                )
                            },
                            onDeleteClick = {}
                        )
                    }
                }
            }

            KandyanFiligreeDivider()

            RatingAndCommentsSection(
                averageRating = blendedAvg,
                ratingCount = blendedCount,
                reviews = reviews,
                currentUserId = currentUserId,
                onSubmitReview = onSubmitReview,
                testTagPrefix = "sample_group_review"
            )
        }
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
private fun DirectorHighlightCard(
    directorName: String,
    directorPhone: String,
    directorPhoto: String?,
    fallbackRes: Int,
    onCallClick: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.8.dp, KandyanGoldBright),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            KandyanGoldSubtle.copy(alpha = 0.5f),
                            ObsidianCard
                        )
                    )
                )
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = KandyanGoldBright,
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = ObsidianBlack, modifier = Modifier.size(15.dp))
                    Text(
                        text = if (isSi) "කණ්ඩායමේ අධ්‍යක්ෂකවරයා" else "TROUPE DIRECTOR",
                        style = MaterialTheme.typography.labelMedium,
                        color = ObsidianBlack
                    )
                }
            }

            Surface(
                shape = CircleShape,
                border = BorderStroke(2.5.dp, KandyanGoldBright),
                color = ObsidianBlack,
                modifier = Modifier.size(96.dp)
            ) {
                CulturalMediaImage(
                    imageSource = directorPhoto,
                    fallbackRes = fallbackRes,
                    contentDescription = directorName,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            }

            Text(
                text = directorName,
                style = MaterialTheme.typography.titleLarge,
                color = KandyanGoldBright,
                textAlign = TextAlign.Center
            )

            if (directorPhone.isNotBlank()) {
                Button(
                    onClick = onCallClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KandyanGold,
                        contentColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("director_call_button")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isSi) "අධ්‍යක්ෂකට ඇමතුමක් ගන්න • $directorPhone" else "Call Director • $directorPhone",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun BookingContactCard(
    contactName: String,
    contactPhone: String,
    onCallClick: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    Surface(
        color = ObsidianCard,
        border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = CeremonialCrimsonContainer,
                shape = CircleShape,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.EventAvailable, contentDescription = null, tint = KandyanGoldBright)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isSi) "සංදර්ශන දින වෙන් කර ගැනීමට" else "For Show Date Bookings",
                    style = MaterialTheme.typography.labelMedium,
                    color = KandyanGold
                )
                Text(
                    text = contactName,
                    style = MaterialTheme.typography.titleSmall,
                    color = IvoryInk
                )
                if (contactPhone.isNotBlank()) {
                    Text(
                        text = contactPhone,
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSandInk
                    )
                }
            }
            if (contactPhone.isNotBlank()) {
                Button(
                    onClick = onCallClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KandyanGoldSubtle,
                        contentColor = KandyanGoldBright
                    ),
                    border = BorderStroke(1.dp, KandyanGold),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.height(48.dp).testTag("booking_call_button")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isSi) "අමතන්න" else "Call")
                }
            }
        }
    }
}

@Composable
private fun GoldArtistPortraitCard(
    name: String,
    roleLabel: String,
    photoUrl: String?,
    fallbackRes: Int,
    canDelete: Boolean,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.7f)),
        modifier = Modifier.width(136.dp)
    ) {
        Box {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, KandyanGoldBright),
                    color = ObsidianBlack,
                    modifier = Modifier.size(72.dp)
                ) {
                    CulturalMediaImage(
                        imageSource = photoUrl,
                        fallbackRes = fallbackRes,
                        contentDescription = name,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                }
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall,
                    color = KandyanGoldBright,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    color = KandyanGoldSubtle.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = roleLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = IvoryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            if (canDelete) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.align(Alignment.TopEnd).size(28.dp)
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "Remove", tint = CeremonialCrimson, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SocialLinksSection(
    whatsappLink: String?,
    youtubeLink: String?,
    tiktokLink: String?,
    facebookLink: String?
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    val links = listOfNotNull(
        whatsappLink?.takeIf { it.isNotBlank() }?.let { Triple("WhatsApp", it, true) },
        youtubeLink?.takeIf { it.isNotBlank() }?.let { Triple("YouTube", it, false) },
        tiktokLink?.takeIf { it.isNotBlank() }?.let { Triple("TikTok", it, false) },
        facebookLink?.takeIf { it.isNotBlank() }?.let { Triple("Facebook", it, false) }
    )
    if (links.isEmpty()) return

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = if (isSi) "සමාජ මාධ්‍ය සහ සම්බන්ධතා" else "Social & Media Channels",
            style = MaterialTheme.typography.titleMedium,
            color = KandyanGoldBright
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            links.forEach { (label, url, isWa) ->
                val icon = when (label) {
                    "WhatsApp" -> Icons.Filled.Chat
                    "YouTube" -> Icons.Filled.OndemandVideo
                    "TikTok" -> Icons.Filled.Movie
                    else -> Icons.Filled.Public
                }
                OutlinedButton(
                    onClick = { openExternalUrl(context, url, isWhatsApp = isWa) },
                    border = BorderStroke(1.dp, KandyanGold),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ObsidianCard,
                        contentColor = KandyanGoldBright
                    ),
                    modifier = Modifier.height(44.dp).testTag("social_${label.lowercase()}")
                ) {
                    Icon(icon, contentDescription = label, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(label, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun ScheduleListCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    entries: List<String>
) {
    Surface(
        color = ObsidianCard,
        border = BorderStroke(1.dp, HairlineGold),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(18.dp))
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = KandyanGoldBright)
            }
            entries.forEach { entry ->
                Text(text = "• $entry", style = MaterialTheme.typography.bodySmall, color = IvoryInk)
            }
        }
    }
}

@Composable
private fun MediaItemRowCard(
    title: String,
    platform: MediaSourcePlatform,
    previewImageUrl: String?,
    canDelete: Boolean,
    onPlayClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Surface(
        color = ObsidianCard,
        border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlayClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!previewImageUrl.isNullOrBlank()) {
                Box(
                    modifier = Modifier.size(60.dp).clip(RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    CulturalMediaImage(
                        imageSource = previewImageUrl,
                        fallbackRes = R.drawable.img_jahuta_drama_scene,
                        contentDescription = title,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (platform != MediaSourcePlatform.IMAGE) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ObsidianBlack.copy(alpha = 0.35f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = KandyanGoldBright,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            } else {
                Surface(
                    color = CeremonialCrimsonContainer,
                    border = BorderStroke(1.dp, KandyanGold),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when (platform) {
                                MediaSourcePlatform.IMAGE -> Icons.Filled.Photo
                                MediaSourcePlatform.MP3 -> Icons.Filled.MusicNote
                                else -> Icons.Filled.PlayArrow
                            },
                            contentDescription = null,
                            tint = KandyanGoldBright
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = IvoryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    color = KandyanGoldSubtle,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = platform.badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = KandyanGoldBright,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            if (canDelete) {
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = CeremonialCrimson)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEditDramaGroupSheet(
    existingGroup: CloudDramaGroup?,
    defaultDirectorName: String,
    onDismiss: () -> Unit,
    onSave: (
        groupName: String,
        province: String,
        bannerPhoto: String?,
        description: String,
        artistCount: Int,
        directorName: String,
        directorPhone: String,
        directorPhoto: String?,
        bookingContactName: String,
        bookingContactPhone: String,
        pastPerformances: List<String>,
        upcomingLocations: List<String>,
        whatsappLink: String?,
        youtubeLink: String?,
        tiktokLink: String?,
        facebookLink: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    var groupName by remember { mutableStateOf(existingGroup?.groupName ?: "") }
    var province by remember { mutableStateOf(existingGroup?.province ?: "") }
    var bannerPhoto by remember { mutableStateOf(existingGroup?.bannerPhoto ?: "") }
    var description by remember { mutableStateOf(existingGroup?.description ?: "") }
    var artistCountText by remember { mutableStateOf((existingGroup?.artistCount ?: 15L).toString()) }

    var directorName by remember { mutableStateOf(existingGroup?.directorName ?: defaultDirectorName) }
    var directorPhone by remember { mutableStateOf(existingGroup?.directorPhone ?: "") }
    var directorPhoto by remember { mutableStateOf(existingGroup?.directorPhoto ?: "") }

    var bookingContactName by remember { mutableStateOf(existingGroup?.bookingContactName ?: "") }
    var bookingContactPhone by remember { mutableStateOf(existingGroup?.bookingContactPhone ?: "") }

    var pastShowsText by remember {
        mutableStateOf(existingGroup?.pastPerformances?.joinToString("\n") ?: "")
    }
    var upcomingLocationsText by remember {
        mutableStateOf(existingGroup?.upcomingLocations?.joinToString("\n") ?: "")
    }

    var whatsappLink by remember { mutableStateOf(existingGroup?.whatsappLink ?: "") }
    var youtubeLink by remember { mutableStateOf(existingGroup?.youtubeLink ?: "") }
    var tiktokLink by remember { mutableStateOf(existingGroup?.tiktokLink ?: "") }
    var facebookLink by remember { mutableStateOf(existingGroup?.facebookLink ?: "") }

    val bannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            compressPickedImageToHdDataUri(context, uri, maxDimPx = 1080, maxChars = 550_000)?.let {
                bannerPhoto = it
            }
        }
    }
    val directorPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            compressPickedImageToDataUri(context, uri, maxDimPx = 380, maxChars = 110_000)?.let {
                directorPhoto = it
            }
        }
    }

    val isValid = groupName.trim().isNotEmpty() && province.trim().isNotEmpty() && directorName.trim().isNotEmpty()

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
                text = if (existingGroup == null) {
                    if (isSi) "ඔබේ නාට්‍ය කණ්ඩායම් පිටුව සාදන්න" else "Create Drama Group Page"
                } else {
                    if (isSi) "නාට්‍ය කණ්ඩායම සංස්කරණය කරන්න" else "Edit Drama Group Page"
                },
                style = MaterialTheme.typography.titleLarge,
                color = KandyanGoldBright
            )

            // Troupe Banner Photo Picker
            Surface(
                color = ObsidianCard,
                border = BorderStroke(1.dp, KandyanGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                    .testTag("pick_group_banner_photo")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CulturalMediaImage(
                        imageSource = bannerPhoto.takeIf { it.isNotBlank() },
                        fallbackRes = R.drawable.img_jahuta_stage_hero,
                        contentDescription = null,
                        modifier = Modifier.size(60.dp).clip(RoundedCornerShape(10.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSi) "කලාසංගමයේ ඡායාරූපය එක් කරන්න" else "Upload Troupe Banner Photo",
                            style = MaterialTheme.typography.titleSmall,
                            color = KandyanGoldBright
                        )
                        Text(
                            text = if (isSi) "ගැලරියෙන් ඡායාරූපයක් තෝරන්න" else "Tap to choose photo from gallery",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandInk
                        )
                    }
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = KandyanGoldBright)
                }
            }

            OutlinedTextField(
                value = groupName,
                onValueChange = { if (it.length <= 100) groupName = it },
                label = { Text(if (isSi) "කණ්ඩායමේ නම *" else "Drama Group Name *") },
                singleLine = true,
                colors = jahutaTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_group_name")
            )
            OutlinedTextField(
                value = province,
                onValueChange = { if (it.length <= 80) province = it },
                label = { Text(if (isSi) "කණ්ඩායම අයත් පළාත / ප්‍රදේශය *" else "Province / District *") },
                singleLine = true,
                colors = jahutaTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_group_province")
            )
            OutlinedTextField(
                value = artistCountText,
                onValueChange = { if (it.length <= 3 && it.all { ch -> ch.isDigit() }) artistCountText = it },
                label = { Text(if (isSi) "කලාශිල්පීන් ගණන" else "Number of Artists") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = jahutaTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_group_artist_count")
            )
            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= 600) description = it },
                label = { Text(if (isSi) "කණ්ඩායම පිළිබඳ විස්තර" else "About the Troupe") },
                minLines = 2,
                maxLines = 4,
                colors = jahutaTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_group_description")
            )

            KandyanFiligreeDivider()
            Text(
                text = if (isSi) "අධ්‍යක්ෂකවරයාගේ තොරතුරු (Gold Highlight)" else "Director Details (Highlighted)",
                style = MaterialTheme.typography.titleMedium,
                color = KandyanGoldBright
            )

            Surface(
                color = ObsidianCard,
                border = BorderStroke(1.dp, KandyanGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        directorPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                    .testTag("pick_director_photo")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CulturalMediaImage(
                        imageSource = directorPhoto.takeIf { it.isNotBlank() },
                        fallbackRes = R.drawable.img_jahuta_drama_scene,
                        contentDescription = null,
                        modifier = Modifier.size(52.dp).clip(CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSi) "අධ්‍යක්ෂකවරයාගේ ඡායාරූපය" else "Director Portrait Photo",
                            style = MaterialTheme.typography.titleSmall,
                            color = KandyanGoldBright
                        )
                        Text(
                            text = if (isSi) "ඡායාරූපයක් තෝරන්න" else "Tap to choose photo",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandInk
                        )
                    }
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = KandyanGoldBright)
                }
            }

            OutlinedTextField(
                value = directorName,
                onValueChange = { if (it.length <= 80) directorName = it },
                label = { Text(if (isSi) "කණ්ඩායමේ අධ්‍යක්ෂකවරයාගේ නම *" else "Director Name *") },
                singleLine = true,
                colors = jahutaTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_director_name")
            )
            OutlinedTextField(
                value = directorPhone,
                onValueChange = { if (it.length <= 30) directorPhone = it },
                label = { Text(if (isSi) "අධ්‍යක්ෂකගේ දුරකථන අංකය (Direct Call)" else "Director Phone Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                colors = jahutaTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_director_phone")
            )

            KandyanFiligreeDivider()
            Text(
                text = if (isSi) "සංදර්ශන දින වෙන් කර ගැනීමට සම්බන්ධතා" else "Show Booking Contact Person",
                style = MaterialTheme.typography.titleMedium,
                color = KandyanGoldBright
            )
            OutlinedTextField(
                value = bookingContactName,
                onValueChange = { if (it.length <= 80) bookingContactName = it },
                label = { Text(if (isSi) "කතා කළ යුතු පුද්ගලයාගේ නම" else "Booking Contact Name") },
                singleLine = true,
                colors = jahutaTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_booking_name")
            )
            OutlinedTextField(
                value = bookingContactPhone,
                onValueChange = { if (it.length <= 30) bookingContactPhone = it },
                label = { Text(if (isSi) "දින වෙන් කර ගැනීමේ දුරකථන අංකය" else "Booking Phone Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                colors = jahutaTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_booking_phone")
            )

            KandyanFiligreeDivider()
            OutlinedTextField(
                value = pastShowsText,
                onValueChange = { pastShowsText = it },
                label = { Text(if (isSi) "ගිය අවුරුදු වල සංදර්ශන මාලා (පේළිය බැගින්)" else "Past Performance Series (one per line)") },
                minLines = 2,
                maxLines = 5,
                colors = jahutaTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_past_shows")
            )
            OutlinedTextField(
                value = upcomingLocationsText,
                onValueChange = { upcomingLocationsText = it },
                label = { Text(if (isSi) "ඉදිරියේදී ප්‍රසංග ඇති ස්ථාන (පේළිය බැගින්)" else "Upcoming Show Locations (one per line)") },
                minLines = 2,
                maxLines = 5,
                colors = jahutaTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_upcoming_locations")
            )

            KandyanFiligreeDivider()
            Text(
                text = if (isSi) "සමාජ මාධ්‍ය සබැඳි (Social Links)" else "Social Links",
                style = MaterialTheme.typography.titleMedium,
                color = KandyanGoldBright
            )
            OutlinedTextField(
                value = whatsappLink,
                onValueChange = { if (it.length <= 300) whatsappLink = it },
                label = { Text("WhatsApp Link / Number") },
                singleLine = true,
                colors = jahutaTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_whatsapp_link")
            )
            OutlinedTextField(
                value = youtubeLink,
                onValueChange = { if (it.length <= 300) youtubeLink = it },
                label = { Text("YouTube Link") },
                singleLine = true,
                colors = jahutaTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_youtube_link")
            )
            OutlinedTextField(
                value = tiktokLink,
                onValueChange = { if (it.length <= 300) tiktokLink = it },
                label = { Text("TikTok Link") },
                singleLine = true,
                colors = jahutaTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_tiktok_link")
            )
            OutlinedTextField(
                value = facebookLink,
                onValueChange = { if (it.length <= 300) facebookLink = it },
                label = { Text("Facebook Link") },
                singleLine = true,
                colors = jahutaTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_facebook_link")
            )

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    val count = artistCountText.toIntOrNull()?.coerceIn(1, 500) ?: 15
                    val pastList = pastShowsText.lines().map { it.trim() }.filter { it.isNotEmpty() }.take(30)
                    val upcomingList = upcomingLocationsText.lines().map { it.trim() }.filter { it.isNotEmpty() }.take(30)
                    onSave(
                        groupName.trim(),
                        province.trim(),
                        bannerPhoto.takeIf { it.isNotBlank() },
                        description.trim(),
                        count,
                        directorName.trim(),
                        directorPhone.trim(),
                        directorPhoto.takeIf { it.isNotBlank() },
                        bookingContactName.trim(),
                        bookingContactPhone.trim(),
                        pastList,
                        upcomingList,
                        whatsappLink.trim().takeIf { it.isNotEmpty() },
                        youtubeLink.trim().takeIf { it.isNotEmpty() },
                        tiktokLink.trim().takeIf { it.isNotEmpty() },
                        facebookLink.trim().takeIf { it.isNotEmpty() }
                    )
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(containerColor = KandyanGold, contentColor = ObsidianBlack),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_cloud_group_button")
            ) {
                Icon(Icons.Filled.Groups, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isSi) "කණ්ඩායම් පිටුව සුරකින්න" else "Save Drama Group Page",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun AddGroupArtistDialog(
    onDismiss: () -> Unit,
    onSubmit: (name: String, roleCategory: GroupArtistCategory, roleTitle: String, photoUrl: String?) -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    var name by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(GroupArtistCategory.DIALOGUE) }
    var photoData by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            photoData = compressPickedImageToDataUri(context, uri, maxDimPx = 360, maxChars = 110_000)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = {
            Text(
                if (isSi) "කලා ශිල්පියෙකු එක් කරන්න" else "Add Troupe Artist",
                color = KandyanGoldBright
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, KandyanGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                        .testTag("pick_troupe_artist_photo")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CulturalMediaImage(
                            imageSource = photoData,
                            fallbackRes = R.drawable.img_jahuta_drama_scene,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp).clip(CircleShape)
                        )
                        Text(
                            text = if (isSi) "ශිල්පියාගේ ඡායාරූපය තෝරන්න" else "Choose Artist Photo",
                            style = MaterialTheme.typography.labelLarge,
                            color = KandyanGoldBright
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 80) name = it },
                    label = { Text(if (isSi) "ශිල්පියාගේ නම *" else "Artist Name *") },
                    singleLine = true,
                    colors = jahutaTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_artist_name")
                )
                Text(
                    text = if (isSi) "ශිල්පී කාණ්ඩය" else "Artist Role",
                    style = MaterialTheme.typography.labelMedium,
                    color = KandyanGold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(GroupArtistCategory.entries) { cat ->
                        CulturalFilterChip(
                            label = cat.label.get(lang),
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            testTag = "add_artist_role_${cat.name.lowercase()}"
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = name.trim()
                    if (clean.isNotEmpty()) {
                        onSubmit(clean, selectedCategory, selectedCategory.label.get(lang), photoData)
                    }
                },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = KandyanGold, contentColor = ObsidianBlack),
                modifier = Modifier.testTag("submit_group_artist_button")
            ) {
                Text(if (isSi) "එක් කරන්න" else "Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isSi) "අවලංගු කරන්න" else "Cancel", color = WarmSandInk)
            }
        }
    )
}

@Composable
private fun NextShowHighlightCard(
    town: String,
    village: String,
    showDate: String,
    showTime: String,
    isFollowing: Boolean,
    isSi: Boolean
) {
    Surface(
        color = CeremonialCrimsonContainer.copy(alpha = 0.72f),
        border = BorderStroke(1.5.dp, KandyanGoldBright),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("next_show_highlight_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.EventAvailable, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(20.dp))
                Text(
                    text = if (isSi) "ඊළඟ සංදර්ශනය (Next Live Show)" else "Next Scheduled Show",
                    style = MaterialTheme.typography.titleSmall,
                    color = KandyanGoldBright
                )
            }
            val location = listOf(town.trim(), village.trim()).filter { it.isNotEmpty() }.joinToString(" • ")
            if (location.isNotEmpty()) {
                Text(
                    text = if (isSi) "ස්ථානය: $location" else "Location: $location",
                    style = MaterialTheme.typography.bodyMedium,
                    color = IvoryInk
                )
            }
            Text(
                text = buildString {
                    append(if (isSi) "දිනය: $showDate" else "Date: $showDate")
                    if (showTime.isNotBlank()) {
                        append(if (isSi) "  •  වේලාව: $showTime" else "  •  Time: $showTime")
                    }
                },
                style = MaterialTheme.typography.labelLarge,
                color = KandyanGoldBright
            )
            Text(
                text = if (isFollowing) {
                    if (isSi) "✓ ඔබ මෙම කණ්ඩායම අනුගමනය කරන බැවින් අදාල දවසේදී දැනුම්දීමක් ලැබෙනු ඇත."
                    else "✓ Following alert enabled — you'll get a notification on show day."
                } else {
                    if (isSi) "අදාල දවසේ දැනුම්දීම් ලබා ගැනීමට මෙම කණ්ඩායම Follow කරන්න."
                    else "Follow this group to receive a day-of show notification."
                },
                style = MaterialTheme.typography.labelSmall,
                color = WarmSandInk
            )
        }
    }
}

@Composable
private fun NextShowScheduleDialog(
    existingTown: String,
    existingVillage: String,
    existingDate: String,
    existingTime: String,
    onDismiss: () -> Unit,
    onSubmit: (town: String, village: String, showDate: String, showTime: String) -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    var town by remember { mutableStateOf(existingTown) }
    var village by remember { mutableStateOf(existingVillage) }
    var showDate by remember {
        mutableStateOf(
            existingDate.ifBlank {
                val cal = Calendar.getInstance()
                String.format(
                    Locale.US,
                    "%04d-%02d-%02d",
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.DAY_OF_MONTH)
                )
            }
        )
    }
    var showTime by remember { mutableStateOf(existingTime.ifBlank { "8:30 PM" }) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = {
            Text(
                text = if (isSi) "ඊළඟ සංදර්ශනය සැලසුම් කරන්න" else "Schedule Next Show",
                color = KandyanGoldBright
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = town,
                    onValueChange = { if (it.length <= 80) town = it },
                    label = { Text(if (isSi) "නගරය / ටවුන් එක *" else "Town / City *") },
                    singleLine = true,
                    colors = jahutaTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_next_show_town")
                )
                OutlinedTextField(
                    value = village,
                    onValueChange = { if (it.length <= 80) village = it },
                    label = { Text(if (isSi) "ගම (Village)" else "Village") },
                    singleLine = true,
                    colors = jahutaTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_next_show_village")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = showDate,
                        onValueChange = { if (it.length <= 16) showDate = it },
                        label = { Text(if (isSi) "දිනය (yyyy-MM-dd) *" else "Date (yyyy-MM-dd) *") },
                        singleLine = true,
                        colors = jahutaTextFieldColors(),
                        modifier = Modifier.weight(1f).testTag("input_next_show_date")
                    )
                    OutlinedButton(
                        onClick = {
                            val cal = Calendar.getInstance()
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    showDate = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        },
                        border = BorderStroke(1.dp, KandyanGold),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = "Pick Date", tint = KandyanGoldBright)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = showTime,
                        onValueChange = { if (it.length <= 40) showTime = it },
                        label = { Text(if (isSi) "වේලාව (Time)" else "Time") },
                        singleLine = true,
                        colors = jahutaTextFieldColors(),
                        modifier = Modifier.weight(1f).testTag("input_next_show_time")
                    )
                    OutlinedButton(
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, hourOfDay, minute ->
                                    val amPm = if (hourOfDay >= 12) "PM" else "AM"
                                    val h12 = when {
                                        hourOfDay == 0 -> 12
                                        hourOfDay > 12 -> hourOfDay - 12
                                        else -> hourOfDay
                                    }
                                    showTime = String.format(Locale.US, "%d:%02d %s", h12, minute, amPm)
                                },
                                20,
                                30,
                                false
                            ).show()
                        },
                        border = BorderStroke(1.dp, KandyanGold),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(Icons.Filled.Schedule, contentDescription = "Pick Time", tint = KandyanGoldBright)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if ((town.trim().isNotEmpty() || village.trim().isNotEmpty()) && showDate.trim().isNotEmpty()) {
                        onSubmit(town.trim(), village.trim(), showDate.trim(), showTime.trim())
                    }
                },
                enabled = (town.trim().isNotEmpty() || village.trim().isNotEmpty()) && showDate.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = KandyanGold, contentColor = ObsidianBlack),
                modifier = Modifier.testTag("save_next_show_button")
            ) {
                Text(if (isSi) "සුරකින්න" else "Save Show")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isSi) "අවලංගු කරන්න" else "Cancel", color = WarmSandInk)
            }
        }
    )
}

@Composable
private fun AddGroupMediaLinkDialog(
    initialCategory: GroupMediaCategory,
    onDismiss: () -> Unit,
    onSubmit: (category: GroupMediaCategory, title: String, mediaUrl: String, chunks: List<String>, mimeType: String?) -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    var category by remember { mutableStateOf(initialCategory) }
    var title by remember { mutableStateOf("") }
    var mediaUrl by remember { mutableStateOf("") }
    var mp3Chunks by remember { mutableStateOf<List<String>>(emptyList()) }
    var mp3MimeType by remember { mutableStateOf<String?>(null) }
    var pickerError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            pickerError = null
            mp3Chunks = emptyList()
            mp3MimeType = null
            val hd = compressPickedImageToHdDataUri(context, uri, maxDimPx = 1280, maxChars = 650_000)
            if (hd != null) {
                mediaUrl = hd
            } else {
                pickerError = if (isSi) "ඡායාරූපය සැකසීමට නොහැකි විය." else "Could not read selected image."
            }
        }
    }

    val mp3Picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            pickerError = null
            prepareOriginalMp3ForUpload(context, uri, isSi)
                .onSuccess { payload ->
                    mp3Chunks = payload.chunks
                    mp3MimeType = payload.mimeType
                    mediaUrl = "mp3://selected"
                }
                .onFailure { e ->
                    pickerError = e.message
                }
        }
    }

    val isPhotoCategory = category == GroupMediaCategory.PHOTOS || category == GroupMediaCategory.POSTERS
    val isMp3Category = category == GroupMediaCategory.MP3_AUDIO || category == GroupMediaCategory.DRAMA_SONGS
    val isValid = title.trim().isNotEmpty() && (mediaUrl.trim().isNotEmpty() || mp3Chunks.isNotEmpty())

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = {
            Text(
                if (isSi) "පෝස්ටර්, MP3 හා සබැඳි එක් කරන්න" else "Add Poster, MP3 Audio or Link",
                color = KandyanGoldBright
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isSi) "කොටස තෝරන්න" else "Select Category",
                    style = MaterialTheme.typography.labelMedium,
                    color = KandyanGold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(GroupMediaCategory.entries) { cat ->
                        CulturalFilterChip(
                            label = cat.label.get(lang),
                            selected = category == cat,
                            onClick = {
                                category = cat
                                pickerError = null
                            },
                            testTag = "add_media_category_${cat.name.lowercase()}"
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 100) title = it },
                    label = { Text(if (isSi) "මාතෘකාව / ගීතයේ හෝ පෝස්ටරයේ නම *" else "Title / Song or Poster Name *") },
                    singleLine = true,
                    colors = jahutaTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_media_title")
                )
                OutlinedTextField(
                    value = when {
                        mp3Chunks.isNotEmpty() -> if (isSi) "[MP3 ගීතය තෝරන ලදී (${mp3Chunks.size} කොටස්)]" else "[MP3 Selected (${mp3Chunks.size} chunks)]"
                        mediaUrl.startsWith("data:image/") -> if (isSi) "[HD පෝස්ටර් / ඡායාරූපය තෝරන ලදී]" else "[HD Image Selected]"
                        else -> mediaUrl
                    },
                    onValueChange = {
                        if (it.length <= 2000) {
                            mediaUrl = it
                            mp3Chunks = emptyList()
                            mp3MimeType = null
                        }
                    },
                    label = {
                        Text(
                            if (isSi) "YouTube / Facebook / MP3 සබැඳිය (Link)" else "YouTube / Facebook / MP3 Link"
                        )
                    },
                    singleLine = true,
                    colors = jahutaTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_media_url")
                )
                if (isPhotoCategory) {
                    OutlinedButton(
                        onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        border = BorderStroke(1.dp, KandyanGold),
                        modifier = Modifier.fillMaxWidth().testTag("pick_group_poster_photo")
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (isSi) "පෝස්ටර් / ඡායාරූප තෝරන්න (JPG/PNG)" else "Pick Show Poster / Photo (JPG/PNG)",
                            color = KandyanGoldBright
                        )
                    }
                }
                if (isMp3Category) {
                    OutlinedButton(
                        onClick = { mp3Picker.launch(arrayOf("audio/mpeg", "audio/mp3", "audio/*")) },
                        border = BorderStroke(1.dp, KandyanGold),
                        modifier = Modifier.fillMaxWidth().testTag("pick_group_mp3_audio")
                    ) {
                        Icon(Icons.Filled.AudioFile, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (isSi) "දුරකථනයෙන් MP3 ගීතයක් තෝරන්න (.mp3)" else "Pick MP3 Song from Device (.mp3)",
                            color = KandyanGoldBright
                        )
                    }
                }
                if (!pickerError.isNullOrBlank()) {
                    Text(
                        text = pickerError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = CeremonialCrimson
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isValid) {
                        onSubmit(category, title.trim(), mediaUrl.trim(), mp3Chunks, mp3MimeType)
                    }
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(containerColor = KandyanGold, contentColor = ObsidianBlack),
                modifier = Modifier.testTag("submit_media_link_button")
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
