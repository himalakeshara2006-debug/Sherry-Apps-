package com.example.ui.screens

import android.content.Context
import android.net.Uri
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
import androidx.compose.material.icons.filled.GraphicEq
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.LocalAppLanguage
import com.example.model.CloudDramaGroup
import com.example.model.CloudSoundProvider
import com.example.model.EntityReview
import com.example.model.ShowcaseMediaComment
import com.example.model.ShowcaseMediaItem
import com.example.model.SoundEquipmentPhoto
import com.example.model.UiState
import com.example.ui.components.CulturalEmptyState
import com.example.ui.components.CulturalFilterChip
import com.example.ui.components.CulturalMediaImage
import com.example.ui.components.CulturalSearchBar
import com.example.ui.components.JahutaSectionHeader
import com.example.ui.components.KandyanFiligreeDivider
import com.example.ui.components.MediaShowcaseSection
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
import java.io.File

private enum class SoundDirectoryFilter {
    ALL, MY_SERVICES
}

@Composable
fun SoundProvidersScreen(
    currentUserId: String,
    soundProvidersState: UiState<List<CloudSoundProvider>>,
    selectedPhotosState: UiState<List<SoundEquipmentPhoto>>,
    selectedReviewsState: UiState<List<EntityReview>>,
    showcaseMediaState: UiState<List<ShowcaseMediaItem>>,
    cloudDramaGroups: List<CloudDramaGroup> = emptyList(),
    showcaseCommentsState: UiState<List<ShowcaseMediaComment>> = UiState.Success(emptyList()),
    selectedMediaIdForComments: String? = null,
    onToggleShowcaseLike: (String) -> Unit = {},
    onOpenShowcaseComments: (String) -> Unit = {},
    onCloseShowcaseComments: () -> Unit = {},
    onSubmitShowcaseComment: (mediaId: String, text: String) -> Unit = { _, _ -> },
    onSelectSoundProvider: (String?) -> Unit,
    onMessageProvider: (CloudSoundProvider) -> Unit = {},
    onSaveSoundProvider: (
        existingProviderId: String?,
        companyName: String,
        province: String,
        bannerPhoto: String?,
        equipmentTypes: List<String>,
        equipmentDetails: String,
        transportFee: String,
        dailyRate: String,
        contactPhone: String,
        whatsappLink: String?,
        youtubeLink: String?,
        tiktokLink: String?,
        facebookLink: String?,
        onSaved: (String) -> Unit
    ) -> Unit,
    onDeleteSoundProvider: (providerId: String, onDeleted: () -> Unit) -> Unit,
    onAddEquipmentPhoto: (providerId: String, title: String, photoUrl: String) -> Unit,
    onDeleteEquipmentPhoto: (providerId: String, photoId: String) -> Unit,
    onSubmitReview: (providerId: String, rating: Int, comment: String) -> Unit,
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

    var searchQuery by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(SoundDirectoryFilter.ALL) }
    var activeProviderId by remember { mutableStateOf<String?>(null) }
    var showCreateEditSheet by remember { mutableStateOf(false) }
    var editingProvider by remember { mutableStateOf<CloudSoundProvider?>(null) }

    val providers = (soundProvidersState as? UiState.Success)?.data.orEmpty()
    val activeProvider = remember(providers, activeProviderId) {
        activeProviderId?.let { id -> providers.firstOrNull { it.id == id } }
    }

    val filteredProviders = remember(providers, searchQuery, filter, currentUserId) {
        val q = searchQuery.trim()
        providers.filter { item ->
            val ownerMatch = filter == SoundDirectoryFilter.ALL || item.ownerId == currentUserId
            val queryMatch = q.isEmpty() ||
                item.companyName.contains(q, ignoreCase = true) ||
                item.province.contains(q, ignoreCase = true) ||
                item.equipmentTypes.any { it.contains(q, ignoreCase = true) } ||
                item.equipmentDetails.contains(q, ignoreCase = true)
            ownerMatch && queryMatch
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CreateSoundProviderCtaCard(
                isSi = isSi,
                onCreateClick = {
                    editingProvider = null
                    showCreateEditSheet = true
                }
            )
        }

        item {
            CulturalSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = if (isSi) "සවුන්ඩ් ආයතන, පළාත් හෝ උපාංග සොයන්න..." else "Search sound services, districts, or gear...",
                testTag = "sound_search_input"
            )
        }

        item {
            val myCount = providers.count { it.ownerId == currentUserId }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    CulturalFilterChip(
                        label = if (isSi) "සියලු සවුන්ඩ් ආයතන" else "All Sound Services",
                        selected = filter == SoundDirectoryFilter.ALL,
                        onClick = { filter = SoundDirectoryFilter.ALL },
                        testTag = "filter_all_sound"
                    )
                }
                item {
                    CulturalFilterChip(
                        label = if (isSi) "මගේ සවුන්ඩ් ආයතන ($myCount)" else "My Sound Services ($myCount)",
                        selected = filter == SoundDirectoryFilter.MY_SERVICES,
                        onClick = { filter = SoundDirectoryFilter.MY_SERVICES },
                        testTag = "filter_my_sound"
                    )
                }
            }
        }

        if (soundProvidersState is UiState.Loading) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = KandyanGold, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (isSi) "සවුන්ඩ් ආයතන පූරණය වෙමින්..." else "Loading sound services...",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSandInk
                    )
                }
            }
        }

        if (filteredProviders.isNotEmpty()) {
            item {
                JahutaSectionHeader(
                    title = if (isSi) "ලියාපදිංචි සවුන්ඩ් ආයතන" else "Registered Sound Services"
                )
            }
            items(filteredProviders, key = { it.id }) { provider ->
                SoundProviderCard(
                    provider = provider,
                    isOwner = provider.ownerId == currentUserId,
                    onClick = {
                        activeProviderId = provider.id
                        onSelectSoundProvider(provider.id)
                    }
                )
            }
        } else if (soundProvidersState !is UiState.Loading) {
            item {
                CulturalEmptyState(
                    icon = Icons.Filled.GraphicEq,
                    title = if (isSi) "සවුන්ඩ් ආයතන තවම එක් කර නැත" else "No Sound Services Listed Yet",
                    subtitle = if (isSi) {
                        "ඔබ සවුන්ඩ් ආයතනයක් පවත්වාගෙන යන්නේ නම් ඉහත බොත්තම ඔබා පිටුවක් සාදන්න."
                    } else {
                        "Tap the button above to publish your sound service page with equipment & rates."
                    }
                )
            }
        }

        item { KandyanFiligreeDivider() }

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

    activeProvider?.let { provider ->
        SoundProviderDetailSheet(
            provider = provider,
            currentUserId = currentUserId,
            isOwner = provider.ownerId == currentUserId,
            photosState = selectedPhotosState,
            reviewsState = selectedReviewsState,
            onEditProvider = {
                editingProvider = provider
                showCreateEditSheet = true
            },
            onDeleteProvider = {
                onDeleteSoundProvider(provider.id) {
                    activeProviderId = null
                    onSelectSoundProvider(null)
                }
            },
            onAddEquipmentPhoto = { title, url ->
                onAddEquipmentPhoto(provider.id, title, url)
            },
            onDeleteEquipmentPhoto = { photoId ->
                onDeleteEquipmentPhoto(provider.id, photoId)
            },
            onSubmitReview = { rating, comment ->
                onSubmitReview(provider.id, rating, comment)
            },
            onMessageProvider = { onMessageProvider(provider) },
            onDismiss = {
                activeProviderId = null
                onSelectSoundProvider(null)
            }
        )
    }

    if (showCreateEditSheet) {
        CreateEditSoundProviderSheet(
            existingProvider = editingProvider,
            onDismiss = {
                showCreateEditSheet = false
                editingProvider = null
            },
            onSave = { companyName, province, bannerPhoto, equipmentTypes, equipmentDetails, transportFee, dailyRate, contactPhone, wa, yt, tt, fb ->
                onSaveSoundProvider(
                    editingProvider?.id,
                    companyName,
                    province,
                    bannerPhoto,
                    equipmentTypes,
                    equipmentDetails,
                    transportFee,
                    dailyRate,
                    contactPhone,
                    wa,
                    yt,
                    tt,
                    fb
                ) { savedId ->
                    showCreateEditSheet = false
                    editingProvider = null
                    activeProviderId = savedId
                    onSelectSoundProvider(savedId)
                }
            }
        )
    }
}

