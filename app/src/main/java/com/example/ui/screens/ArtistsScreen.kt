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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.model.ArtistMediaItem
import com.example.model.ArtistMediaType
import com.example.model.CloudArtistProfile
import com.example.model.CloudArtistType
import com.example.model.EntityReview
import com.example.model.UiState
import com.example.ui.components.CulturalEmptyState
import com.example.ui.components.CulturalFilterChip
import com.example.ui.components.CulturalMediaImage
import com.example.ui.components.CulturalSearchBar
import com.example.ui.components.JahutaSectionHeader
import com.example.ui.components.RatingSummaryPill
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

private enum class ArtistDirectoryScope {
    ALL, MY_PROFILES
}

@Composable
fun ArtistsScreen(
    currentUserId: String,
    defaultArtistName: String,
    cloudArtistsState: UiState<List<CloudArtistProfile>>,
    selectedArtistMediaState: UiState<List<ArtistMediaItem>>,
    selectedArtistReviewsState: UiState<List<EntityReview>>,
    followedArtistIds: Set<String>,
    initialSelectedArtistId: String? = null,
    onSelectCloudArtist: (String?) -> Unit,
    onToggleFollowArtist: (String) -> Unit,
    onMessageArtist: (CloudArtistProfile) -> Unit = {},
    onSaveCloudArtist: (
        existingArtistId: String?,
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
        facebookLink: String?,
        onSaved: (String) -> Unit
    ) -> Unit,
    onDeleteCloudArtist: (artistId: String, onDeleted: () -> Unit) -> Unit,
    onAddArtistMedia: (artistId: String, mediaType: ArtistMediaType, title: String, mediaUrl: String) -> Unit,
    onDeleteArtistMedia: (artistId: String, mediaId: String) -> Unit,
    onSubmitCloudArtistReview: (artistId: String, rating: Int, comment: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val strings = LocalJahutaStrings.current
    val isSi = lang == AppLanguage.SI

    var searchQuery by remember { mutableStateOf("") }
    var scopeFilter by remember { mutableStateOf(ArtistDirectoryScope.ALL) }
    var selectedType by remember { mutableStateOf<CloudArtistType?>(null) }

    var activeCloudArtistId by remember(initialSelectedArtistId) { mutableStateOf(initialSelectedArtistId) }
    var showCreateEditSheet by remember { mutableStateOf(false) }
    var editingCloudArtist by remember { mutableStateOf<CloudArtistProfile?>(null) }

    val cloudArtists = (cloudArtistsState as? UiState.Success)?.data.orEmpty()
    val activeCloudArtist = remember(cloudArtists, activeCloudArtistId) {
        activeCloudArtistId?.let { id -> cloudArtists.firstOrNull { it.id == id } }
    }

    val filteredCloudArtists = remember(cloudArtists, searchQuery, scopeFilter, selectedType, currentUserId) {
        val q = searchQuery.trim()
        cloudArtists.filter { artist ->
            val ownerMatch = scopeFilter == ArtistDirectoryScope.ALL || artist.ownerId == currentUserId
            val typeMatch = selectedType == null || artist.artistTypeEnum() == selectedType
            val queryMatch = q.isEmpty() ||
                artist.name.contains(q, ignoreCase = true) ||
                artist.district.contains(q, ignoreCase = true) ||
                artist.roleTitle.contains(q, ignoreCase = true)
            ownerMatch && typeMatch && queryMatch
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Artist Self-Registration CTA
        item {
            CreateArtistProfileCtaCard(
                isSi = isSi,
                onCreateClick = {
                    editingCloudArtist = null
                    showCreateEditSheet = true
                }
            )
        }

        // 2. Search Bar
        item {
            CulturalSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = strings.searchArtistsHint,
                testTag = "artists_search_input"
            )
        }

        // 3. Scope + Artist Type Filter Chips
        item {
            val myCount = cloudArtists.count { it.ownerId == currentUserId }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    CulturalFilterChip(
                        label = strings.allCategories,
                        selected = scopeFilter == ArtistDirectoryScope.ALL && selectedType == null,
                        onClick = {
                            scopeFilter = ArtistDirectoryScope.ALL
                            selectedType = null
                        },
                        testTag = "artist_role_all"
                    )
                }
                item {
                    CulturalFilterChip(
                        label = if (isSi) "මගේ පිටු ($myCount)" else "My Profiles ($myCount)",
                        selected = scopeFilter == ArtistDirectoryScope.MY_PROFILES,
                        onClick = {
                            scopeFilter = if (scopeFilter == ArtistDirectoryScope.MY_PROFILES) {
                                ArtistDirectoryScope.ALL
                            } else {
                                ArtistDirectoryScope.MY_PROFILES
                            }
                        },
                        testTag = "artist_scope_mine"
                    )
                }
                items(CloudArtistType.entries) { type ->
                    CulturalFilterChip(
                        label = type.label.get(lang),
                        selected = selectedType == type,
                        onClick = {
                            scopeFilter = ArtistDirectoryScope.ALL
                            selectedType = if (selectedType == type) null else type
                        },
                        testTag = "artist_role_${type.name.lowercase()}"
                    )
                }
            }
        }

        if (cloudArtistsState is UiState.Loading) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = KandyanGold, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (isSi) "ශිල්පීන් පූරණය වෙමින්..." else "Loading registered artists...",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSandInk
                    )
                }
            }
        }

        // 4. Registered Cloud Artists
        if (filteredCloudArtists.isNotEmpty()) {
            item {
                JahutaSectionHeader(
                    title = if (isSi) "ලියාපදිංචි කලා ශිල්පීන්" else "Registered Performers & Artists"
                )
            }
            items(filteredCloudArtists, key = { "cloud_artist_${it.id}" }) { artist ->
                CloudArtistCard(
                    artist = artist,
                    isOwner = artist.ownerId == currentUserId,
                    isFollowing = artist.id in followedArtistIds,
                    onClick = {
                        activeCloudArtistId = artist.id
                        onSelectCloudArtist(artist.id)
                    },
                    onToggleFollow = { onToggleFollowArtist(artist.id) }
                )
            }
        }

        if (filteredCloudArtists.isEmpty() && cloudArtistsState !is UiState.Loading) {
            item {
                CulturalEmptyState(
                    icon = Icons.Filled.PersonSearch,
                    title = if (scopeFilter == ArtistDirectoryScope.MY_PROFILES) {
                        if (isSi) "ඔබ තවම ශිල්පී පිටුවක් සාදා නැත" else "No Artist Profile Yet"
                    } else {
                        if (isSi) "ලියාපදිංචි කලා ශිල්පීන් තවම නැත" else "No Registered Artists Yet"
                    },
                    subtitle = if (scopeFilter == ArtistDirectoryScope.MY_PROFILES) {
                        if (isSi) "ඉහත 'ඔබේ කලා ශිල්පී පිටුව සාදන්න' බොත්තම ඔබා ඔබේ විස්තර එක් කරන්න." else "Tap the button above to publish your artist page."
                    } else {
                        if (isSi) "ඔබේ කලා ශිල්පී පිටුව සෑදීමට ඉහත බොත්තම ඔබන්න." else "Tap the button above to register the first artist profile."
                    }
                )
            }
        }
    }

    activeCloudArtist?.let { artist ->
        CloudArtistDetailSheet(
            artist = artist,
            currentUserId = currentUserId,
            isOwner = artist.ownerId == currentUserId,
            isFollowing = artist.id in followedArtistIds,
            mediaState = selectedArtistMediaState,
            reviewsState = selectedArtistReviewsState,
            onToggleFollow = { onToggleFollowArtist(artist.id) },
            onEditArtist = {
                editingCloudArtist = artist
                showCreateEditSheet = true
            },
            onDeleteArtist = {
                onDeleteCloudArtist(artist.id) {
                    activeCloudArtistId = null
                    onSelectCloudArtist(null)
                }
            },
            onAddMediaItem = { mediaType, title, url ->
                onAddArtistMedia(artist.id, mediaType, title, url)
            },
            onDeleteMediaItem = { mediaId ->
                onDeleteArtistMedia(artist.id, mediaId)
            },
            onSubmitReview = { rating, comment ->
                onSubmitCloudArtistReview(artist.id, rating, comment)
            },
            onMessageArtist = { onMessageArtist(artist) },
            onDismiss = {
                activeCloudArtistId = null
                onSelectCloudArtist(null)
            }
        )
    }

    if (showCreateEditSheet) {
        CreateEditArtistSheet(
            existingArtist = editingCloudArtist,
            defaultName = defaultArtistName,
            onDismiss = {
                showCreateEditSheet = false
                editingCloudArtist = null
            },
            onSave = { name, artistType, roleTitle, district, phone, bio, photoUrl, wa, yt, tt, fb ->
                onSaveCloudArtist(
                    editingCloudArtist?.id,
                    name,
                    artistType,
                    roleTitle,
                    district,
                    phone,
                    bio,
                    photoUrl,
                    wa,
                    yt,
                    tt,
                    fb
                ) { savedId ->
                    showCreateEditSheet = false
                    editingCloudArtist = null
                    activeCloudArtistId = savedId
                    onSelectCloudArtist(savedId)
                }
            }
        )
    }
}

