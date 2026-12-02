package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalJahutaStrings
import com.example.model.GroupMediaItem
import com.example.model.MediaSourcePlatform
import com.example.model.UiState
import com.example.ui.components.CulturalEmptyState
import com.example.ui.components.CulturalErrorBanner
import com.example.ui.components.CulturalFilterChip
import com.example.ui.components.CulturalMediaImage
import com.example.ui.components.CulturalSearchBar
import com.example.ui.components.InAppMediaViewerDialog
import com.example.ui.components.youtubeThumbnailUrl
import com.example.ui.theme.CeremonialCrimson
import com.example.ui.theme.CeremonialCrimsonContainer
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.KandyanGold
import com.example.ui.theme.KandyanGoldBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.WarmSandInk

private enum class DramaFeedFilter {
    ALL, YOUTUBE, FACEBOOK, TIKTOK, IMAGE, MP3
}

@Composable
fun DramaScreen(
    dramaGroupFeedState: UiState<List<GroupMediaItem>>,
    onPlayGroupMp3: (GroupMediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI
    val strings = LocalJahutaStrings.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(DramaFeedFilter.ALL) }
    var activeViewerItem by remember { mutableStateOf<GroupMediaItem?>(null) }

    val allFeed = (dramaGroupFeedState as? UiState.Success)?.data.orEmpty()
    val filteredFeed = remember(allFeed, searchQuery, selectedFilter) {
        val q = searchQuery.trim()
        allFeed.filter { item ->
            val platform = item.platformEnum()
            val platformOk = when (selectedFilter) {
                DramaFeedFilter.ALL -> true
                DramaFeedFilter.YOUTUBE -> platform == MediaSourcePlatform.YOUTUBE
                DramaFeedFilter.FACEBOOK -> platform == MediaSourcePlatform.FACEBOOK
                DramaFeedFilter.TIKTOK -> platform == MediaSourcePlatform.TIKTOK
                DramaFeedFilter.IMAGE -> platform == MediaSourcePlatform.IMAGE
                DramaFeedFilter.MP3 -> platform == MediaSourcePlatform.MP3
            }
            val queryOk = q.isEmpty() ||
                item.title.contains(q, ignoreCase = true) ||
                item.groupName.contains(q, ignoreCase = true)
            platformOk && queryOk
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CulturalSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = strings.searchDramaHint,
                testTag = "drama_search_input"
            )
        }

        item {
            val filters = listOf(
                DramaFeedFilter.ALL to strings.allCategories,
                DramaFeedFilter.YOUTUBE to "YouTube",
                DramaFeedFilter.FACEBOOK to "Facebook",
                DramaFeedFilter.TIKTOK to "TikTok",
                DramaFeedFilter.IMAGE to (if (isSi) "ඡායාරූප" else "Photos"),
                DramaFeedFilter.MP3 to "MP3"
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters, key = { it.first.name }) { (filter, label) ->
                    CulturalFilterChip(
                        label = label,
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        testTag = "drama_platform_${filter.name.lowercase()}"
                    )
                }
            }
        }

        when (dramaGroupFeedState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = KandyanGold)
                    }
                }
            }
            is UiState.Error -> {
                item { CulturalErrorBanner(message = dramaGroupFeedState.message) }
            }
            is UiState.Success -> {
                if (filteredFeed.isEmpty()) {
                    item {
                        CulturalEmptyState(
                            icon = Icons.Filled.TheaterComedy,
                            title = if (isSi) "නාට්‍ය වීඩියෝ හෝ ඡායාරූප තවම නැත" else "No Drama Previews Yet",
                            subtitle = if (isSi) {
                                "නාට්‍ය කණ්ඩායම් විසින් YouTube, Facebook, TikTok වීඩියෝ, පෝස්ටර් හෝ MP3 එක් කළ පසු මෙහි දිස්වේ."
                            } else {
                                "YouTube, Facebook, TikTok clips, photos, and MP3 tracks uploaded by drama groups appear here."
                            }
                        )
                    }
                } else {
                    items(filteredFeed, key = { "drama_feed_${it.id}" }) { item ->
                        DramaGroupPreviewCard(
                            item = item,
                            onClick = {
                                if (item.platformEnum() == MediaSourcePlatform.MP3) {
                                    onPlayGroupMp3(item)
                                } else {
                                    activeViewerItem = item
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    activeViewerItem?.let { item ->
        InAppMediaViewerDialog(
            title = "${item.title} • ${item.groupName}",
            mediaUrl = item.mediaUrl,
            platform = item.platformEnum(),
            onDismiss = { activeViewerItem = null }
        )
    }
}

@Composable
private fun DramaGroupPreviewCard(
    item: GroupMediaItem,
    onClick: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val platform = item.platformEnum()
    val previewUrl = when (platform) {
        MediaSourcePlatform.IMAGE -> item.mediaUrl
        MediaSourcePlatform.YOUTUBE -> youtubeThumbnailUrl(item.mediaUrl)
        else -> null
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("drama_feed_card_${item.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(182.dp)
            ) {
                if (previewUrl != null) {
                    CulturalMediaImage(
                        imageSource = previewUrl,
                        fallbackRes = R.drawable.img_jahuta_drama_scene,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(CeremonialCrimsonContainer, ObsidianCard)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = KandyanGold,
                                shape = CircleShape,
                                modifier = Modifier.size(54.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = when (platform) {
                                            MediaSourcePlatform.MP3 -> Icons.Filled.MusicNote
                                            MediaSourcePlatform.IMAGE -> Icons.Filled.Photo
                                            else -> Icons.Filled.PlayArrow
                                        },
                                        contentDescription = platform.badgeLabel,
                                        tint = ObsidianBlack,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Text(
                                text = platform.badgeLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = KandyanGoldBright
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianBlack.copy(alpha = 0.08f), ObsidianBlack.copy(alpha = 0.78f))
                            )
                        )
                )
                Surface(
                    color = ObsidianBlack.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, KandyanGold),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = item.groupName.ifBlank { "JAHUTA" },
                        style = MaterialTheme.typography.labelSmall,
                        color = KandyanGoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = CeremonialCrimson,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = platform.badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = KandyanGoldBright,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (previewUrl != null && platform == MediaSourcePlatform.YOUTUBE) {
                    Surface(
                        color = KandyanGold.copy(alpha = 0.92f),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = item.title,
                                tint = ObsidianBlack,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.groupName,
                        style = MaterialTheme.typography.labelMedium,
                        color = KandyanGoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = item.categoryEnum().label.get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmSandInk
                    )
                }
            }
        }
    }
}