@Composable
private fun CreateSoundProviderCtaCard(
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
                        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = KandyanGoldBright)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isSi) "ඔබේ සවුන්ඩ් ආයතනය JAHUTA හි පළ කරන්න" else "Publish Your Sound Service on JAHUTA",
                        style = MaterialTheme.typography.titleSmall,
                        color = KandyanGoldBright
                    )
                    Text(
                        text = if (isSi) {
                            "උපාංග විස්තර, වර්ග, ඡායාරූප, දිනක අය කිරීම්, ට්‍රාන්ස්පෝට් ගාස්තු සහ දුරකථන අංක එක් කරන්න."
                        } else {
                            "Showcase sound gear, photos, transport fee, daily rates & direct contact."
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
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("create_sound_provider_cta")
            ) {
                Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isSi) "සවුන්ඩ් ආයතන පිටුව සාදන්න" else "Create Sound Service Page",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SoundProviderCard(
    provider: CloudSoundProvider,
    isOwner: Boolean,
    onClick: () -> Unit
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
            .testTag("sound_card_${provider.id}")
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(138.dp)) {
                CulturalMediaImage(
                    imageSource = provider.bannerPhoto,
                    fallbackRes = R.drawable.img_jahuta_stage_hero,
                    contentDescription = provider.companyName,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(ObsidianBlack.copy(alpha = 0.08f), ObsidianBlack.copy(alpha = 0.8f))))
                )
                Surface(
                    color = if (isOwner) KandyanGold else CeremonialCrimson,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                ) {
                    Text(
                        text = if (isOwner) {
                            if (isSi) "මගේ ආයතනය" else "My Service"
                        } else {
                            provider.province
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOwner) ObsidianBlack else KandyanGoldBright,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = provider.companyName,
                            style = MaterialTheme.typography.titleMedium,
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
                            text = provider.province,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandInk
                        )
                    }
                    if (provider.contactPhone.isNotBlank()) {
                        IconButton(
                            onClick = { dialPhoneNumber(context, provider.contactPhone) },
                            modifier = Modifier.testTag("dial_sound_${provider.id}")
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = "Call", tint = KandyanGoldBright)
                        }
                    }
                }

                if (provider.equipmentTypes.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        provider.equipmentTypes.take(4).forEach { type ->
                            Surface(
                                color = KandyanGoldSubtle.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = type,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IvoryInk,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (provider.dailyRate.isNotBlank()) {
                        Surface(
                            color = ObsidianBlack.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, HairlineGold),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (isSi) "දිනකට: ${provider.dailyRate}" else "Daily: ${provider.dailyRate}",
                                style = MaterialTheme.typography.labelSmall,
                                color = KandyanGoldBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                    if (provider.transportFee.isNotBlank()) {
                        Surface(
                            color = ObsidianBlack.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, HairlineGold),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (isSi) "ට්‍රාන්ස්පෝට්: ${provider.transportFee}" else "Transport: ${provider.transportFee}",
                                style = MaterialTheme.typography.labelSmall,
                                color = IvoryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
