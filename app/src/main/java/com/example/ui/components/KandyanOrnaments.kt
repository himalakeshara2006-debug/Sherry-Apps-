package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CeremonialCrimson
import com.example.ui.theme.CeremonialCrimsonContainer
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.KandyanGold
import com.example.ui.theme.KandyanGoldBright
import com.example.ui.theme.KandyanGoldMuted
import com.example.ui.theme.KandyanGoldSubtle
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.WarmSandInk

/**
 * Custom Kandyan lotus & Liya Vela filigree divider drawn directly on Canvas.
 */
@Composable
fun KandyanFiligreeDivider(
    modifier: Modifier = Modifier,
    accentColor: Color = KandyanGold
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
    ) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        val wingStart = midX - 24.dp.toPx()
        val wingEnd = midX + 24.dp.toPx()

        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, accentColor.copy(alpha = 0.7f)),
                startX = 0f,
                endX = wingStart
            ),
            start = Offset(0f, midY),
            end = Offset(wingStart, midY),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(accentColor.copy(alpha = 0.7f), Color.Transparent),
                startX = wingEnd,
                endX = size.width
            ),
            start = Offset(wingEnd, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round
        )

        val diamond = Path().apply {
            moveTo(midX, midY - 7.dp.toPx())
            lineTo(midX + 9.dp.toPx(), midY)
            lineTo(midX, midY + 7.dp.toPx())
            lineTo(midX - 9.dp.toPx(), midY)
            close()
        }
        drawPath(diamond, color = CeremonialCrimson)
        drawPath(diamond, color = accentColor, style = Stroke(width = 1.4.dp.toPx()))
        drawCircle(color = KandyanGoldBright, radius = 2.4.dp.toPx(), center = Offset(midX, midY))
        drawCircle(color = accentColor, radius = 2.dp.toPx(), center = Offset(midX - 15.dp.toPx(), midY))
        drawCircle(color = accentColor, radius = 2.dp.toPx(), center = Offset(midX + 15.dp.toPx(), midY))
    }
}

@Composable
fun JahutaSectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = KandyanGoldBright,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = KandyanGold
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = actionLabel,
                    tint = KandyanGold,
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .size(16.dp)
                )
            }
        }
    }
}

@Composable
fun CulturalSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = placeholder,
                tint = KandyanGold
            )
        },
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmSandInk
            )
        },
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = KandyanGold,
            unfocusedBorderColor = HairlineGold,
            focusedContainerColor = ObsidianCard,
            unfocusedContainerColor = ObsidianCard,
            focusedTextColor = IvoryInk,
            unfocusedTextColor = IvoryInk,
            cursorColor = KandyanGoldBright
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@Composable
fun CulturalFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val cinematicClick = rememberCinematicAction(onClick)
    FilterChip(
        selected = selected,
        onClick = cinematicClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = KandyanGoldSubtle,
            selectedLabelColor = KandyanGoldBright,
            containerColor = ObsidianCard,
            labelColor = WarmSandInk
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = HairlineGold,
            selectedBorderColor = KandyanGold
        ),
        modifier = modifier.testTag(testTag)
    )
}

@Composable
fun CulturalEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ObsidianCard,
        border = BorderStroke(1.dp, HairlineGold),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = KandyanGoldMuted,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = IvoryInk,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmSandInk,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CulturalErrorBanner(
    message: String,
    actionLabel: String? = null,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CeremonialCrimsonContainer,
        border = BorderStroke(1.dp, CeremonialCrimson),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = KandyanGoldBright
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = IvoryInk,
                modifier = Modifier.weight(1f)
            )
            if (actionLabel != null && onRetry != null) {
                TextButton(onClick = onRetry) {
                    Text(actionLabel, color = KandyanGoldBright)
                }
            }
        }
    }
}
