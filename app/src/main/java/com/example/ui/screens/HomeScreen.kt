package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.Woman
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.BilingualText
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalJahutaStrings
import com.example.model.CloudArtistProfile
import com.example.model.CloudDramaGroup
import com.example.model.CloudSoundProvider
import com.example.model.GroupMediaItem
import com.example.model.MediaSourcePlatform
import com.example.model.ShowcaseMediaComment
import com.example.model.ShowcaseMediaItem
import com.example.model.UiState
import com.example.notifications.ShowNotificationHelper
import com.example.ui.components.CulturalMediaImage
import com.example.ui.components.InAppMediaViewerDialog
import com.example.ui.components.JahutaSectionHeader
import com.example.ui.components.KandyanFiligreeDivider
import com.example.ui.components.MediaShowcaseSection
import com.example.ui.components.RatingSummaryPill
import com.example.ui.components.cinematicClickable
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
import com.example.ui.theme.WarmSandInk
import kotlinx.coroutines.delay
import java.io.File

private enum class HeroShowcaseTarget {
    GROUPS, ARTISTS, MUSIC, DRAMA, EVENTS, SOUND
}

private data class HeroShowcaseItem(
    val number: Int,
    val label: BilingualText,
    val icon: ImageVector,
    val target: HeroShowcaseTarget
)

private val HeroShowcaseItems = listOf(
    HeroShowcaseItem(1, BilingualText("Drama Groups", "නාට්‍ය කණ්ඩායම්"), Icons.Filled.Groups, HeroShowcaseTarget.GROUPS),
    HeroShowcaseItem(2, BilingualText("Drama Directors", "නාට්‍ය අධ්‍යක්ෂකවරුන්"), Icons.Filled.TheaterComedy, HeroShowcaseTarget.ARTISTS),
    HeroShowcaseItem(3, BilingualText("Drama Songs", "නාට්‍ය ගීත"), Icons.Filled.MusicNote, HeroShowcaseTarget.MUSIC),
    HeroShowcaseItem(4, BilingualText("Amateur Music Troupes", "ආධුනික ගීත සංගීත කණ්ඩායම්"), Icons.Filled.LibraryMusic, HeroShowcaseTarget.MUSIC),
    HeroShowcaseItem(5, BilingualText("Artists", "කලා ශිල්පීන්"), Icons.Filled.Person, HeroShowcaseTarget.ARTISTS),
    HeroShowcaseItem(6, BilingualText("Watch Drama Shows", "නාට්‍ය සංදර්ශන නැරඹීම"), Icons.Filled.Movie, HeroShowcaseTarget.DRAMA),
    HeroShowcaseItem(7, BilingualText("Date Bookings", "දින වෙන් කරවා ගැනීම්"), Icons.Filled.CalendarMonth, HeroShowcaseTarget.EVENTS),
    HeroShowcaseItem(8, BilingualText("Contact Artists", "කලාකරුවන් සම්බන්ධ කර ගැනීම"), Icons.Filled.Call, HeroShowcaseTarget.ARTISTS),
    HeroShowcaseItem(9, BilingualText("Troupe Booking Rates", "කණ්ඩායම් වල අය කිරීම්"), Icons.Filled.Payments, HeroShowcaseTarget.GROUPS),
    HeroShowcaseItem(10, BilingualText("Dialogue Artists", "දෙබස් ශිල්පීන්"), Icons.Filled.RecordVoiceOver, HeroShowcaseTarget.ARTISTS),
    HeroShowcaseItem(11, BilingualText("Karanam Artists", "කරණම් ශිල්පීන්"), Icons.Filled.DirectionsRun, HeroShowcaseTarget.ARTISTS),
    HeroShowcaseItem(12, BilingualText("Female Artists", "කලා ශිල්පිනියන්"), Icons.Filled.Woman, HeroShowcaseTarget.ARTISTS),
    HeroShowcaseItem(13, BilingualText("Sound Services", "සවුන්ඩ් ආයතන"), Icons.Filled.GraphicEq, HeroShowcaseTarget.SOUND)
)

