package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.LocalJahutaStrings
import com.example.model.AppPreferences
import com.example.ui.components.KandyanFiligreeDivider
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.KandyanGold
import com.example.ui.theme.KandyanGoldBright
import com.example.ui.theme.KandyanGoldSubtle
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.SinhalaBodyFontFamily
import com.example.ui.theme.WarmSandInk

@Composable
fun SettingsScreen(
    preferences: AppPreferences,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleEventNotifications: (Boolean) -> Unit,
    onToggleCommunityNotifications: (Boolean) -> Unit,
    onTogglePublicProfile: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalJahutaStrings.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Language selector
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, HairlineGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Language, contentDescription = null, tint = KandyanGoldBright)
                        Text(strings.languageSettingTitle, style = MaterialTheme.typography.titleMedium, color = KandyanGoldBright)
                    }
                    Text(strings.languageSettingDesc, style = MaterialTheme.typography.bodySmall, color = WarmSandInk)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        AppLanguage.entries.forEachIndexed { idx, langOption ->
                            SegmentedButton(
                                selected = preferences.language == langOption,
                                onClick = { onSelectLanguage(langOption) },
                                shape = SegmentedButtonDefaults.itemShape(idx, AppLanguage.entries.size),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = KandyanGoldSubtle,
                                    activeContentColor = KandyanGoldBright,
                                    inactiveContainerColor = ObsidianBlack,
                                    inactiveContentColor = WarmSandInk
                                ),
                                modifier = Modifier.testTag("settings_lang_${langOption.code}")
                            ) {
                                Text(
                                    text = langOption.nativeLabel,
                                    style = if (langOption == AppLanguage.SI) {
                                        MaterialTheme.typography.labelLarge.copy(fontFamily = SinhalaBodyFontFamily)
                                    } else {
                                        MaterialTheme.typography.labelLarge
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Notifications
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, HairlineGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Notifications, contentDescription = null, tint = KandyanGoldBright)
                        Text(strings.notificationsTitle, style = MaterialTheme.typography.titleMedium, color = KandyanGoldBright)
                    }
                    SettingsToggleRow(
                        label = strings.eventAlertsLabel,
                        checked = preferences.eventNotificationsEnabled,
                        onCheckedChange = onToggleEventNotifications,
                        testTag = "toggle_event_alerts"
                    )
                    SettingsToggleRow(
                        label = strings.communityAlertsLabel,
                        checked = preferences.communityNotificationsEnabled,
                        onCheckedChange = onToggleCommunityNotifications,
                        testTag = "toggle_community_alerts"
                    )
                }
            }
        }

        // Privacy
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, HairlineGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = KandyanGoldBright)
                        Text(strings.privacyTitle, style = MaterialTheme.typography.titleMedium, color = KandyanGoldBright)
                    }
                    SettingsToggleRow(
                        label = strings.publicProfileLabel,
                        checked = preferences.publicProfileVisible,
                        onCheckedChange = onTogglePublicProfile,
                        testTag = "toggle_public_profile"
                    )
                }
            }
        }

        item { KandyanFiligreeDivider() }

        // About JAHUTA
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, HairlineGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = KandyanGoldBright)
                        Text(strings.aboutJahutaTitle, style = MaterialTheme.typography.titleMedium, color = KandyanGoldBright)
                    }
                    Text(
                        text = strings.aboutJahutaBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryInk
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = IvoryInk,
            modifier = Modifier.weight(1f).padding(end = 12.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBlack,
                checkedTrackColor = KandyanGold,
                uncheckedThumbColor = WarmSandInk,
                uncheckedTrackColor = ObsidianBlack
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
