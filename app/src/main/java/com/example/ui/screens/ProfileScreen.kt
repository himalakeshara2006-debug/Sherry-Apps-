package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalJahutaStrings
import com.example.model.CloudArtistProfile
import com.example.model.CloudDramaGroup
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.CulturalEmptyState
import com.example.ui.components.CulturalErrorBanner
import com.example.ui.components.CulturalFilterChip
import com.example.ui.components.CulturalMediaImage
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

@Composable
fun ProfileScreen(
    userEmail: String?,
    profileState: UiState<UserProfile?>,
    cloudDramaGroups: List<CloudDramaGroup>,
    cloudArtists: List<CloudArtistProfile>,
    onUpdateProfile: (String, UserRole, String) -> Unit,
    onNavigateGroups: () -> Unit,
    onNavigateArtists: () -> Unit,
    onNavigateCommunity: () -> Unit,
    onNavigateSettings: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI
    val strings = LocalJahutaStrings.current
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Followed Groups, 1 = Followed Artists

    when (profileState) {
        is UiState.Loading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = KandyanGold)
            }
        }
        is UiState.Error -> {
            Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
                CulturalErrorBanner(message = profileState.message)
                Spacer(Modifier.height(16.dp))
                OutlinedButton(onClick = onSignOut, border = BorderStroke(1.dp, KandyanGold)) {
                    Text(strings.signOut, color = KandyanGoldBright)
                }
            }
        }
        is UiState.Success -> {
            val profile = profileState.data
            val followedGroups = remember(profile?.followedGroupIds, cloudDramaGroups) {
                val ids = profile?.followedGroupIds.orEmpty().toSet()
                cloudDramaGroups.filter { it.id in ids }
            }
            val followedArtists = remember(profile?.followedArtistIds, cloudArtists) {
                val ids = profile?.followedArtistIds.orEmpty().toSet()
                cloudArtists.filter { it.id in ids }
            }

            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                        border = BorderStroke(1.dp, HairlineGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    border = BorderStroke(2.dp, KandyanGold),
                                    color = ObsidianSurface,
                                    modifier = Modifier.size(72.dp)
                                ) {
                                    if (!profile?.photoUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = profile?.photoUrl,
                                            contentDescription = profile?.displayName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_jahuta_emblem),
                                            contentDescription = profile?.displayName ?: "Profile",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = profile?.displayName ?: "Jahuta Patron",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = KandyanGoldBright
                                    )
                                    Surface(
                                        color = CeremonialCrimson.copy(alpha = 0.28f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = (profile?.roleEnum() ?: UserRole.AUDIENCE).label.get(lang),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = IvoryInk,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    if (!userEmail.isNullOrBlank()) {
                                        Text(
                                            text = userEmail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = WarmSandInk
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.VerifiedUser,
                                                contentDescription = null,
                                                tint = KandyanGold,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = if (lang == AppLanguage.SI) {
                                                    "ස්වයංක්‍රීය පිවිසුම සුරැකිව ඇත"
                                                } else {
                                                    "Auto-login saved"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = KandyanGold
                                            )
                                        }
                                    }
                                }
                            }

                            if (!profile?.bio.isNullOrBlank()) {
                                Text(
                                    text = profile?.bio.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = IvoryInk
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { showEditDialog = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = KandyanGold,
                                        contentColor = ObsidianBlack
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("edit_profile_button")
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.editProfile)
                                }
                                OutlinedButton(
                                    onClick = onSignOut,
                                    border = BorderStroke(1.dp, CeremonialCrimson),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = IvoryInk),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("sign_out_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.signOut)
                                }
                            }
                        }
                    }
                }

                // Quick links to Community & Settings
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = ObsidianCard,
                            border = BorderStroke(1.dp, HairlineGold),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onNavigateCommunity)
                                .testTag("profile_open_community")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.Forum, contentDescription = strings.navCommunity, tint = KandyanGoldBright)
                                Text(strings.navCommunity, style = MaterialTheme.typography.labelLarge, color = IvoryInk)
                            }
                        }
                        Surface(
                            color = ObsidianCard,
                            border = BorderStroke(1.dp, HairlineGold),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onNavigateSettings)
                                .testTag("profile_open_settings")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.Settings, contentDescription = strings.navSettings, tint = KandyanGoldBright)
                                Text(strings.navSettings, style = MaterialTheme.typography.labelLarge, color = IvoryInk)
                            }
                        }
                    }
                }

                // Followed Drama Groups & Artists switcher
                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = KandyanGoldSubtle,
                                activeContentColor = KandyanGoldBright,
                                inactiveContainerColor = ObsidianCard,
                                inactiveContentColor = WarmSandInk
                            ),
                            modifier = Modifier.testTag("profile_tab_groups")
                        ) {
                            Text("${strings.navDramaGroups} (${followedGroups.size})")
                        }
                        SegmentedButton(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = KandyanGoldSubtle,
                                activeContentColor = KandyanGoldBright,
                                inactiveContainerColor = ObsidianCard,
                                inactiveContentColor = WarmSandInk
                            ),
                            modifier = Modifier.testTag("profile_tab_artists")
                        ) {
                            Text("${strings.navArtists} (${followedArtists.size})")
                        }
                    }
                }

                if (selectedTab == 0) {
                    if (followedGroups.isEmpty()) {
                        item {
                            CulturalEmptyState(
                                icon = Icons.Filled.Groups,
                                title = strings.navDramaGroups,
                                subtitle = if (isSi) {
                                    "ඔබ අනුගමනය කරන නාට්‍ය කණ්ඩායම් මෙහි දිස්වේ."
                                } else {
                                    "Follow any drama group to see it saved here and get show-day alerts."
                                }
                            )
                        }
                    } else {
                        items(followedGroups, key = { it.id }) { group ->
                            Surface(
                                color = ObsidianCard,
                                border = BorderStroke(1.dp, HairlineGold),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onNavigateGroups)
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
                                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(group.groupName, style = MaterialTheme.typography.titleSmall, color = IvoryInk)
                                        Text(group.province, style = MaterialTheme.typography.bodySmall, color = WarmSandInk)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (followedArtists.isEmpty()) {
                        item {
                            CulturalEmptyState(
                                icon = Icons.Filled.Person,
                                title = strings.navArtists,
                                subtitle = if (isSi) {
                                    "ඔබ අනුගමනය කරන කලා ශිල්පීන් මෙහි දිස්වේ."
                                } else {
                                    "Follow any artist to keep quick access to their profile here."
                                }
                            )
                        }
                    } else {
                        items(followedArtists, key = { it.id }) { artist ->
                            Surface(
                                color = ObsidianCard,
                                border = BorderStroke(1.dp, HairlineGold),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onNavigateArtists)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CulturalMediaImage(
                                        imageSource = artist.photoUrl,
                                        fallbackRes = R.drawable.img_jahuta_drama_scene,
                                        contentDescription = artist.name,
                                        modifier = Modifier.size(44.dp).clip(CircleShape)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(artist.name, style = MaterialTheme.typography.titleSmall, color = IvoryInk)
                                        Text(
                                            artist.roleTitle.ifBlank { artist.artistTypeEnum().label.get(lang) },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = WarmSandInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showEditDialog) {
                EditProfileDialog(
                    initialName = profile?.displayName ?: "",
                    initialRole = profile?.roleEnum() ?: UserRole.AUDIENCE,
                    initialBio = profile?.bio ?: "",
                    onDismiss = { showEditDialog = false },
                    onSave = { name, role, bio ->
                        onUpdateProfile(name, role, bio)
                        showEditDialog = false
                    }
                )
            }
        }
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialRole: UserRole,
    initialBio: String,
    onDismiss: () -> Unit,
    onSave: (String, UserRole, String) -> Unit
) {
    val lang = LocalAppLanguage.current
    val strings = LocalJahutaStrings.current
    var name by remember { mutableStateOf(initialName) }
    var role by remember { mutableStateOf(initialRole) }
    var bio by remember { mutableStateOf(initialBio) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        titleContentColor = KandyanGoldBright,
        textContentColor = IvoryInk,
        title = { Text(strings.editProfile, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 60) name = it },
                    singleLine = true,
                    label = { Text(strings.displayNameLabel) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KandyanGold,
                        unfocusedBorderColor = HairlineGold,
                        focusedTextColor = IvoryInk,
                        unfocusedTextColor = IvoryInk
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input")
                )
                Text(strings.roleLabel, style = MaterialTheme.typography.labelMedium, color = KandyanGold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(UserRole.entries) { r ->
                        CulturalFilterChip(
                            label = r.label.get(lang),
                            selected = role == r,
                            onClick = { role = r },
                            testTag = "edit_role_${r.name.lowercase()}"
                        )
                    }
                }
                OutlinedTextField(
                    value = bio,
                    onValueChange = { if (it.length <= 240) bio = it },
                    minLines = 2,
                    maxLines = 4,
                    label = { Text(strings.bioLabel) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KandyanGold,
                        unfocusedBorderColor = HairlineGold,
                        focusedTextColor = IvoryInk,
                        unfocusedTextColor = IvoryInk
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("edit_profile_bio_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.trim().isNotEmpty()) onSave(name.trim(), role, bio.trim()) },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KandyanGold,
                    contentColor = ObsidianBlack
                ),
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text(strings.saveChanges)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = WarmSandInk)
            }
        }
    )
}