@Composable
fun HomeScreen(
    currentUserId: String,
    cloudDramaGroups: List<CloudDramaGroup> = emptyList(),
    cloudArtists: List<CloudArtistProfile> = emptyList(),
    followedGroupIds: Set<String> = emptySet(),
    dramaGroupFeed: List<GroupMediaItem> = emptyList(),
    soundProviders: List<CloudSoundProvider> = emptyList(),
    showcaseMediaState: UiState<List<ShowcaseMediaItem>> = UiState.Success(emptyList()),
    showcaseCommentsState: UiState<List<ShowcaseMediaComment>> = UiState.Success(emptyList()),
    selectedMediaIdForComments: String? = null,
    onToggleShowcaseLike: (String) -> Unit = {},
    onOpenShowcaseComments: (String) -> Unit = {},
    onCloseShowcaseComments: () -> Unit = {},
    onSubmitShowcaseComment: (mediaId: String, text: String) -> Unit = { _, _ -> },
    onNavigateMusic: () -> Unit,
    onNavigateDrama: () -> Unit,
    onNavigateEvents: () -> Unit,
    onNavigateArtists: () -> Unit,
    onNavigateGroups: () -> Unit,
    onNavigateSoundProviders: () -> Unit,
    onNavigateCommunity: () -> Unit,
    onNavigateChat: () -> Unit,
    onPlayGroupMp3: (GroupMediaItem) -> Unit,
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
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI
    val strings = LocalJahutaStrings.current
    var activeFeedViewerItem by remember { mutableStateOf<GroupMediaItem?>(null) }

    val todayIso = remember { ShowNotificationHelper.todayIsoDate() }
    val todayFollowedShows = remember(cloudDramaGroups, followedGroupIds, todayIso) {
        cloudDramaGroups.filter { it.id in followedGroupIds && it.nextShowDate.trim() == todayIso && it.hasNextShow() }
    }
    val upcomingShows = remember(cloudDramaGroups) {
        cloudDramaGroups
            .filter { it.hasNextShow() }
            .sortedBy { it.nextShowDate }
            .take(3)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        if (todayFollowedShows.isNotEmpty()) {
            item {
                TodayFollowedShowsAlertBanner(
                    shows = todayFollowedShows,
                    isSi = isSi,
                    onClick = onNavigateGroups
                )
            }
        }

        // 1. Welcome Hero Banner with Animated 13-Feature Cultural Showcase
        item {
            var activeShowcaseIdx by remember { mutableIntStateOf(0) }
            val stripState = rememberLazyListState()

            LaunchedEffect(Unit) {
                while (true) {
                    delay(2600L)
                    activeShowcaseIdx = (activeShowcaseIdx + 1) % HeroShowcaseItems.size
                }
            }

            LaunchedEffect(activeShowcaseIdx) {
                if (!stripState.isScrollInProgress) {
                    stripState.animateScrollToItem(activeShowcaseIdx)
                }
            }

            fun openTarget(target: HeroShowcaseTarget) {
                when (target) {
                    HeroShowcaseTarget.GROUPS -> onNavigateGroups()
                    HeroShowcaseTarget.ARTISTS -> onNavigateArtists()
                    HeroShowcaseTarget.MUSIC -> onNavigateMusic()
                    HeroShowcaseTarget.DRAMA -> onNavigateDrama()
                    HeroShowcaseTarget.EVENTS -> onNavigateEvents()
                    HeroShowcaseTarget.SOUND -> onNavigateSoundProviders()
                }
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 276.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_jahuta_stage_hero),
                        contentDescription = strings.welcomeHeroTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ObsidianBlack.copy(alpha = 0.28f),
                                        ObsidianBlack.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = CeremonialCrimson,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = strings.welcomeToJahuta,
                                style = MaterialTheme.typography.labelMedium,
                                color = KandyanGoldBright,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = strings.welcomeHeroTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = IvoryInk
                        )
                        Text(
                            text = strings.welcomeHeroSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandInk,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(Modifier.height(2.dp))

                        val currentItem = HeroShowcaseItems[activeShowcaseIdx]
                        Surface(
                            color = ObsidianBlack.copy(alpha = 0.84f),
                            border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.85f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .cinematicClickable { openTarget(currentItem.target) }
                                .testTag("hero_animated_spotlight")
                        ) {
                            AnimatedContent(
                                targetState = currentItem,
                                transitionSpec = {
                                    (slideInVertically(animationSpec = tween(420)) { it / 2 } + fadeIn(tween(420)))
                                        .togetherWith(slideOutVertically(animationSpec = tween(320)) { -it / 2 } + fadeOut(tween(320)))
                                },
                                label = "hero_showcase_ticker"
                            ) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        color = CeremonialCrimson,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = item.number.toString().padStart(2, '0'),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = KandyanGoldBright,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label.get(lang),
                                        tint = KandyanGoldBright,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = item.label.get(lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = IvoryInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = KandyanGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        LazyRow(
                            state = stripState,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            itemsIndexed(HeroShowcaseItems, key = { _, item -> item.number }) { idx, item ->
                                val isActive = idx == activeShowcaseIdx
                                val chipBg by animateColorAsState(
                                    targetValue = if (isActive) KandyanGoldSubtle else ObsidianCard.copy(alpha = 0.88f),
                                    animationSpec = tween(350),
                                    label = "chip_bg"
                                )
                                val chipBorder by animateColorAsState(
                                    targetValue = if (isActive) KandyanGoldBright else HairlineGold,
                                    animationSpec = tween(350),
                                    label = "chip_border"
                                )
                                Surface(
                                    color = chipBg,
                                    border = BorderStroke(1.dp, chipBorder),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .cinematicClickable {
                                            activeShowcaseIdx = idx
                                            openTarget(item.target)
                                        }
                                        .testTag("hero_showcase_item_${item.number}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = null,
                                            tint = if (isActive) KandyanGoldBright else KandyanGold,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "${item.number}. ${item.label.get(lang)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isActive) KandyanGoldBright else IvoryInk,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Quick-Access Cultural Directory Hub (Artists, Drama Groups, Sound Services, Community)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                JahutaSectionHeader(title = strings.exploreHubTitle)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HubShortcutCard(
                        icon = Icons.Filled.PersonSearch,
                        label = strings.navArtists,
                        countLabel = "${cloudArtists.size}",
                        onClick = onNavigateArtists,
                        testTag = "hub_artists_card",
                        modifier = Modifier.weight(1f)
                    )
                    HubShortcutCard(
                        icon = Icons.Filled.Groups,
                        label = strings.navDramaGroups,
                        countLabel = "${cloudDramaGroups.size}",
                        onClick = onNavigateGroups,
                        testTag = "hub_groups_card",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HubShortcutCard(
                        icon = Icons.Filled.GraphicEq,
                        label = if (isSi) "සවුන්ඩ් ආයතන" else "Sound Services",
                        countLabel = "${soundProviders.size}",
                        onClick = onNavigateSoundProviders,
                        testTag = "hub_sound_card",
                        modifier = Modifier.weight(1f)
                    )
                    HubShortcutCard(
                        icon = Icons.Filled.Forum,
                        label = strings.navCommunity,
                        countLabel = "Live",
                        onClick = onNavigateCommunity,
                        testTag = "hub_community_card",
                        modifier = Modifier.weight(1f)
                    )
                }
                HubShortcutCard(
                    icon = Icons.Filled.Chat,
                    label = if (isSi) "කලාශිල්පීන් අතර මැසෙජ් (Online Chat)" else "Artists Online Messages",
                    countLabel = if (isSi) "සෘජු පණිවිඩ" else "Direct Chat",
                    onClick = onNavigateChat,
                    testTag = "hub_chat_card",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 2B. Drama Group Posters, YouTube, Facebook, TikTok & MP3 Songs Feed
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                JahutaSectionHeader(
                    title = if (isSi) "කලාසංගම් පෝස්ටර්, ගීත (MP3) සහ වීඩියෝ" else "Troupe Posters, MP3 Songs & Previews",
                    actionLabel = strings.viewAll,
                    onActionClick = onNavigateDrama
                )
                if (dramaGroupFeed.isEmpty()) {
                    HomeEmptySectionCta(
                        icon = Icons.Filled.Movie,
                        title = if (isSi) "නාට්‍ය කණ්ඩායම් වීඩියෝ සහ පෝස්ටර් මෙහි දිස්වේ" else "Troupe Videos & Posters Appear Here",
                        subtitle = if (isSi) "නාට්‍ය කණ්ඩායම් YouTube, FB, TikTok, ඡායාරූප හෝ MP3 එක් කළ පසු මෙහි බලන්න." else "YouTube, Facebook, TikTok clips, posters & MP3s shared by drama groups show up here.",
                        onClick = onNavigateDrama,
                        testTag = "home_empty_drama_feed_cta"
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(dramaGroupFeed, key = { "group_feed_${it.id}" }) { feedItem ->
                            HomeDramaGroupMediaFeedCard(
                                item = feedItem,
                                onClick = {
                                    if (feedItem.platformEnum() == MediaSourcePlatform.MP3) {
                                        onPlayGroupMp3(feedItem)
                                    } else {
                                        activeFeedViewerItem = feedItem
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // 2C. Sound Services ("සවුන්ඩ් ආයතන") Directory Showcase
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                JahutaSectionHeader(
                    title = if (isSi) "සවුන්ඩ් ආයතන" else "Sound Services",
                    actionLabel = strings.viewAll,
                    onActionClick = onNavigateSoundProviders
                )
                if (soundProviders.isEmpty()) {
                    Surface(
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.75f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .cinematicClickable(onClick = onNavigateSoundProviders)
                            .testTag("home_empty_sound_cta")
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
                                    Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = KandyanGoldBright)
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (isSi) "ඔබේ සවුන්ඩ් ආයතනය එක් කරන්න" else "List Your Stage Sound Service",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = KandyanGoldBright
                                )
                                Text(
                                    text = if (isSi) "උපාංග, දිනක අය කිරීම්, ට්‍රාන්ස්පෝට් ගාස්තු සහ දුරකථන අංක පළ කරන්න." else "Add sound gear, photos, daily rates & transport fees.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmSandInk
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = KandyanGoldBright)
                        }
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(soundProviders, key = { "home_sound_${it.id}" }) { provider ->
                            HomeSoundProviderCard(
                                provider = provider,
                                isSi = isSi,
                                onClick = onNavigateSoundProviders
                            )
                        }
                    }
                }
            }
        }

        item { KandyanFiligreeDivider() }

        // 4. Drama Groups (Live)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                JahutaSectionHeader(
                    title = strings.popularDramaGroups,
                    actionLabel = strings.viewAll,
                    onActionClick = onNavigateGroups
                )
                if (cloudDramaGroups.isEmpty()) {
                    HomeEmptySectionCta(
                        icon = Icons.Filled.Groups,
                        title = if (isSi) "ඔබේ නාට්‍ය කණ්ඩායම එක් කරන්න" else "Publish Your Drama Group",
                        subtitle = if (isSi) "කණ්ඩායම් විස්තර, අධ්‍යක්ෂක දුරකථන අංක හා ශිල්පීන් පළ කරන්න." else "Create a live page for your drama troupe, artists & schedule.",
                        onClick = onNavigateGroups,
                        testTag = "home_empty_groups_cta"
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(cloudDramaGroups, key = { "cloud_${it.id}" }) { group ->
                            HomeCloudGroupCard(group = group, onClick = onNavigateGroups)
                        }
                    }
                }
            }
        }

        // 5. Upcoming Shows (from Drama Groups' Next Show schedules)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                JahutaSectionHeader(
                    title = strings.upcomingEvents,
                    actionLabel = strings.viewAll,
                    onActionClick = onNavigateEvents
                )
                if (upcomingShows.isEmpty()) {
                    HomeEmptySectionCta(
                        icon = Icons.Filled.Event,
                        title = if (isSi) "ඉදිරි සංදර්ශන තවම එක් කර නැත" else "No Upcoming Shows Yet",
                        subtitle = if (isSi) "නාට්‍ය කණ්ඩායම් වල 'ඊළඟ සංදර්ශනය' දිනය හා නගරය මෙහි පෙන්වයි." else "Upcoming 'Next Show' schedules announced by drama groups appear here.",
                        onClick = onNavigateEvents,
                        testTag = "home_empty_events_cta"
                    )
                } else {
                    upcomingShows.forEach { group ->
                        HomeNextShowRowCard(
                            group = group,
                            isSi = isSi,
                            onClick = onNavigateEvents
                        )
                    }
                }
            }
        }

        // 6. Registered Artists (Live)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                JahutaSectionHeader(
                    title = strings.featuredArtists,
                    actionLabel = strings.viewAll,
                    onActionClick = onNavigateArtists
                )
                if (cloudArtists.isEmpty()) {
                    HomeEmptySectionCta(
                        icon = Icons.Filled.PersonSearch,
                        title = if (isSi) "කලා ශිල්පී පිටුවක් සාදන්න" else "Create Your Artist Profile",
                        subtitle = if (isSi) "දෙබස් ශිල්පීන්, ගායකයින්, කරණම් හා කලා ශිල්පිනියන් ලෙස එක්වන්න." else "Register as a performer, dialogue artist, singer or musician.",
                        onClick = onNavigateArtists,
                        testTag = "home_empty_artists_cta"
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(cloudArtists, key = { "cloud_home_artist_${it.id}" }) { artist ->
                            HomeCloudArtistAvatarCard(artist = artist, onClick = onNavigateArtists)
                        }
                    }
                }
            }
        }

        item { KandyanFiligreeDivider() }

        // 7. Community HD Photos & <=30s Videos ("මාධ්‍ය - ඡායාරූප සහ වීඩියෝ")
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

    activeFeedViewerItem?.let { item ->
        InAppMediaViewerDialog(
            title = "${item.title} • ${item.groupName}",
            mediaUrl = item.mediaUrl,
            platform = item.platformEnum(),
            onDismiss = { activeFeedViewerItem = null }
        )
    }
}

