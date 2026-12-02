package com.example.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalJahutaStrings
import com.example.ui.theme.CeremonialCrimson
import com.example.ui.theme.CeremonialCrimsonContainer
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.KandyanGold
import com.example.ui.theme.KandyanGoldBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SinhalaBodyFontFamily
import com.example.ui.theme.WarmSandInk

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onToggleLanguage: () -> Unit,
    savedEmail: String? = null,
    savedName: String? = null,
    onClearSavedAccount: () -> Unit = {}
) {
    val strings = LocalJahutaStrings.current
    val language = LocalAppLanguage.current
    val isSi = language == AppLanguage.SI
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianBlack, ObsidianSurface, CeremonialCrimsonContainer.copy(alpha = 0.35f), ObsidianBlack)
                )
            )
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                FilledTonalButton(
                    onClick = onToggleLanguage,
                    modifier = Modifier.testTag("auth_language_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = strings.languageSettingTitle,
                        tint = KandyanGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = if (language == AppLanguage.EN) "සිංහල" else "English",
                        style = if (language == AppLanguage.EN) {
                            MaterialTheme.typography.labelLarge.copy(fontFamily = SinhalaBodyFontFamily)
                        } else {
                            MaterialTheme.typography.labelLarge
                        },
                        color = IvoryInk
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = ObsidianCard,
                    border = BorderStroke(2.dp, KandyanGold),
                    modifier = Modifier.size(104.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_jahuta_emblem),
                        contentDescription = strings.appName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = strings.appName,
                    style = MaterialTheme.typography.displayLarge,
                    color = KandyanGoldBright
                )
                Text(
                    text = strings.appSubtitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryInk,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.heritageTagline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmSandInk,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(24.dp))

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, HairlineGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(164.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_jahuta_stage_hero),
                                contentDescription = strings.welcomeHeroTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                ObsidianBlack.copy(alpha = 0.1f),
                                                ObsidianCard.copy(alpha = 0.92f)
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = CeremonialCrimson,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.MusicNote,
                                            contentDescription = null,
                                            tint = KandyanGoldBright,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Dholki & Geetha",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = IvoryInk
                                        )
                                    }
                                }
                                Surface(
                                    color = ObsidianBlack.copy(alpha = 0.8f),
                                    border = BorderStroke(1.dp, HairlineGold),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.TheaterComedy,
                                            contentDescription = null,
                                            tint = KandyanGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Wayamba Natya",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = IvoryInk
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = strings.signInTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = KandyanGoldBright
                            )
                            Text(
                                text = strings.signInSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmSandInk
                            )

                            if (!savedEmail.isNullOrBlank()) {
                                Surface(
                                    color = ObsidianSurface,
                                    border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.7f)),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("saved_account_card")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.VerifiedUser,
                                            contentDescription = null,
                                            tint = KandyanGoldBright,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isSi) "සුරකින ලද ගිණුම" else "Saved Account",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = KandyanGold
                                            )
                                            if (!savedName.isNullOrBlank()) {
                                                Text(
                                                    text = savedName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = IvoryInk
                                                )
                                            }
                                            Text(
                                                text = savedEmail,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = WarmSandInk
                                            )
                                        }
                                        TextButton(
                                            onClick = onClearSavedAccount,
                                            modifier = Modifier.testTag("clear_saved_account_button")
                                        ) {
                                            Text(
                                                text = if (isSi) "වෙනත්" else "Switch",
                                                color = KandyanGoldBright,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }
                            } else {
                                Surface(
                                    color = ObsidianSurface,
                                    border = BorderStroke(1.dp, HairlineGold),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.VerifiedUser,
                                            contentDescription = null,
                                            tint = KandyanGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isSi) {
                                                "එක වරක් ලොග් වූ පසු ඔබේ ඊමේල් ගිණුම ස්වයංක්‍රීයව සුරැකේ."
                                            } else {
                                                "Sign in once — your account stays saved automatically."
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = WarmSandInk
                                        )
                                    }
                                }
                            }

                            if (errorMessage != null) {
                                Surface(
                                    color = CeremonialCrimsonContainer,
                                    border = BorderStroke(1.dp, CeremonialCrimson),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = errorMessage.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = IvoryInk,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            GoogleSignInButton(
                                onAuthSuccess = {
                                    errorMessage = null
                                    onAuthSuccess()
                                },
                                onAuthError = { msg -> errorMessage = msg },
                                buttonLabelOverride = if (!savedEmail.isNullOrBlank()) {
                                    if (isSi) "සුරැකි ගිණුමෙන් පිවිසෙන්න" else "Continue with Google"
                                } else {
                                    null
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