@Composable
private fun CreateArtistProfileCtaCard(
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
                        Icon(Icons.Filled.Person, contentDescription = null, tint = KandyanGoldBright)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isSi) "රංගන ශිල්පියෙකු ලෙස ලියාපදිංචි වන්න" else "Register as a JAHUTA Artist",
                        style = MaterialTheme.typography.titleSmall,
                        color = KandyanGoldBright
                    )
                    Text(
                        text = if (isSi) {
                            "ඔබේ ඡායාරූපය, දුරකථන අංකය, වීඩියෝ/ඡායාරූප පෙරදසුන් සහ සමාජ මාධ්‍ය ලින්ක් එක් කරන්න."
                        } else {
                            "Add your photo, specialty, contact number, video & photo previews, and social links."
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
                    .testTag("create_artist_profile_cta")
            ) {
                Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isSi) "ඔබේ කලා ශිල්පී පිටුව සාදන්න" else "Create Your Artist Profile",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun CloudArtistCard(
    artist: CloudArtistProfile,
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
            .clickable(onClick = onClick)
            .testTag("cloud_artist_card_${artist.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                border = BorderStroke(1.8.dp, KandyanGoldBright),
                modifier = Modifier.size(64.dp)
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
                    style = MaterialTheme.typography.titleMedium,
                    color = KandyanGoldBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                RatingSummaryPill(
                    average = artist.ratingAverage,
                    count = artist.ratingCount.toInt(),
                    compact = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = if (isOwner) KandyanGold else CeremonialCrimson.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = artist.roleTitle.ifBlank { artist.artistTypeEnum().label.get(lang) },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOwner) ObsidianBlack else KandyanGoldBright,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (isOwner) {
                        Text(
                            text = if (isSi) "මගේ" else "Mine",
                            style = MaterialTheme.typography.labelSmall,
                            color = KandyanGold
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = KandyanGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = artist.district,
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSandInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FollowButton(
                    isFollowing = isFollowing,
                    onClick = onToggleFollow,
                    testTag = "follow_cloud_artist_${artist.id}"
                )
                if (artist.contactPhone.isNotBlank()) {
                    IconButton(
                        onClick = { dialPhoneNumber(context, artist.contactPhone) },
                        modifier = Modifier.size(36.dp).testTag("card_call_artist_${artist.id}")
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = "Call Artist", tint = KandyanGoldBright, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun FollowButton(
    isFollowing: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val strings = LocalJahutaStrings.current
    if (isFollowing) {
        OutlinedButton(
            onClick = onClick,
            border = BorderStroke(1.dp, KandyanGold),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = KandyanGoldBright),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = modifier.height(40.dp).testTag(testTag)
        ) {
            Text(strings.following, style = MaterialTheme.typography.labelMedium)
        }
    } else {
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = KandyanGold,
                contentColor = ObsidianBlack
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            modifier = modifier.height(40.dp).testTag(testTag)
        ) {
            Text(strings.follow, style = MaterialTheme.typography.labelMedium)
        }
    }
}