@Composable
private fun HubShortcutCard(
    icon: ImageVector,
    label: String,
    countLabel: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ObsidianCard,
        border = BorderStroke(1.dp, HairlineGold),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .cinematicClickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = CeremonialCrimson.copy(alpha = 0.28f),
                shape = CircleShape,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = KandyanGoldBright,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = IvoryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = countLabel,
                style = MaterialTheme.typography.labelSmall,
                color = KandyanGold
            )
        }
    }
}

@Composable
private fun HomeEmptySectionCta(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = ObsidianCard,
        border = BorderStroke(1.dp, HairlineGold),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .cinematicClickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = CeremonialCrimsonContainer,
                shape = CircleShape,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = KandyanGoldBright)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = KandyanGoldBright)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = WarmSandInk)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = KandyanGoldBright)
        }
    }
}

@Composable
private fun HomeCloudGroupCard(
    group: CloudDramaGroup,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.75f)),
        modifier = Modifier
            .width(220.dp)
            .cinematicClickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CulturalMediaImage(
                imageSource = group.bannerPhoto,
                fallbackRes = R.drawable.img_jahuta_stage_hero,
                contentDescription = group.groupName,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = group.groupName,
                    style = MaterialTheme.typography.titleSmall,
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
                    color = WarmSandInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HomeNextShowRowCard(
    group: CloudDramaGroup,
    isSi: Boolean,
    onClick: () -> Unit
) {
    val locationText = listOf(group.nextShowTown, group.nextShowVillage, group.province)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .joinToString(" • ")

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .cinematicClickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CulturalMediaImage(
                imageSource = group.bannerPhoto,
                fallbackRes = R.drawable.img_jahuta_stage_hero,
                contentDescription = group.groupName,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = KandyanGold, modifier = Modifier.size(13.dp))
                    Text(
                        text = "${group.nextShowDate} • ${group.nextShowTime.ifBlank { if (isSi) "රාත්‍රී" else "Night" }}",
                        style = MaterialTheme.typography.labelMedium,
                        color = KandyanGold
                    )
                }
                Text(
                    text = group.groupName,
                    style = MaterialTheme.typography.titleSmall,
                    color = IvoryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (locationText.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = WarmSandInk, modifier = Modifier.size(13.dp))
                        Text(
                            text = locationText,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.Filled.Event,
                contentDescription = null,
                tint = KandyanGoldBright
            )
        }
    }
}

