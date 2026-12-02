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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.LocalAppLanguage
import com.example.model.CloudSoundProvider
import com.example.model.EntityReview
import com.example.model.MediaSourcePlatform
import com.example.model.SoundEquipmentPhoto
import com.example.model.UiState
import com.example.ui.components.CulturalFilterChip
import com.example.ui.components.CulturalMediaImage
import com.example.ui.components.InAppMediaViewerDialog
import com.example.ui.components.KandyanFiligreeDivider
import com.example.ui.components.RatingAndCommentsSection
import com.example.ui.components.RatingSummaryPill
import com.example.ui.components.compressPickedImageToHdDataUri
import com.example.ui.components.dialPhoneNumber
import com.example.ui.theme.CeremonialCrimson
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.KandyanGold
import com.example.ui.theme.KandyanGoldBright
import com.example.ui.theme.KandyanGoldSubtle
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.WarmSandInk

private val DefaultEquipmentTypeOptions = listOf(
    "Line Array",
    "Subwoofer",
    "Wireless Mics",
    "Digital Mixer",
    "Stage Lighting",
    "Monitors",
    "Generator",
    "Horn Speakers"
)

@Composable
private fun soundFieldColors() = OutlinedTextFieldDefaults.colors(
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
fun SoundProviderDetailSheet(
    provider: CloudSoundProvider,
    currentUserId: String,
    isOwner: Boolean,
    photosState: UiState<List<SoundEquipmentPhoto>>,
    reviewsState: UiState<List<EntityReview>>,
    onEditProvider: () -> Unit,
    onDeleteProvider: () -> Unit,
    onAddEquipmentPhoto: (title: String, photoUrl: String) -> Unit,
    onDeleteEquipmentPhoto: (photoId: String) -> Unit,
    onSubmitReview: (rating: Int, comment: String) -> Unit,
    onMessageProvider: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showAddPhotoDialog by remember { mutableStateOf(false) }
    var viewerPhoto by remember { mutableStateOf<SoundEquipmentPhoto?>(null) }

    val photos = (photosState as? UiState.Success)?.data.orEmpty()
    val reviews = (reviewsState as? UiState.Success)?.data.orEmpty()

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
                    .height(185.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                CulturalMediaImage(
                    imageSource = provider.bannerPhoto,
                    fallbackRes = R.drawable.img_jahuta_stage_hero,
                    contentDescription = provider.companyName,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianBlack.copy(alpha = 0.1f), ObsidianBlack.copy(alpha = 0.86f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(color = CeremonialCrimson, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = provider.province,
                            style = MaterialTheme.typography.labelMedium,
                            color = KandyanGoldBright,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = provider.companyName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = KandyanGoldBright
                    )
                    RatingSummaryPill(
                        average = provider.ratingAverage,
                        count = provider.ratingCount.toInt()
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (provider.contactPhone.isNotBlank()) {
                    Button(
                        onClick = { dialPhoneNumber(context, provider.contactPhone) },
                        colors = ButtonDefaults.buttonColors(containerColor = KandyanGold, contentColor = ObsidianBlack),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("sound_detail_call_button")
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isSi) "අමතන්න • ${provider.contactPhone}" else "Call • ${provider.contactPhone}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (!isOwner && provider.ownerId.isNotBlank() && provider.ownerId != currentUserId) {
                    OutlinedButton(
                        onClick = onMessageProvider,
                        border = BorderStroke(1.dp, KandyanGold),
                        modifier = Modifier
                            .then(if (provider.contactPhone.isBlank()) Modifier.weight(1f) else Modifier)
                            .height(48.dp)
                            .testTag("sound_detail_message_button")
                    ) {
                        Icon(Icons.Filled.Chat, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isSi) "මැසෙජ්" else "Message", color = KandyanGoldBright)
                    }
                }
                if (isOwner) {
                    OutlinedButton(
                        onClick = onEditProvider,
                        border = BorderStroke(1.dp, KandyanGold),
                        modifier = Modifier.height(48.dp).testTag("edit_sound_provider_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isSi) "සංස්කරණය" else "Edit", color = KandyanGoldBright)
                    }
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("delete_sound_provider_button")
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = CeremonialCrimson)
                    }
                }
            }

            // Pricing Cards (Daily Rate & Transport Fee)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PricingHighlightBox(
                    icon = Icons.Filled.Payments,
                    label = if (isSi) "දිනක අය කිරීම" else "Daily Rate",
                    value = provider.dailyRate.ifBlank { if (isSi) "සාකච්ඡා කළ හැක" else "Negotiable" },
                    modifier = Modifier.weight(1f)
                )
                PricingHighlightBox(
                    icon = Icons.Filled.LocalShipping,
                    label = if (isSi) "ට්‍රාන්ස්පෝට් මුදල" else "Transport Fee",
                    value = provider.transportFee.ifBlank { if (isSi) "දුර අනුව" else "By distance" },
                    modifier = Modifier.weight(1f)
                )
            }

            // Equipment Types
            if (provider.equipmentTypes.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isSi) "උපාංග වර්ග (Equipment Types)" else "Equipment Types",
                        style = MaterialTheme.typography.titleMedium,
                        color = KandyanGoldBright
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        provider.equipmentTypes.forEach { eq ->
                            Surface(
                                color = KandyanGoldSubtle.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = eq,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = KandyanGoldBright,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Equipment Details
            if (provider.equipmentDetails.isNotBlank()) {
                Surface(
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, HairlineGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isSi) "උපාංග විස්තර" else "Equipment Details",
                            style = MaterialTheme.typography.titleSmall,
                            color = KandyanGoldBright
                        )
                        Text(
                            text = provider.equipmentDetails,
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryInk
                        )
                    }
                }
            }

            SocialLinksSection(
                whatsappLink = provider.whatsappLink,
                youtubeLink = provider.youtubeLink,
                tiktokLink = provider.tiktokLink,
                facebookLink = provider.facebookLink
            )

            KandyanFiligreeDivider()

            // Equipment Photos Gallery
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isSi) "උපාංග ඡායාරූප (Equipment Gallery)" else "Equipment Photos",
                    style = MaterialTheme.typography.titleMedium,
                    color = KandyanGoldBright,
                    modifier = Modifier.weight(1f)
                )
                if (isOwner) {
                    OutlinedButton(
                        onClick = { showAddPhotoDialog = true },
                        border = BorderStroke(1.dp, KandyanGold),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("add_sound_photo_button")
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isSi) "ඡායාරූප එක් කරන්න" else "Add Photo", color = KandyanGoldBright, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            if (photos.isEmpty()) {
                Surface(
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, HairlineGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isSi) "තවමත් උපාංග ඡායාරූප එක් කර නොමැත." else "No equipment photos uploaded yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSandInk,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(photos, key = { it.id }) { photo ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                            border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .width(154.dp)
                                .clickable { viewerPhoto = photo }
                        ) {
                            Box {
                                Column {
                                    CulturalMediaImage(
                                        imageSource = photo.photoUrl,
                                        fallbackRes = R.drawable.img_jahuta_stage_hero,
                                        contentDescription = photo.title,
                                        modifier = Modifier.fillMaxWidth().height(110.dp)
                                    )
                                    Text(
                                        text = photo.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = IvoryInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                                if (isOwner) {
                                    IconButton(
                                        onClick = { onDeleteEquipmentPhoto(photo.id) },
                                        modifier = Modifier.align(Alignment.TopEnd).size(30.dp)
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = CeremonialCrimson, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            KandyanFiligreeDivider()

            RatingAndCommentsSection(
                averageRating = provider.ratingAverage,
                ratingCount = provider.ratingCount.toInt(),
                reviews = reviews,
                currentUserId = currentUserId,
                onSubmitReview = onSubmitReview,
                testTagPrefix = "sound_provider_review"
            )
        }
    }

    if (showAddPhotoDialog) {
        AddSoundEquipmentPhotoDialog(
            onDismiss = { showAddPhotoDialog = false },
            onSubmit = { title, url ->
                onAddEquipmentPhoto(title, url)
                showAddPhotoDialog = false
            }
        )
    }

    viewerPhoto?.let { photo ->
        InAppMediaViewerDialog(
            title = photo.title,
            mediaUrl = photo.photoUrl,
            platform = MediaSourcePlatform.IMAGE,
            onDismiss = { viewerPhoto = null }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = ObsidianSurface,
            title = { Text(if (isSi) "සවුන්ඩ් ආයතනය මකන්නද?" else "Delete Sound Service?", color = KandyanGoldBright) },
            text = {
                Text(
                    if (isSi) "මෙම සවුන්ඩ් ආයතන පිටුව ස්ථිරවම ඉවත් වනු ඇත." else "This sound service page will be permanently removed.",
                    color = IvoryInk
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteProvider()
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
}

@Composable
private fun PricingHighlightBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ObsidianCard,
        border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(icon, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(16.dp))
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = WarmSandInk)
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = KandyanGoldBright,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AddSoundEquipmentPhotoDialog(
    onDismiss: () -> Unit,
    onSubmit: (title: String, photoUrl: String) -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    var title by remember { mutableStateOf("") }
    var photoUrl by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            compressPickedImageToHdDataUri(context, uri, maxDimPx = 1280, maxChars = 650_000)?.let {
                photoUrl = it
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = {
            Text(if (isSi) "උපාංග ඡායාරූපයක් එක් කරන්න" else "Add Equipment Photo", color = KandyanGoldBright)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    border = BorderStroke(1.dp, KandyanGold),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = KandyanGoldBright, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isSi) "HD ඡායාරූපයක් තෝරන්න" else "Pick HD Photo", color = KandyanGoldBright)
                }
                if (photoUrl.isNotBlank()) {
                    CulturalMediaImage(
                        imageSource = photoUrl,
                        fallbackRes = R.drawable.img_jahuta_stage_hero,
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(10.dp))
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 100) title = it },
                    label = { Text(if (isSi) "උපාංගයේ නම *" else "Equipment Title *") },
                    singleLine = true,
                    colors = soundFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (photoUrl.isNotBlank()) {
                        onSubmit(title.trim().ifEmpty { "Sound Equipment" }, photoUrl)
                    }
                },
                enabled = photoUrl.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = KandyanGold, contentColor = ObsidianBlack)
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateEditSoundProviderSheet(
    existingProvider: CloudSoundProvider?,
    onDismiss: () -> Unit,
    onSave: (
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
        facebookLink: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    var companyName by remember { mutableStateOf(existingProvider?.companyName ?: "") }
    var province by remember { mutableStateOf(existingProvider?.province ?: "") }
    var bannerPhoto by remember { mutableStateOf(existingProvider?.bannerPhoto ?: "") }
    var selectedTypes by remember { mutableStateOf(existingProvider?.equipmentTypes?.toSet() ?: setOf("Line Array", "Wireless Mics")) }
    var customEquipmentType by remember { mutableStateOf("") }
    var equipmentDetails by remember { mutableStateOf(existingProvider?.equipmentDetails ?: "") }
    var transportFee by remember { mutableStateOf(existingProvider?.transportFee ?: "") }
    var dailyRate by remember { mutableStateOf(existingProvider?.dailyRate ?: "") }
    var contactPhone by remember { mutableStateOf(existingProvider?.contactPhone ?: "") }
    var whatsappLink by remember { mutableStateOf(existingProvider?.whatsappLink ?: "") }
    var youtubeLink by remember { mutableStateOf(existingProvider?.youtubeLink ?: "") }
    var tiktokLink by remember { mutableStateOf(existingProvider?.tiktokLink ?: "") }
    var facebookLink by remember { mutableStateOf(existingProvider?.facebookLink ?: "") }

    val bannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            compressPickedImageToHdDataUri(context, uri, maxDimPx = 1080, maxChars = 550_000)?.let {
                bannerPhoto = it
            }
        }
    }

    val isValid = companyName.trim().isNotEmpty() && province.trim().isNotEmpty() && contactPhone.trim().isNotEmpty()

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
                text = if (existingProvider == null) {
                    if (isSi) "ඔබේ සවුන්ඩ් ආයතන පිටුව සාදන්න" else "Create Sound Service Page"
                } else {
                    if (isSi) "සවුන්ඩ් ආයතනය සංස්කරණය කරන්න" else "Edit Sound Service Page"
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
                    .clickable { bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                    .testTag("pick_sound_banner_photo")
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
                            text = if (isSi) "සවුන්ඩ් ආයතනයේ ඡායාරූපය එක් කරන්න" else "Upload Sound Setup Photo",
                            style = MaterialTheme.typography.titleSmall,
                            color = KandyanGoldBright
                        )
                        Text(
                            text = if (isSi) "ගැලරියෙන් HD ඡායාරූපයක් තෝරන්න" else "Tap to choose HD photo",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandInk
                        )
                    }
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = KandyanGoldBright)
                }
            }

            OutlinedTextField(
                value = companyName,
                onValueChange = { if (it.length <= 100) companyName = it },
                label = { Text(if (isSi) "සවුන්ඩ් ආයතනයේ නම *" else "Sound Company Name *") },
                singleLine = true,
                colors = soundFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_sound_company_name")
            )
            OutlinedTextField(
                value = province,
                onValueChange = { if (it.length <= 80) province = it },
                label = { Text(if (isSi) "පළාත / දිස්ත්‍රික්කය *" else "Province / District *") },
                singleLine = true,
                colors = soundFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_sound_province")
            )
            OutlinedTextField(
                value = contactPhone,
                onValueChange = { if (it.length <= 30) contactPhone = it },
                label = { Text(if (isSi) "දුරකථන අංකය (Contact Number) *" else "Contact Phone *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                colors = soundFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_sound_phone")
            )

            Text(
                text = if (isSi) "උපාංග වර්ග තෝරන්න" else "Select Equipment Types",
                style = MaterialTheme.typography.labelLarge,
                color = KandyanGoldBright
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (DefaultEquipmentTypeOptions + selectedTypes).distinct().forEach { type ->
                    CulturalFilterChip(
                        label = type,
                        selected = type in selectedTypes,
                        onClick = {
                            selectedTypes = if (type in selectedTypes) selectedTypes - type else selectedTypes + type
                        },
                        testTag = "eq_type_${type.lowercase().replace(" ", "_")}"
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customEquipmentType,
                    onValueChange = { if (it.length <= 40) customEquipmentType = it },
                    label = { Text(if (isSi) "වෙනත් උපාංග වර්ගයක්" else "Add Custom Equipment Type") },
                    singleLine = true,
                    colors = soundFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = {
                        val clean = customEquipmentType.trim()
                        if (clean.isNotEmpty()) {
                            selectedTypes = selectedTypes + clean
                            customEquipmentType = ""
                        }
                    },
                    border = BorderStroke(1.dp, KandyanGold),
                    modifier = Modifier.height(52.dp)
                ) {
                    Text(if (isSi) "එක් කරන්න" else "Add", color = KandyanGoldBright)
                }
            }

            OutlinedTextField(
                value = equipmentDetails,
                onValueChange = { if (it.length <= 600) equipmentDetails = it },
                label = { Text(if (isSi) "උපාංග වල විස්තර (Speakers, Amps, Lights...)" else "Equipment Details") },
                minLines = 2,
                maxLines = 4,
                colors = soundFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_sound_details")
            )
            OutlinedTextField(
                value = dailyRate,
                onValueChange = { if (it.length <= 80) dailyRate = it },
                label = { Text(if (isSi) "දිනක අය කිරීම (උදා: රු. 45,000)" else "Daily Rate (e.g. LKR 45,000)") },
                singleLine = true,
                colors = soundFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_sound_daily_rate")
            )
            OutlinedTextField(
                value = transportFee,
                onValueChange = { if (it.length <= 80) transportFee = it },
                label = { Text(if (isSi) "ට්‍රාන්ස්පෝට් මුදල (උදා: කි.මී. අනුව / රු. 10,000)" else "Transport Fee") },
                singleLine = true,
                colors = soundFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_sound_transport")
            )

            KandyanFiligreeDivider()
            OutlinedTextField(
                value = whatsappLink,
                onValueChange = { if (it.length <= 300) whatsappLink = it },
                label = { Text("WhatsApp Link / Number") },
                singleLine = true,
                colors = soundFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = youtubeLink,
                onValueChange = { if (it.length <= 300) youtubeLink = it },
                label = { Text("YouTube Link") },
                singleLine = true,
                colors = soundFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = tiktokLink,
                onValueChange = { if (it.length <= 300) tiktokLink = it },
                label = { Text("TikTok Link") },
                singleLine = true,
                colors = soundFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = facebookLink,
                onValueChange = { if (it.length <= 300) facebookLink = it },
                label = { Text("Facebook Link") },
                singleLine = true,
                colors = soundFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onSave(
                        companyName.trim(),
                        province.trim(),
                        bannerPhoto.takeIf { it.isNotBlank() },
                        selectedTypes.toList(),
                        equipmentDetails.trim(),
                        transportFee.trim(),
                        dailyRate.trim(),
                        contactPhone.trim(),
                        whatsappLink.trim().takeIf { it.isNotEmpty() },
                        youtubeLink.trim().takeIf { it.isNotEmpty() },
                        tiktokLink.trim().takeIf { it.isNotEmpty() },
                        facebookLink.trim().takeIf { it.isNotEmpty() }
                    )
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(containerColor = KandyanGold, contentColor = ObsidianBlack),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_sound_provider_button")
            ) {
                Icon(Icons.Filled.GraphicEq, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isSi) "සවුන්ඩ් ආයතන පිටුව සුරකින්න" else "Save Sound Service Page",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}
