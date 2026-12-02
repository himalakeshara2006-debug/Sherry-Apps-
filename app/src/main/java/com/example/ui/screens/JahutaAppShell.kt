package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.TheaterComedy
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.auth.signOut
import com.example.localization.AppLanguage
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalJahutaStrings
import com.example.media.LocalAmbienceEngine
import com.example.model.UiState
import com.example.notifications.ShowNotificationHelper
import com.example.ui.components.FullAudioPlayerSheet
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.KandyanGold
import com.example.ui.theme.KandyanGoldBright
import com.example.ui.theme.KandyanGoldSubtle
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SinhalaTopicFontFamily
import com.example.ui.theme.WarmSandInk
import com.example.viewmodel.JahutaViewModel
import kotlinx.coroutines.launch

object JahutaRoutes {
    const val HOME = "home"
    const val MUSIC = "music"
    const val DRAMA = "drama"
    const val EVENTS = "events"
    const val PROFILE = "profile"
    const val ARTISTS = "artists"
    const val DRAMA_GROUPS = "drama_groups"
    const val SOUND_PROVIDERS = "sound_providers"
    const val COMMUNITY = "community"
    const val CHAT = "chat"
    const val SETTINGS = "settings"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JahutaAppShell(
    currentUserId: String,
    userEmail: String?,
    viewModel: JahutaViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: JahutaRoutes.HOME

    val strings = LocalJahutaStrings.current
    val language = LocalAppLanguage.current
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val userProfileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val communityPostsState by viewModel.communityPostsState.collectAsStateWithLifecycle()
    val commentsState by viewModel.commentsState.collectAsStateWithLifecycle()
    val selectedPostIdForComments by viewModel.selectedPostIdForComments.collectAsStateWithLifecycle()
    val cloudDramaGroupsState by viewModel.cloudDramaGroupsState.collectAsStateWithLifecycle()
    val selectedGroupArtistsState by viewModel.selectedGroupArtistsState.collectAsStateWithLifecycle()
    val selectedGroupMediaState by viewModel.selectedGroupMediaState.collectAsStateWithLifecycle()
    val selectedGroupReviewsState by viewModel.selectedGroupReviewsState.collectAsStateWithLifecycle()
    val cloudArtistsState by viewModel.cloudArtistsState.collectAsStateWithLifecycle()
    val selectedArtistMediaState by viewModel.selectedArtistMediaState.collectAsStateWithLifecycle()
    val selectedArtistReviewsState by viewModel.selectedArtistReviewsState.collectAsStateWithLifecycle()
    val dramaGroupFeedState by viewModel.dramaGroupFeedState.collectAsStateWithLifecycle()
    val soundProvidersState by viewModel.soundProvidersState.collectAsStateWithLifecycle()
    val selectedSoundPhotosState by viewModel.selectedSoundProviderPhotosState.collectAsStateWithLifecycle()
    val selectedSoundReviewsState by viewModel.selectedSoundProviderReviewsState.collectAsStateWithLifecycle()
    val showcaseMediaState by viewModel.showcaseMediaState.collectAsStateWithLifecycle()
    val showcaseCommentsState by viewModel.showcaseCommentsState.collectAsStateWithLifecycle()
    val selectedMediaIdForComments by viewModel.selectedMediaIdForComments.collectAsStateWithLifecycle()
    val publicUsersState by viewModel.publicUsersState.collectAsStateWithLifecycle()
    val chatsState by viewModel.chatsState.collectAsStateWithLifecycle()
    val activeChatId by viewModel.activeChatId.collectAsStateWithLifecycle()
    val activeChatMessagesState by viewModel.activeChatMessagesState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val ambienceEngine = LocalAmbienceEngine.current

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.feedbackMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var focusedArtistId by remember { mutableStateOf<String?>(null) }

    val userProfile = (userProfileState as? UiState.Success)?.data
    val favSongIds = remember(userProfile?.favoriteSongIds) { userProfile?.favoriteSongIds.orEmpty().toSet() }
    val followedArtistIds = remember(userProfile?.followedArtistIds) { userProfile?.followedArtistIds.orEmpty().toSet() }
    val followedGroupIds = remember(userProfile?.followedGroupIds) { userProfile?.followedGroupIds.orEmpty().toSet() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* If granted, the LaunchedEffect below posts pending today alerts automatically */ }

    fun toggleFollowGroupWithNotificationPermission(groupId: String) {
        val aboutToFollow = groupId !in followedGroupIds
        if (aboutToFollow &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !ShowNotificationHelper.hasNotificationPermission(context)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        viewModel.toggleFollowGroup(groupId)
    }

    LaunchedEffect(
        cloudDramaGroupsState,
        followedGroupIds,
        preferences.eventNotificationsEnabled,
        preferences.notifiedShowKeys
    ) {
        if (!preferences.eventNotificationsEnabled) return@LaunchedEffect
        val groups = (cloudDramaGroupsState as? UiState.Success)?.data.orEmpty()
        val today = ShowNotificationHelper.todayIsoDate()
        groups
            .filter { it.id in followedGroupIds && it.nextShowDate.trim() == today && it.hasNextShow() }
            .forEach { group ->
                val showKey = ShowNotificationHelper.showKeyFor(group)
                if (showKey !in preferences.notifiedShowKeys) {
                    val posted = ShowNotificationHelper.postFollowedShowNotification(context, group, language)
                    if (posted) {
                        viewModel.markShowNotified(showKey)
                    }
                }
            }
    }

    val tabs = listOf(
        BottomNavTab(JahutaRoutes.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home),
        BottomNavTab(JahutaRoutes.MUSIC, strings.navMusic, Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary),
        BottomNavTab(JahutaRoutes.DRAMA, strings.navDrama, Icons.Filled.TheaterComedy, Icons.Outlined.TheaterComedy),
        BottomNavTab(JahutaRoutes.EVENTS, strings.navEvents, Icons.Filled.Event, Icons.Outlined.Event),
        BottomNavTab(JahutaRoutes.PROFILE, strings.navProfile, Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle)
    )
    val primaryRoutes = remember { tabs.map { it.route }.toSet() }
    val showBackButton = currentRoute != JahutaRoutes.HOME

    fun navigateTopTab(route: String) {
        ambienceEngine?.playTouchChime()
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun handlePhoneBack() {
        ambienceEngine?.playTouchChime()
        if (!navController.popBackStack()) {
            navigateTopTab(JahutaRoutes.HOME)
        }
    }

    fun openChatWithOwner(
        ownerId: String,
        peerName: String,
        peerPhoto: String?,
        peerGroup: String?
    ) {
        ambienceEngine?.playTouchChime()
        viewModel.startChatWithPeer(
            peerUid = ownerId,
            peerName = peerName,
            peerPhoto = peerPhoto,
            peerGroup = peerGroup
        ) {
            navController.navigate(JahutaRoutes.CHAT) { launchSingleTop = true }
        }
    }

    val screenTitle = when (currentRoute) {
        JahutaRoutes.HOME -> strings.appName
        JahutaRoutes.MUSIC -> strings.navMusic
        JahutaRoutes.DRAMA -> strings.navDrama
        JahutaRoutes.EVENTS -> strings.navEvents
        JahutaRoutes.PROFILE -> strings.navProfile
        JahutaRoutes.ARTISTS -> strings.navArtists
        JahutaRoutes.DRAMA_GROUPS -> strings.navDramaGroups
        JahutaRoutes.SOUND_PROVIDERS -> if (language == AppLanguage.SI) "සවුන්ඩ් ආයතන" else "Sound Services"
        JahutaRoutes.COMMUNITY -> strings.navCommunity
        JahutaRoutes.CHAT -> strings.navMessages
        JahutaRoutes.SETTINGS -> strings.navSettings
        else -> strings.appName
    }

    BackHandler(enabled = showBackButton) {
        handlePhoneBack()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = ObsidianSurface,
                        titleContentColor = KandyanGoldBright
                    ),
                    navigationIcon = {
                        if (showBackButton) {
                            IconButton(
                                onClick = { handlePhoneBack() },
                                modifier = Modifier.testTag("top_bar_back")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = if (language == AppLanguage.SI) "ආපසු" else "Back",
                                    tint = KandyanGoldBright
                                )
                            }
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.ic_jahuta_emblem),
                                contentDescription = strings.appName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .padding(start = 12.dp)
                                    .size(34.dp)
                                    .clip(CircleShape)
                            )
                        }
                    },
                    title = {
                        Text(
                            text = screenTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        Surface(
                            onClick = {
                                ambienceEngine?.playTouchChime()
                                viewModel.toggleLanguage()
                            },
                            color = ObsidianCard,
                            border = BorderStroke(1.dp, HairlineGold),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .testTag("top_bar_language_toggle")
                        ) {
                            Text(
                                text = if (language == AppLanguage.EN) "සිං" else "EN",
                                style = if (language == AppLanguage.EN) {
                                    MaterialTheme.typography.labelLarge.copy(fontFamily = SinhalaTopicFontFamily)
                                } else {
                                    MaterialTheme.typography.labelLarge
                                },
                                color = KandyanGoldBright,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                ambienceEngine?.playTouchChime()
                                viewModel.selectChat(null)
                                navController.navigate(JahutaRoutes.CHAT) { launchSingleTop = true }
                            },
                            modifier = Modifier.testTag("top_bar_chat")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Chat,
                                contentDescription = strings.navMessages,
                                tint = if (currentRoute == JahutaRoutes.CHAT) KandyanGoldBright else WarmSandInk
                            )
                        }
                        IconButton(
                            onClick = {
                                ambienceEngine?.playTouchChime()
                                navController.navigate(JahutaRoutes.COMMUNITY) { launchSingleTop = true }
                            },
                            modifier = Modifier.testTag("top_bar_community")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Forum,
                                contentDescription = strings.navCommunity,
                                tint = if (currentRoute == JahutaRoutes.COMMUNITY) KandyanGoldBright else WarmSandInk
                            )
                        }
                        IconButton(
                            onClick = {
                                ambienceEngine?.playTouchChime()
                                navController.navigate(JahutaRoutes.SETTINGS) { launchSingleTop = true }
                            },
                            modifier = Modifier.testTag("top_bar_settings")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = strings.navSettings,
                                tint = if (currentRoute == JahutaRoutes.SETTINGS) KandyanGoldBright else WarmSandInk
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ObsidianSurface)
                    ) {
                        if (audioState.currentSong != null) {
                            MiniAudioPlayerBar(
                                audioState = audioState,
                                onTogglePlayPause = { viewModel.togglePlayPause() },
                                onOpenFullPlayer = { viewModel.setAudioSheetOpen(true) }
                            )
                        }
                        NavigationBar(
                            containerColor = ObsidianSurface,
                            contentColor = IvoryInk,
                            modifier = Modifier.navigationBarsPadding()
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = KandyanGoldBright,
                                        selectedTextColor = KandyanGoldBright,
                                        indicatorColor = KandyanGoldSubtle,
                                        unselectedIconColor = WarmSandInk,
                                        unselectedTextColor = WarmSandInk
                                    ),
                                    modifier = Modifier.testTag("bottom_nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        contentColor = IvoryInk,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.size(12.dp))
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = KandyanGoldBright,
                                    selectedTextColor = KandyanGoldBright,
                                    indicatorColor = KandyanGoldSubtle,
                                    unselectedIconColor = WarmSandInk,
                                    unselectedTextColor = WarmSandInk
                                ),
                                modifier = Modifier.testTag("rail_nav_${tab.route}")
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (useNavRail && audioState.currentSong != null) {
                        MiniAudioPlayerBar(
                            audioState = audioState,
                            onTogglePlayPause = { viewModel.togglePlayPause() },
                            onOpenFullPlayer = { viewModel.setAudioSheetOpen(true) },
                            modifier = Modifier.widthIn(max = 680.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = JahutaRoutes.HOME,
                            modifier = Modifier.widthIn(max = 680.dp).fillMaxSize()
                        ) {
                            composable(JahutaRoutes.HOME) {
                                val cloudGroups = (cloudDramaGroupsState as? UiState.Success)?.data.orEmpty()
                                val cloudArtists = (cloudArtistsState as? UiState.Success)?.data.orEmpty()
                                val groupFeed = (dramaGroupFeedState as? UiState.Success)?.data.orEmpty()
                                val providers = (soundProvidersState as? UiState.Success)?.data.orEmpty()
                                HomeScreen(
                                    currentUserId = currentUserId,
                                    cloudDramaGroups = cloudGroups,
                                    cloudArtists = cloudArtists,
                                    followedGroupIds = followedGroupIds,
                                    dramaGroupFeed = groupFeed,
                                    soundProviders = providers,
                                    showcaseMediaState = showcaseMediaState,
                                    showcaseCommentsState = showcaseCommentsState,
                                    selectedMediaIdForComments = selectedMediaIdForComments,
                                    onToggleShowcaseLike = { viewModel.toggleShowcaseMediaLike(it) },
                                    onOpenShowcaseComments = { viewModel.openShowcaseComments(it) },
                                    onCloseShowcaseComments = { viewModel.closeShowcaseComments() },
                                    onSubmitShowcaseComment = { mediaId, text -> viewModel.submitShowcaseComment(mediaId, text) },
                                    onNavigateMusic = { navigateTopTab(JahutaRoutes.MUSIC) },
                                    onNavigateDrama = { navigateTopTab(JahutaRoutes.DRAMA) },
                                    onNavigateEvents = { navigateTopTab(JahutaRoutes.EVENTS) },
                                    onNavigateArtists = {
                                        ambienceEngine?.playTouchChime()
                                        focusedArtistId = null
                                        navController.navigate(JahutaRoutes.ARTISTS) { launchSingleTop = true }
                                    },
                                    onNavigateGroups = {
                                        ambienceEngine?.playTouchChime()
                                        navController.navigate(JahutaRoutes.DRAMA_GROUPS) { launchSingleTop = true }
                                    },
                                    onNavigateSoundProviders = {
                                        ambienceEngine?.playTouchChime()
                                        navController.navigate(JahutaRoutes.SOUND_PROVIDERS) { launchSingleTop = true }
                                    },
                                    onNavigateCommunity = {
                                        ambienceEngine?.playTouchChime()
                                        navController.navigate(JahutaRoutes.COMMUNITY) { launchSingleTop = true }
                                    },
                                    onNavigateChat = {
                                        ambienceEngine?.playTouchChime()
                                        viewModel.selectChat(null)
                                        navController.navigate(JahutaRoutes.CHAT) { launchSingleTop = true }
                                    },
                                    onPlayGroupMp3 = { item ->
                                        viewModel.playGroupMp3(context, item)
                                    },
                                    onUploadShowcasePhoto = { title, desc, photoUri, onSuccess ->
                                        viewModel.uploadShowcasePhoto(title, desc, photoUri, onSuccess)
                                    },
                                    onUploadShowcaseVideo = { title, desc, dur, preview, mime, chunks, localPath, sizeBytes, onSuccess ->
                                        viewModel.uploadShowcaseVideo(context, title, desc, dur, preview, mime, chunks, localPath, sizeBytes, onSuccess)
                                    },
                                    onLoadShowcaseVideoFile = { ctx, item, onLoaded, onErr ->
                                        viewModel.loadShowcaseVideoFile(ctx, item, onLoaded, onErr)
                                    },
                                    onDownloadShowcaseVideo = { ctx, item, onNeedSaf ->
                                        viewModel.downloadShowcaseVideo(ctx, item, onNeedSaf)
                                    },
                                    onCompleteSafDownload = { ctx, srcPath, destUri ->
                                        viewModel.completeSafVideoDownload(ctx, srcPath, destUri)
                                    },
                                    onDeleteShowcaseMediaItem = { id -> viewModel.deleteShowcaseMediaItem(id) }
                                )
                            }
                            composable(JahutaRoutes.MUSIC) {
                                val cloudGroups = (cloudDramaGroupsState as? UiState.Success)?.data.orEmpty()
                                MusicScreen(
                                    currentUserId = currentUserId,
                                    showcaseMediaState = showcaseMediaState,
                                    cloudDramaGroups = cloudGroups,
                                    showcaseCommentsState = showcaseCommentsState,
                                    selectedMediaIdForComments = selectedMediaIdForComments,
                                    onToggleShowcaseLike = { viewModel.toggleShowcaseMediaLike(it) },
                                    onOpenShowcaseComments = { viewModel.openShowcaseComments(it) },
                                    onCloseShowcaseComments = { viewModel.closeShowcaseComments() },
                                    onSubmitShowcaseComment = { mediaId, text -> viewModel.submitShowcaseComment(mediaId, text) },
                                    onUploadShowcasePhoto = { title, desc, photoUri, onSuccess ->
                                        viewModel.uploadShowcasePhoto(title, desc, photoUri, onSuccess)
                                    },
                                    onUploadShowcaseVideo = { title, desc, dur, preview, mime, chunks, localPath, sizeBytes, onSuccess ->
                                        viewModel.uploadShowcaseVideo(context, title, desc, dur, preview, mime, chunks, localPath, sizeBytes, onSuccess)
                                    },
                                    onLoadShowcaseVideoFile = { ctx, item, onLoaded, onErr ->
                                        viewModel.loadShowcaseVideoFile(ctx, item, onLoaded, onErr)
                                    },
                                    onDownloadShowcaseVideo = { ctx, item, onNeedSaf ->
                                        viewModel.downloadShowcaseVideo(ctx, item, onNeedSaf)
                                    },
                                    onCompleteSafDownload = { ctx, srcPath, destUri ->
                                        viewModel.completeSafVideoDownload(ctx, srcPath, destUri)
                                    },
                                    onDeleteShowcaseMediaItem = { id -> viewModel.deleteShowcaseMediaItem(id) }
                                )
                            }
                            composable(JahutaRoutes.DRAMA) {
                                DramaScreen(
                                    dramaGroupFeedState = dramaGroupFeedState,
                                    onPlayGroupMp3 = { item ->
                                        viewModel.playGroupMp3(context, item)
                                    }
                                )
                            }
                            composable(JahutaRoutes.EVENTS) {
                                EventsScreen(
                                    currentUserId = currentUserId,
                                    cloudDramaGroupsState = cloudDramaGroupsState,
                                    followedGroupIds = followedGroupIds,
                                    onToggleFollowGroup = { toggleFollowGroupWithNotificationPermission(it) },
                                    onMessageGroup = { group ->
                                        openChatWithOwner(
                                            ownerId = group.ownerId,
                                            peerName = group.directorName.ifBlank { group.groupName },
                                            peerPhoto = group.directorPhoto ?: group.bannerPhoto,
                                            peerGroup = group.groupName
                                        )
                                    }
                                )
                            }
                            composable(JahutaRoutes.PROFILE) {
                                val cloudGroups = (cloudDramaGroupsState as? UiState.Success)?.data.orEmpty()
                                val cloudArtists = (cloudArtistsState as? UiState.Success)?.data.orEmpty()
                                ProfileScreen(
                                    userEmail = userEmail,
                                    profileState = userProfileState,
                                    cloudDramaGroups = cloudGroups,
                                    cloudArtists = cloudArtists,
                                    onUpdateProfile = { name, role, bio -> viewModel.updateProfile(name, role, bio) },
                                    onNavigateGroups = {
                                        navController.navigate(JahutaRoutes.DRAMA_GROUPS) { launchSingleTop = true }
                                    },
                                    onNavigateArtists = {
                                        focusedArtistId = null
                                        navController.navigate(JahutaRoutes.ARTISTS) { launchSingleTop = true }
                                    },
                                    onNavigateCommunity = {
                                        navController.navigate(JahutaRoutes.COMMUNITY) { launchSingleTop = true }
                                    },
                                    onNavigateSettings = {
                                        navController.navigate(JahutaRoutes.SETTINGS) { launchSingleTop = true }
                                    },
                                    onSignOut = {
                                        scope.launch {
                                            viewModel.markManualSignOut()
                                            signOut(credentialManager = credentialManager, scope = scope)
                                        }
                                    }
                                )
                            }
                            composable(JahutaRoutes.ARTISTS) {
                                ArtistsScreen(
                                    currentUserId = currentUserId,
                                    defaultArtistName = userProfile?.displayName.orEmpty(),
                                    cloudArtistsState = cloudArtistsState,
                                    selectedArtistMediaState = selectedArtistMediaState,
                                    selectedArtistReviewsState = selectedArtistReviewsState,
                                    followedArtistIds = followedArtistIds,
                                    initialSelectedArtistId = focusedArtistId,
                                    onSelectCloudArtist = { viewModel.selectCloudArtist(it) },
                                    onToggleFollowArtist = { viewModel.toggleFollowArtist(it) },
                                    onMessageArtist = { artist ->
                                        openChatWithOwner(
                                            ownerId = artist.ownerId,
                                            peerName = artist.name,
                                            peerPhoto = artist.photoUrl,
                                            peerGroup = null
                                        )
                                    },
                                    onSaveCloudArtist = { existingId, name, artistType, roleTitle, district, phone, bio, photoUrl, wa, yt, tt, fb, onSaved ->
                                        viewModel.saveCloudArtist(
                                            existingArtistId = existingId,
                                            name = name,
                                            artistType = artistType,
                                            roleTitle = roleTitle,
                                            district = district,
                                            contactPhone = phone,
                                            bio = bio,
                                            photoUrl = photoUrl,
                                            whatsappLink = wa,
                                            youtubeLink = yt,
                                            tiktokLink = tt,
                                            facebookLink = fb,
                                            onSaved = onSaved
                                        )
                                    },
                                    onDeleteCloudArtist = { artistId, onDeleted ->
                                        viewModel.deleteCloudArtist(artistId, onDeleted)
                                    },
                                    onAddArtistMedia = { artistId, mediaType, title, url ->
                                        viewModel.addMediaToCloudArtist(artistId, mediaType, title, url)
                                    },
                                    onDeleteArtistMedia = { artistId, mediaId ->
                                        viewModel.deleteMediaFromCloudArtist(artistId, mediaId)
                                    },
                                    onSubmitCloudArtistReview = { artistId, rating, comment ->
                                        viewModel.submitCloudArtistReview(artistId, rating, comment)
                                    }
                                )
                            }
                            composable(JahutaRoutes.DRAMA_GROUPS) {
                                DramaGroupsScreen(
                                    currentUserId = currentUserId,
                                    defaultDirectorName = userProfile?.displayName.orEmpty(),
                                    cloudGroupsState = cloudDramaGroupsState,
                                    selectedArtistsState = selectedGroupArtistsState,
                                    selectedMediaState = selectedGroupMediaState,
                                    selectedGroupReviewsState = selectedGroupReviewsState,
                                    followedGroupIds = followedGroupIds,
                                    onSelectCloudGroup = { viewModel.selectCloudGroup(it) },
                                    onToggleFollowGroup = { toggleFollowGroupWithNotificationPermission(it) },
                                    onMessageDirector = { group ->
                                        openChatWithOwner(
                                            ownerId = group.ownerId,
                                            peerName = group.directorName.ifBlank { group.groupName },
                                            peerPhoto = group.directorPhoto ?: group.bannerPhoto,
                                            peerGroup = group.groupName
                                        )
                                    },
                                    onSaveCloudGroup = { existingId, groupName, province, bannerPhoto, description, artistCount, directorName, directorPhone, directorPhoto, bookingContactName, bookingContactPhone, pastPerformances, upcomingLocations, whatsappLink, youtubeLink, tiktokLink, facebookLink, onSaved ->
                                        viewModel.saveCloudDramaGroup(
                                            existingGroupId = existingId,
                                            groupName = groupName,
                                            province = province,
                                            bannerPhoto = bannerPhoto,
                                            description = description,
                                            artistCount = artistCount,
                                            directorName = directorName,
                                            directorPhone = directorPhone,
                                            directorPhoto = directorPhoto,
                                            bookingContactName = bookingContactName,
                                            bookingContactPhone = bookingContactPhone,
                                            pastPerformances = pastPerformances,
                                            upcomingLocations = upcomingLocations,
                                            whatsappLink = whatsappLink,
                                            youtubeLink = youtubeLink,
                                            tiktokLink = tiktokLink,
                                            facebookLink = facebookLink,
                                            onSaved = onSaved
                                        )
                                    },
                                    onDeleteCloudGroup = { groupId, onDeleted ->
                                        viewModel.deleteCloudDramaGroup(groupId, onDeleted)
                                    },
                                    onAddGroupArtist = { groupId, name, roleCat, roleTitle, photo ->
                                        viewModel.addArtistToCloudGroup(groupId, name, roleCat, roleTitle, photo)
                                    },
                                    onDeleteGroupArtist = { groupId, artistId ->
                                        viewModel.deleteArtistFromCloudGroup(groupId, artistId)
                                    },
                                    onAddGroupMedia = { groupId, groupName, category, title, mediaUrl, chunks, mimeType ->
                                        viewModel.addMediaToCloudGroup(groupId, groupName, category, title, mediaUrl, chunks, mimeType)
                                    },
                                    onPlayMp3Media = { item ->
                                        viewModel.playGroupMp3(context, item)
                                    },
                                    onUpdateNextShow = { groupId, town, village, showDate, showTime ->
                                        viewModel.updateDramaGroupNextShow(groupId, town, village, showDate, showTime)
                                    },
                                    onDeleteGroupMedia = { groupId, mediaId ->
                                        viewModel.deleteMediaFromCloudGroup(groupId, mediaId)
                                    },
                                    onSubmitGroupReview = { groupId, rating, comment ->
                                        viewModel.submitDramaGroupReview(groupId, rating, comment)
                                    }
                                )
                            }
                            composable(JahutaRoutes.SOUND_PROVIDERS) {
                                val cloudGroups = (cloudDramaGroupsState as? UiState.Success)?.data.orEmpty()
                                SoundProvidersScreen(
                                    currentUserId = currentUserId,
                                    soundProvidersState = soundProvidersState,
                                    selectedPhotosState = selectedSoundPhotosState,
                                    selectedReviewsState = selectedSoundReviewsState,
                                    showcaseMediaState = showcaseMediaState,
                                    cloudDramaGroups = cloudGroups,
                                    showcaseCommentsState = showcaseCommentsState,
                                    selectedMediaIdForComments = selectedMediaIdForComments,
                                    onToggleShowcaseLike = { viewModel.toggleShowcaseMediaLike(it) },
                                    onOpenShowcaseComments = { viewModel.openShowcaseComments(it) },
                                    onCloseShowcaseComments = { viewModel.closeShowcaseComments() },
                                    onSubmitShowcaseComment = { mediaId, text -> viewModel.submitShowcaseComment(mediaId, text) },
                                    onSelectSoundProvider = { viewModel.selectSoundProvider(it) },
                                    onMessageProvider = { provider ->
                                        openChatWithOwner(
                                            ownerId = provider.ownerId,
                                            peerName = provider.companyName,
                                            peerPhoto = provider.bannerPhoto,
                                            peerGroup = null
                                        )
                                    },
                                    onSaveSoundProvider = { existingId, companyName, province, bannerPhoto, equipmentTypes, equipmentDetails, transportFee, dailyRate, contactPhone, wa, yt, tt, fb, onSaved ->
                                        viewModel.saveSoundProvider(
                                            existingProviderId = existingId,
                                            companyName = companyName,
                                            province = province,
                                            bannerPhoto = bannerPhoto,
                                            equipmentTypes = equipmentTypes,
                                            equipmentDetails = equipmentDetails,
                                            transportFee = transportFee,
                                            dailyRate = dailyRate,
                                            contactPhone = contactPhone,
                                            whatsappLink = wa,
                                            youtubeLink = yt,
                                            tiktokLink = tt,
                                            facebookLink = fb,
                                            onSaved = onSaved
                                        )
                                    },
                                    onDeleteSoundProvider = { providerId, onDeleted ->
                                        viewModel.deleteSoundProvider(providerId, onDeleted)
                                    },
                                    onAddEquipmentPhoto = { providerId, title, photoUrl ->
                                        viewModel.addSoundEquipmentPhoto(providerId, title, photoUrl)
                                    },
                                    onDeleteEquipmentPhoto = { providerId, photoId ->
                                        viewModel.deleteSoundEquipmentPhoto(providerId, photoId)
                                    },
                                    onSubmitReview = { providerId, rating, comment ->
                                        viewModel.submitSoundProviderReview(providerId, rating, comment)
                                    },
                                    onUploadShowcasePhoto = { title, desc, photoUri, onSuccess ->
                                        viewModel.uploadShowcasePhoto(title, desc, photoUri, onSuccess)
                                    },
                                    onUploadShowcaseVideo = { title, desc, dur, preview, mime, chunks, localPath, sizeBytes, onSuccess ->
                                        viewModel.uploadShowcaseVideo(context, title, desc, dur, preview, mime, chunks, localPath, sizeBytes, onSuccess)
                                    },
                                    onLoadShowcaseVideoFile = { ctx, item, onLoaded, onErr ->
                                        viewModel.loadShowcaseVideoFile(ctx, item, onLoaded, onErr)
                                    },
                                    onDownloadShowcaseVideo = { ctx, item, onNeedSaf ->
                                        viewModel.downloadShowcaseVideo(ctx, item, onNeedSaf)
                                    },
                                    onCompleteSafDownload = { ctx, srcPath, destUri ->
                                        viewModel.completeSafVideoDownload(ctx, srcPath, destUri)
                                    },
                                    onDeleteShowcaseMediaItem = { id -> viewModel.deleteShowcaseMediaItem(id) }
                                )
                            }
                            composable(JahutaRoutes.COMMUNITY) {
                                val cloudArtists = (cloudArtistsState as? UiState.Success)?.data.orEmpty()
                                val cloudGroups = (cloudDramaGroupsState as? UiState.Success)?.data.orEmpty()
                                CommunityScreen(
                                    currentUserId = currentUserId,
                                    postsState = communityPostsState,
                                    commentsState = commentsState,
                                    selectedPostIdForComments = selectedPostIdForComments,
                                    cloudArtists = cloudArtists,
                                    cloudDramaGroups = cloudGroups,
                                    followedArtistIds = followedArtistIds,
                                    followedGroupIds = followedGroupIds,
                                    onToggleFollowArtist = { viewModel.toggleFollowArtist(it) },
                                    onToggleFollowGroup = { toggleFollowGroupWithNotificationPermission(it) },
                                    onCreatePost = { cat, content, tag -> viewModel.createPost(cat, content, tag) },
                                    onToggleLike = { viewModel.togglePostLike(it) },
                                    onDeletePost = { viewModel.deletePost(it) },
                                    onOpenComments = { viewModel.openComments(it) },
                                    onCloseComments = { viewModel.closeComments() },
                                    onSubmitComment = { postId, text -> viewModel.submitComment(postId, text) }
                                )
                            }
                            composable(JahutaRoutes.CHAT) {
                                ChatScreen(
                                    currentUserId = currentUserId,
                                    publicUsersState = publicUsersState,
                                    chatsState = chatsState,
                                    activeChatId = activeChatId,
                                    activeMessagesState = activeChatMessagesState,
                                    onSelectChat = { viewModel.selectChat(it) },
                                    onStartChatWithUser = { peer ->
                                        viewModel.startChatWithPeer(
                                            peerUid = peer.userId,
                                            peerName = peer.displayName,
                                            peerPhoto = peer.photoUrl,
                                            peerGroup = peer.groupName
                                        ) { /* activeChatId updates in ViewModel */ }
                                    },
                                    onSendMessage = { chatId, participants, text ->
                                        viewModel.sendChatMessage(chatId, participants, text)
                                    }
                                )
                            }
                            composable(JahutaRoutes.SETTINGS) {
                                SettingsScreen(
                                    preferences = preferences,
                                    onSelectLanguage = { viewModel.setLanguage(it) },
                                    onToggleEventNotifications = { viewModel.setEventNotifications(it) },
                                    onToggleCommunityNotifications = { viewModel.setCommunityNotifications(it) },
                                    onTogglePublicProfile = { viewModel.setPublicProfileVisible(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (audioState.isPlayerSheetOpen && audioState.currentSong != null) {
        val currentSong = audioState.currentSong!!
        FullAudioPlayerSheet(
            audioState = audioState,
            isFavorite = currentSong.id in favSongIds,
            onToggleFavorite = { viewModel.toggleFavoriteSong(currentSong.id) },
            onTogglePlayPause = { viewModel.togglePlayPause() },
            onSeek = { viewModel.seekAudio(it) },
            onNext = { viewModel.skipNext() },
            onPrevious = { viewModel.skipPrevious() },
            onDismiss = { viewModel.setAudioSheetOpen(false) }
        )
    }
}