@Composable
private fun HomeCloudArtistAvatarCard(
    artist: CloudArtistProfile,
    onClick: () -> Unit
) {
    val lang = LocalAppLanguage.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(104.dp)
            .cinematicClickable(onClick = onClick)
    ) {
        Surface(
            shape = CircleShape,
            border = BorderStroke(1.8.dp, KandyanGoldBright),
            color = ObsidianCard,
            modifier = Modifier.size(72.dp)
        ) {
            CulturalMediaImage(
                imageSource = artist.photoUrl,
                fallbackRes = R.drawable.img_jahuta_drama_scene,
                contentDescription = artist.name,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.labelMedium,
            color = KandyanGoldBright,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = artist.roleTitle.ifBlank { artist.artistTypeEnum().label.get(lang) },
            style = MaterialTheme.typography.labelSmall,
            color = IvoryInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TodayFollowedShowsAlertBanner(
    shows: List<CloudDramaGroup>,
    isSi: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = CeremonialCrimsonContainer,
        border = BorderStroke(1.5.dp, KandyanGoldBright),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .cinematicClickable(onClick = onClick)
            .testTag("today_followed_shows_banner")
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
                    text = if (isSi) "අද දින සංදර්ශන (ඔබ අනුගමනය කරන)" else "Show Day Alert! (Followed Troupes)",
                    style = MaterialTheme.typography.titleSmall,
                    color = KandyanGoldBright
                )
            }
            shows.forEach { group ->
                val loc = listOf(group.nextShowTown, group.nextShowVillage)
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .joinToString(" • ")
                Text(
                    text = if (isSi) {
                        "• ${group.groupName} — $loc (${group.nextShowTime.ifBlank { "රාත්‍රී" }})"
                    } else {
                        "• ${group.groupName} — $loc (${group.nextShowTime.ifBlank { "Tonight" }})"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = IvoryInk
                )
            }
        }
    }
}

