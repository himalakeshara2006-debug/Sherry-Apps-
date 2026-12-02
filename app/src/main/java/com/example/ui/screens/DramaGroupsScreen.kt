package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.localization.LocalJahutaStrings
import com.example.model.CloudDramaGroup
import com.example.model.EntityReview
import com.example.model.GroupArtistCategory
import com.example.model.GroupArtistMember
import com.example.model.GroupMediaCategory
import com.example.model.GroupMediaItem
import com.example.model.UiState
import com.example.ui.components.CulturalEmptyState
import com.example.ui.components.CulturalFilterChip
import com.example.ui.components.CulturalMediaImage
import com.example.ui.components.CulturalSearchBar
import com.example.ui.components.JahutaSectionHeader
import com.example.ui.components.RatingSummaryPill
import com.example.ui.components.cinematicClickable
import com.example.ui.components.dialPhoneNumber
import com.example.ui.theme.CeremonialCrimson
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.KandyanGold
import com.example.ui.theme.KandyanGoldBright
import com.example.ui.theme.KandyanGoldSubtle
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.WarmSandInk

private enum class GroupDirectoryFilter {
    ALL, MY_GROUPS
}

@Composable
fun DramaGroupsScreen(
    currentUserId: String,
    defaultDirectorName: String,
    cloudGroupsState: UiState<List<CloudDramaGroup>>,
    selectedArtistsState: UiState<List<GroupArtistMember>>,
    selectedMediaState: UiState<List<GroupMediaItem>>,
    selectedGroupReviewsState: UiState<List<EntityReview>>,
    followedGroupIds: Set<String>,
    onSelectCloudGroup: (String?) -> Unit,
    onToggleFollowGroup: (String) -> Unit,
    onMessageDirector: (CloudDramaGroup) -> Unit = {},
    onSaveCloudGroup: (
        existingGroupId: String?,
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
        facebookLink: String?,
        onSaved: (String) -> Unit
    ) -> Unit,
    onDeleteCloudGroup: (groupId: String, onDeleted: () -> Unit) -> Unit,
    onAddGroupArtist: (groupId: String, name: String, roleCategory: GroupArtistCategory, roleTitle: String, photoUrl: String?) -> Unit,
    onDeleteGroupArtist: (groupId: String, artistId: String) -> Unit,
    onAddGroupMedia: (groupId: String, groupName: String, category: GroupMediaCategory, title: String, mediaUrl: String, chunks: List<String>, mimeType: String?) -> Unit,
    onPlayMp3Media: (GroupMediaItem) -> Unit,
    onUpdateNextShow: (groupId: String, town: String, village: String, showDate: String, showTime: String) -> Unit,
    onDeleteGroupMedia: (groupId: String, mediaId: String) -> Unit,
    onSubmitGroupReview: (groupId: String, rating: Int, comment: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val strings = LocalJahutaStrings.current
    val isSi = lang == AppLanguage.SI

    var searchQuery by remember { mutableStateOf("") }
    var directoryFilter by remember { mutableStateOf(GroupDirectoryFilter.ALL) }
    var activeCloudGroupId by remember { mutableStateOf<String?>(null) }
    var showCreateEditSheet by remember { mutableStateOf(false) }
    var editingCloudGroup by remember { mutableStateOf<CloudDramaGroup?>(null) }

    val cloudGroups = (cloudGroupsState as? UiState.Success)?.data.orEmpty()
    val activeCloudGroup = remember(cloudGroups, activeCloudGroupId) {
        activeCloudGroupId?.let { id -> cloudGroups.firstOrNull { it.id == id } }
    }

    val filteredCloudGroups = remember(cloudGroups, searchQuery, directoryFilter, currentUserId) {
        val q = searchQuery.trim()
        cloudGroups.filter { group ->
            val ownerMatch = directoryFilter == GroupDirectoryFilter.ALL || group.ownerId == currentUserId
            val queryMatch = q.isEmpty() ||
                group.groupName.contains(q, ignoreCase = true) ||
                group.province.contains(q, ignoreCase = true) ||
                group.directorName.contains(q, ignoreCase = true)
            ownerMatch && queryMatch
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Create / Register Drama Group Page CTA
        item {
            CreateDramaGroupCtaCard(
                isSi = isSi,
                onCreateClick = {
                    editingCloudGroup = null
                    showCreateEditSheet = true
                }
            )
        }

        // 2. Search Bar
        item {
            CulturalSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = strings.searchGroupsHint,
                testTag = "groups_search_input"
            )
        }

        // 3. Filter Chips (All vs My Drama Groups)
        item {
            val myCount = cloudGroups.count { it.ownerId == currentUserId }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    CulturalFilterChip(
                        label = if (isSi) "සියලු කණ්ඩායම්" else "All Drama Groups",
                        selected = directoryFilter == GroupDirectoryFilter.ALL,
                        onClick = { directoryFilter = GroupDirectoryFilter.ALL },
                        testTag = "filter_all_groups"
                    )
                }
                item {
                    CulturalFilterChip(
                        label = if (isSi) "මගේ කණ්ඩායම් ($myCount)" else "My Groups ($myCount)",
                        selected = directoryFilter == GroupDirectoryFilter.MY_GROUPS,
                        onClick = { directoryFilter = GroupDirectoryFilter.MY_GROUPS },
                        testTag = "filter_my_groups"
                    )
                }
            }
        }

        if (cloudGroupsState is UiState.Loading) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = KandyanGold, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (isSi) "නාට්‍ය කණ්ඩායම් පූරණය වෙමින්..." else "Syncing registered drama groups...",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSandInk
                    )
                }
            }
        }

        // 4. Registered Live Cloud Drama Groups
        if (filteredCloudGroups.isNotEmpty()) {
            item {
                JahutaSectionHeader(
                    title = if (isSi) "ලියාපදිංචි නාට්‍ය කණ්ඩායම්" else "Registered Troupe Pages"
                )
            }
            items(filteredCloudGroups, key = { "cloud_${it.id}" }) { group ->
                val isFollowing = group.id in followedGroupIds
                CloudDramaGroupCard(
                    group = group,
                    isOwner = group.ownerId == currentUserId,
                    isFollowing = isFollowing,
                    onClick = {
                        activeCloudGroupId = group.id
                        onSelectCloudGroup(group.id)
                    },
                    onToggleFollow = { onToggleFollowGroup(group.id) }
                )
            }
        }

        // 5. Empty State
        if (filteredCloudGroups.isEmpty() && cloudGroupsState !is UiState.Loading) {
            item {
                CulturalEmptyState(
                    icon = Icons.Filled.Groups,
                    title = if (directoryFilter == GroupDirectoryFilter.MY_GROUPS) {
                        if (isSi) "ඔබ තවම කණ්ඩායමක් සාදා නැත" else "No Drama Group Page Yet"
                    } else {
                        if (isSi) "ලියාපදිංචි නාට්‍ය කණ්ඩායම් තවම නැත" else "No Drama Groups Listed Yet"
                    },
                    subtitle = if (directoryFilter == GroupDirectoryFilter.MY_GROUPS) {
                        if (isSi) "ඉහත 'කණ්ඩායම් පිටුව සාදන්න' බොත්තම ඔබා ඔබේ නාට්‍ය කණ්ඩායම එක් කරන්න." else "Tap 'Create Your Drama Group Page' above to publish your troupe."
                    } else {
                        if (isSi) "ඔබේ නාට්‍ය කණ්ඩායම් පිටුව සෑදීමට ඉහත බොත්තම ඔබන්න." else "Tap the button above to create the first drama group page."
                    }
                )
            }
        }
    }

    activeCloudGroup?.let { group ->
        CloudDramaGroupDetailSheet(
            group = group,
            currentUserId = currentUserId,
            isOwner = group.ownerId == currentUserId,
            isFollowing = group.id in followedGroupIds,
            artistsState = selectedArtistsState,
            mediaState = selectedMediaState,
            reviewsState = selectedGroupReviewsState,
            onToggleFollow = { onToggleFollowGroup(group.id) },
            onEditGroup = {
                editingCloudGroup = group
                showCreateEditSheet = true
            },
            onDeleteGroup = {
                onDeleteCloudGroup(group.id) {
                    activeCloudGroupId = null
                    onSelectCloudGroup(null)
                }
            },
            onAddArtist = { name, roleCat, roleTitle, photo ->
                onAddGroupArtist(group.id, name, roleCat, roleTitle, photo)
            },
            onDeleteArtist = { artistId ->
                onDeleteGroupArtist(group.id, artistId)
            },
            onAddMediaLink = { category, title, url, chunks, mimeType ->
                onAddGroupMedia(group.id, group.groupName, category, title, url, chunks, mimeType)
            },
            onPlayMp3Media = onPlayMp3Media,
            onUpdateNextShow = { town, village, showDate, showTime ->
                onUpdateNextShow(group.id, town, village, showDate, showTime)
            },
            onDeleteMediaLink = { mediaId ->
                onDeleteGroupMedia(group.id, mediaId)
            },
            onSubmitReview = { rating, comment ->
                onSubmitGroupReview(group.id, rating, comment)
            },
            onMessageDirector = { onMessageDirector(group) },
            onDismiss = {
                activeCloudGroupId = null
                onSelectCloudGroup(null)
            }
        )
    }

    if (showCreateEditSheet) {
        CreateEditDramaGroupSheet(
            existingGroup = editingCloudGroup,
            defaultDirectorName = defaultDirectorName,
            onDismiss = {
                showCreateEditSheet = false
                editingCloudGroup = null
            },
            onSave = { groupName, province, bannerPhoto, description, artistCount, directorName, directorPhone, directorPhoto, bookingContactName, bookingContactPhone, pastPerformances, upcomingLocations, whatsappLink, youtubeLink, tiktokLink, facebookLink ->
                onSaveCloudGroup(
                    editingCloudGroup?.id,
                    groupName,
                    province,
                    bannerPhoto,
                    description,
                    artistCount,
                    directorName,
                    directorPhone,
                    directorPhoto,
                    bookingContactName,
                    bookingContactPhone,
                    pastPerformances,
                    upcomingLocations,
                    whatsappLink,
                    youtubeLink,
                    tiktokLink,
                    facebookLink
                ) { savedId ->
                    showCreateEditSheet = false
                    editingCloudGroup = null
                    activeCloudGroupId = savedId
                    onSelectCloudGroup(savedId)
                }
            }
        )
    }
}

