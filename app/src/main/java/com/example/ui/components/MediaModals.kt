package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalJahutaStrings
import com.example.media.AudioPlayerState
import com.example.model.DramaPerformance
import com.example.ui.theme.CeremonialCrimson
import com.example.ui.theme.CeremonialCrimsonBright
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.KandyanGold
import com.example.ui.theme.KandyanGoldBright
import com.example.ui.theme.KandyanGoldSubtle
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.WarmSandInk
import kotlinx.coroutines.delay

@Composable
fun MiniAudioPlayerBar(
    audioState: AudioPlayerState,
    onTogglePlayPause: () -> Unit,
    onOpenFullPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val song = audioState.currentSong ?: return
    val lang = LocalAppLanguage.current
    val strings = LocalJahutaStrings.current

    Surface(
        color = ObsidianElevated,
        border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable(onClick = onOpenFullPlayer)
            .testTag("mini_audio_player")
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = song.artworkRes),
                    contentDescription = song.title.get(lang),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title.get(lang),
                        style = MaterialTheme.typography.titleSmall,
                        color = KandyanGoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song.artistName.get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSandInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier.testTag("mini_player_play_pause")
                ) {
                    Icon(
                        imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (audioState.isPlaying) strings.pausePreview else strings.playPreview,
                        tint = KandyanGoldBright
                    )
                }
            }
            LinearProgressIndicator(
                progress = { audioState.progressFraction },
                color = KandyanGold,
                trackColor = ObsidianCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullAudioPlayerSheet(
    audioState: AudioPlayerState,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeek: (Int) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onDismiss: () -> Unit
) {
    val song = audioState.currentSong ?: return
    val lang = LocalAppLanguage.current
    val strings = LocalJahutaStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val pulseTransition = rememberInfiniteTransition(label = "dholki_pulse")
    val barScale by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "waveform"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = IvoryInk
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = strings.nowPlaying,
                style = MaterialTheme.typography.labelLarge,
                color = KandyanGold
            )
            Spacer(Modifier.height(14.dp))

            Image(
                painter = painterResource(id = song.artworkRes),
                contentDescription = song.title.get(lang),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(22.dp))
            )

            Spacer(Modifier.height(14.dp))

            // Animated Dholki & harmonium rhythmic waveform bars
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(26.dp)
            ) {
                val multipliers = listOf(0.5f, 0.9f, 0.65f, 1.0f, 0.75f, 0.95f, 0.55f, 0.85f)
                multipliers.forEachIndexed { idx, base ->
                    val h = if (audioState.isPlaying) {
                        val offset = if (idx % 2 == 0) barScale else (1.3f - barScale)
                        (18.dp * (base * offset).coerceIn(0.25f, 1f))
                    } else 6.dp
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .height(h)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (idx % 3 == 0) CeremonialCrimsonBright else KandyanGold)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title.get(lang),
                        style = MaterialTheme.typography.headlineMedium,
                        color = KandyanGoldBright
                    )
                    Text(
                        text = song.artistName.get(lang),
                        style = MaterialTheme.typography.bodyLarge,
                        color = WarmSandInk
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("full_player_favorite")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = strings.favoriteSongs,
                        tint = if (isFavorite) CeremonialCrimsonBright else KandyanGold
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Slider(
                value = audioState.positionSeconds.toFloat(),
                onValueChange = { onSeek(it.toInt()) },
                valueRange = 0f..song.durationSeconds.toFloat().coerceAtLeast(1f),
                colors = SliderDefaults.colors(
                    thumbColor = KandyanGoldBright,
                    activeTrackColor = KandyanGold,
                    inactiveTrackColor = ObsidianElevated
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "%d:%02d".format(audioState.positionSeconds / 60, audioState.positionSeconds % 60),
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmSandInk
                )
                Text(
                    text = song.durationFormatted(),
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmSandInk
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier.testTag("player_previous_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipPrevious,
                        contentDescription = "Previous",
                        tint = IvoryInk,
                        modifier = Modifier.size(34.dp)
                    )
                }
                FilledIconButton(
                    onClick = onTogglePlayPause,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = KandyanGold,
                        contentColor = ObsidianBlack
                    ),
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .testTag("player_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (audioState.isPlaying) strings.pausePreview else strings.playPreview,
                        modifier = Modifier.size(34.dp)
                    )
                }
                IconButton(
                    onClick = onNext,
                    modifier = Modifier.testTag("player_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "Next",
                        tint = IvoryInk,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Surface(
                color = ObsidianCard,
                border = BorderStroke(1.dp, HairlineGold),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${strings.rhythmTempo} • ${song.tempoBpm} BPM",
                        style = MaterialTheme.typography.labelMedium,
                        color = KandyanGold
                    )
                    Text(
                        text = song.instruments.get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryInk
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.lyricsExcerpt,
                        style = MaterialTheme.typography.labelMedium,
                        color = KandyanGold
                    )
                    Text(
                        text = "“${song.lyricsExcerpt.get(lang)}”",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSandInk
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DramaStagePlayerSheet(
    drama: DramaPerformance,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onDismiss: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val strings = LocalJahutaStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isPlayingStage by remember { mutableStateOf(true) }
    var selectedChapterIdx by remember { mutableIntStateOf(0) }
    var elapsedSec by remember { mutableIntStateOf(12) }

    LaunchedEffect(isPlayingStage, drama.id) {
        while (isPlayingStage) {
            delay(1000L)
            elapsedSec++
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = IvoryInk
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.TheaterComedy,
                        contentDescription = null,
                        tint = KandyanGoldBright
                    )
                    Text(
                        text = drama.format.label.get(lang),
                        style = MaterialTheme.typography.labelLarge,
                        color = KandyanGold
                    )
                }
                Row {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = strings.savedDramas,
                            tint = if (isFavorite) CeremonialCrimsonBright else KandyanGold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = strings.close,
                            tint = IvoryInk
                        )
                    }
                }
            }

            // Interactive Theatrical Stage Frame
            Surface(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, KandyanGold),
                color = ObsidianBlack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                ) {
                    Image(
                        painter = painterResource(id = drama.posterRes),
                        contentDescription = drama.title.get(lang),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ObsidianBlack.copy(alpha = 0.2f),
                                        ObsidianBlack.copy(alpha = 0.85f)
                                    )
                                )
                            )
                    )
                    FilledIconButton(
                        onClick = { isPlayingStage = !isPlayingStage },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = KandyanGold.copy(alpha = 0.92f),
                            contentColor = ObsidianBlack
                        ),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(56.dp)
                            .testTag("drama_stage_play_pause")
                    ) {
                        Icon(
                            imageVector = if (isPlayingStage) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlayingStage) strings.pausePreview else strings.watchStage,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val activeChapter = drama.chapters.getOrNull(selectedChapterIdx)
                        Text(
                            text = activeChapter?.title?.get(lang) ?: drama.title.get(lang),
                            style = MaterialTheme.typography.labelLarge,
                            color = KandyanGoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "%02d:%02d / %s".format(elapsedSec / 60, elapsedSec % 60, drama.durationLabel),
                            style = MaterialTheme.typography.labelSmall,
                            color = IvoryInk
                        )
                    }
                }
            }

            Text(
                text = drama.title.get(lang),
                style = MaterialTheme.typography.headlineMedium,
                color = KandyanGoldBright
            )
            Text(
                text = "${drama.groupName.get(lang)} • ${drama.category.label.get(lang)}",
                style = MaterialTheme.typography.labelLarge,
                color = CeremonialCrimsonBright
            )
            Text(
                text = drama.synopsis.get(lang),
                style = MaterialTheme.typography.bodyMedium,
                color = WarmSandInk
            )

            Surface(
                color = ObsidianCard,
                border = BorderStroke(1.dp, HairlineGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = strings.castAndTroupe,
                        style = MaterialTheme.typography.labelMedium,
                        color = KandyanGold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = drama.castHighlight.get(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryInk
                    )
                }
            }

            Text(
                text = strings.stageChapters,
                style = MaterialTheme.typography.titleMedium,
                color = KandyanGoldBright
            )

            drama.chapters.forEachIndexed { index, chapter ->
                val active = index == selectedChapterIdx
                Surface(
                    color = if (active) KandyanGoldSubtle else ObsidianCard,
                    border = BorderStroke(1.dp, if (active) KandyanGold else HairlineGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedChapterIdx = index
                            elapsedSec = index * 45
                            isPlayingStage = true
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = chapter.title.get(lang),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (active) KandyanGoldBright else IvoryInk
                            )
                            Text(
                                text = chapter.description.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmSandInk
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = chapter.timestampLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = KandyanGold
                        )
                    }
                }
            }
        }
    }
}