@Composable
private fun HomeDramaGroupMediaFeedCard(
    item: GroupMediaItem,
    onClick: () -> Unit
) {
    val platform = item.platformEnum()
    val preview = when {
        platform == MediaSourcePlatform.IMAGE -> item.mediaUrl
        platform == MediaSourcePlatform.YOUTUBE -> youtubeThumbnailUrl(item.mediaUrl)
        else -> null
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.75f)),
        modifier = Modifier
            .width(236.dp)
            .cinematicClickable(onClick = onClick)
            .testTag("home_group_feed_${item.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
            ) {
                if (preview != null) {
                    CulturalMediaImage(
                        imageSource = preview,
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
                        Icon(
                            imageVector = if (platform == MediaSourcePlatform.MP3) Icons.Filled.MusicNote else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = KandyanGoldBright,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianBlack.copy(alpha = 0.1f), ObsidianBlack.copy(alpha = 0.7f))
                            )
                        )
                )
                Surface(
                    color = ObsidianBlack.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, KandyanGold),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = item.groupName.ifBlank { "JAHUTA" },
                        style = MaterialTheme.typography.labelSmall,
                        color = KandyanGoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Surface(
                    color = CeremonialCrimson,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = platform.badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = KandyanGoldBright,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                if (platform == MediaSourcePlatform.YOUTUBE || platform == MediaSourcePlatform.MP3) {
                    Surface(
                        color = KandyanGold.copy(alpha = 0.9f),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (platform == MediaSourcePlatform.MP3) Icons.Filled.MusicNote else Icons.Filled.PlayArrow,
                                contentDescription = item.title,
                                tint = ObsidianBlack,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = IvoryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.groupName.ifBlank { item.categoryEnum().label.si },
                    style = MaterialTheme.typography.bodySmall,
                    color = KandyanGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HomeSoundProviderCard(
    provider: CloudSoundProvider,
    isSi: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.75f)),
        modifier = Modifier
            .width(230.dp)
            .cinematicClickable(onClick = onClick)
            .testTag("home_sound_card_${provider.id}")
    ) {
        Column {
            CulturalMediaImage(
                imageSource = provider.bannerPhoto,
                fallbackRes = R.drawable.img_jahuta_stage_hero,
                contentDescription = provider.companyName,
                modifier = Modifier.fillMaxWidth().height(100.dp)
            )
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = provider.companyName,
                    style = MaterialTheme.typography.titleSmall,
                    color = KandyanGoldBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                RatingSummaryPill(
                    average = provider.ratingAverage,
                    count = provider.ratingCount.toInt(),
                    compact = true
                )
                Text(
                    text = provider.dailyRate.ifBlank { provider.province },
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmSandInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (provider.equipmentTypes.isNotEmpty()) {
                    Text(
                        text = provider.equipmentTypes.take(2).joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = IvoryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