@Composable
private fun CreateDramaGroupCtaCard(
    isSi: Boolean,
    onCreateClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.2.dp, KandyanGold),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            CeremonialCrimson.copy(alpha = 0.25f),
                            KandyanGoldSubtle.copy(alpha = 0.35f)
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = KandyanGoldSubtle,
                    border = BorderStroke(1.dp, KandyanGoldBright),
                    shape = CircleShape,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Groups, contentDescription = null, tint = KandyanGoldBright)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isSi) "ඔබේ නාට්‍ය කණ්ඩායම JAHUTA හි පළ කරන්න" else "Publish Your Drama Group on JAHUTA",
                        style = MaterialTheme.typography.titleSmall,
                        color = KandyanGoldBright
                    )
                    Text(
                        text = if (isSi) {
                            "අධ්‍යක්ෂක තොරතුරු, ශිල්පීන්ගේ ඡායාරූප, දින වෙන්කිරීම් හා YouTube/FB වීඩියෝ සබැඳි එක් කරන්න."
                        } else {
                            "Add director direct call, troupe artists, booking numbers, show dates & media links."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryInk
                    )
                }
            }
            Button(
                onClick = onCreateClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = KandyanGold,
                    contentColor = ObsidianBlack
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("create_drama_group_cta")
            ) {
                Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isSi) "ඔබේ නාට්‍ය කණ්ඩායම් පිටුව සාදන්න" else "Create Your Drama Group Page",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun CloudDramaGroupCard(
    group: CloudDramaGroup,
    isOwner: Boolean,
    isFollowing: Boolean,
    onClick: () -> Unit,
    onToggleFollow: () -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.8f)),
        modifier = Modifier
            .fillMaxWidth()
            .cinematicClickable(onClick = onClick)
            .testTag("cloud_group_card_${group.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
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
                                listOf(ObsidianBlack.copy(alpha = 0.08f), ObsidianBlack.copy(alpha = 0.82f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = if (isOwner) KandyanGold else CeremonialCrimson,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isOwner) {
                                if (isSi) "මගේ කණ්ඩායම" else "My Troupe"
                            } else {
                                if (isSi) "සජීවී පිටුව" else "Live Troupe"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOwner) ObsidianBlack else KandyanGoldBright,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        color = ObsidianBlack.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, HairlineGold),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isSi) "ශිල්පීන් ${group.artistCount}" else "${group.artistCount} Artists",
                            style = MaterialTheme.typography.labelSmall,
                            color = KandyanGoldBright,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = group.groupName,
                            style = MaterialTheme.typography.titleMedium,
                            color = KandyanGoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        RatingSummaryPill(
                            average = group.ratingAverage,
                            count = group.ratingCount.toInt(),
                            compact = true
                        )
                        Text(
                            text = group.province,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandInk
                        )
                        if (group.hasNextShow()) {
                            Surface(
                                color = CeremonialCrimson.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (isSi) {
                                        "ඊළඟ: ${group.nextShowDate} • ${group.nextShowTown.ifBlank { group.nextShowVillage }}"
                                    } else {
                                        "Next: ${group.nextShowDate} • ${group.nextShowTown.ifBlank { group.nextShowVillage }}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KandyanGoldBright,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    FollowButton(
                        isFollowing = isFollowing,
                        onClick = onToggleFollow,
                        testTag = "follow_cloud_group_${group.id}"
                    )
                }

                // Highlighted Gold Director Snippet
                Surface(
                    color = KandyanGoldSubtle.copy(alpha = 0.38f),
                    border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CulturalMediaImage(
                            imageSource = group.directorPhoto,
                            fallbackRes = R.drawable.img_jahuta_drama_scene,
                            contentDescription = group.directorName,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(13.dp))
                                Text(
                                    text = if (isSi) "අධ්‍යක්ෂක" else "Director",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KandyanGold
                                )
                            }
                            Text(
                                text = group.directorName,
                                style = MaterialTheme.typography.labelLarge,
                                color = IvoryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (group.directorPhone.isNotBlank()) {
                            IconButton(
                                onClick = { dialPhoneNumber(context, group.directorPhone) },
                                modifier = Modifier.testTag("card_dial_director_${group.id}")
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = "Call Director", tint = KandyanGoldBright)
                            }
                        }
                    }
                }

                if (group.description.isNotBlank()) {
                    Text(
                        text = group.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}


