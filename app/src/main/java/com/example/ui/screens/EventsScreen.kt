package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalJahutaStrings
import com.example.model.CloudDramaGroup
import com.example.model.UiState
import com.example.ui.components.CulturalEmptyState
import com.example.ui.components.CulturalErrorBanner
import com.example.ui.components.CulturalMediaImage
import com.example.ui.components.CulturalSearchBar
import com.example.ui.components.dialPhoneNumber
import com.example.ui.theme.CeremonialCrimson
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.KandyanGold
import com.example.ui.theme.KandyanGoldBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.WarmSandInk

@Composable
fun EventsScreen(
    currentUserId: String,
    cloudDramaGroupsState: UiState<List<CloudDramaGroup>>,
    followedGroupIds: Set<String>,
    onToggleFollowGroup: (String) -> Unit,
    onMessageGroup: (CloudDramaGroup) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI
    val strings = LocalJahutaStrings.current
    var searchQuery by remember { mutableStateOf("") }

    val allGroups = (cloudDramaGroupsState as? UiState.Success)?.data.orEmpty()
    val upcomingShowGroups = remember(allGroups, searchQuery) {
        val q = searchQuery.trim()
        allGroups
            .filter { it.hasNextShow() }
            .filter { group ->
                q.isEmpty() ||
                    group.groupName.contains(q, ignoreCase = true) ||
                    group.province.contains(q, ignoreCase = true) ||
                    group.nextShowTown.contains(q, ignoreCase = true) ||
                    group.nextShowVillage.contains(q, ignoreCase = true) ||
                    group.nextShowDate.contains(q, ignoreCase = true)
            }
            .sortedBy { it.nextShowDate }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            CulturalSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = strings.searchEventsHint,
                testTag = "events_search_input"
            )
        }

        when (cloudDramaGroupsState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = KandyanGold)
                    }
                }
            }
            is UiState.Error -> {
                item { CulturalErrorBanner(message = cloudDramaGroupsState.message) }
            }
            is UiState.Success -> {
                if (upcomingShowGroups.isEmpty()) {
                    item {
                        CulturalEmptyState(
                            icon = Icons.Filled.Event,
                            title = if (isSi) "ඉදිරි සංදර්ශන තවම එක් කර නැත" else "No Upcoming Shows Announced Yet",
                            subtitle = if (isSi) {
                                "නාට්‍ය කණ්ඩායම් විසින් ඔවුන්ගේ 'ඊළඟ සංදර්ශනය' නගරය, ගම සහ දිනය ඇතුළත් කළ පසු මෙහි දිස්වේ."
                            } else {
                                "Drama groups' announced 'Next Show' dates, towns, and villages will appear here automatically."
                            }
                        )
                    }
                } else {
                    items(upcomingShowGroups, key = { "next_show_${it.id}" }) { group ->
                        NextShowPosterCard(
                            group = group,
                            isOwnGroup = group.ownerId == currentUserId,
                            isFollowing = group.id in followedGroupIds,
                            isSi = isSi,
                            onToggleFollow = { onToggleFollowGroup(group.id) },
                            onMessageClick = { onMessageGroup(group) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NextShowPosterCard(
    group: CloudDramaGroup,
    isOwnGroup: Boolean,
    isFollowing: Boolean,
    isSi: Boolean,
    onToggleFollow: () -> Unit,
    onMessageClick: () -> Unit
) {
    val context = LocalContext.current
    val contactPhone = group.bookingContactPhone.ifBlank { group.directorPhone }
    val locationText = listOf(group.nextShowTown, group.nextShowVillage, group.province)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .joinToString(" • ")

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.8f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("event_group_card_${group.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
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
                                listOf(ObsidianBlack.copy(alpha = 0.12f), ObsidianBlack.copy(alpha = 0.9f))
                            )
                        )
                )
                Surface(
                    color = CeremonialCrimson,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = if (isSi) "ඊළඟ සංදර්ශනය • ${group.nextShowDate}" else "Next Show • ${group.nextShowDate}",
                        style = MaterialTheme.typography.labelMedium,
                        color = KandyanGoldBright,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = group.province,
                        style = MaterialTheme.typography.labelMedium,
                        color = KandyanGold
                    )
                    Text(
                        text = group.groupName,
                        style = MaterialTheme.typography.titleLarge,
                        color = IvoryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = ObsidianElevated,
                    border = BorderStroke(1.dp, HairlineGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Schedule, contentDescription = null, tint = KandyanGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${group.nextShowDate}  ${group.nextShowTime.ifBlank { if (isSi) "රාත්‍රී" else "Night Show" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryInk
                            )
                        }
                        if (locationText.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = KandyanGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(locationText, style = MaterialTheme.typography.bodySmall, color = IvoryInk)
                            }
                        }
                        if (contactPhone.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Call, contentDescription = null, tint = KandyanGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${group.directorName} • $contactPhone",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmSandInk
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FollowButton(
                        isFollowing = isFollowing,
                        onClick = onToggleFollow,
                        testTag = "event_follow_${group.id}",
                        modifier = Modifier.weight(1f).height(48.dp)
                    )
                    if (contactPhone.isNotBlank()) {
                        OutlinedButton(
                            onClick = { dialPhoneNumber(context, contactPhone) },
                            border = BorderStroke(1.dp, KandyanGold),
                            modifier = Modifier.height(48.dp).testTag("event_dial_${group.id}")
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = "Call", tint = KandyanGoldBright, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isSi) "අමතන්න" else "Call", color = KandyanGoldBright)
                        }
                    }
                    if (!isOwnGroup && group.ownerId.isNotBlank()) {
                        Button(
                            onClick = onMessageClick,
                            colors = ButtonDefaults.buttonColors(containerColor = KandyanGold, contentColor = ObsidianBlack),
                            modifier = Modifier.height(48.dp).testTag("event_message_${group.id}")
                        ) {
                            Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isSi) "මැසෙජ්" else "Chat")
                        }
                    }
                }
            }
        }
    }
}
