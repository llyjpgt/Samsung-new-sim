package com.riteldevelopment.carriertestoverride.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.riteldevelopment.carriertestoverride.ui.QuickPick
import com.riteldevelopment.carriertestoverride.ui.RegionPreset
import com.riteldevelopment.carriertestoverride.ui.theme.LocalApplePalette

/**
 * One-tap region shortcuts styled after DESIGN-apple `configurator-option-chip`:
 * white full-pill chips with 1dp hairline borders that upgrade to a 2dp Focus Blue (#0071E3) border
 * on selection and respond with the system-wide scale(0.95) active micro-interaction.
 */
@Composable
fun QuickPickRow(
    quickPicks: List<QuickPick>,
    selectedId: String?,
    enabled: Boolean,
    onSelect: (RegionPreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (quickPicks.isEmpty()) return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        quickPicks.chunked(QuickPicksPerRow).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { pick ->
                    QuickPickChip(
                        preset = pick.preset,
                        selected = pick.preset.id == selectedId,
                        enabled = enabled,
                        onSelect = { onSelect(pick.preset) },
                        modifier = Modifier.weight(1f),
                    )
                }
                val remainder = QuickPicksPerRow - row.size
                repeat(remainder) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun QuickPickChip(
    preset: RegionPreset,
    selected: Boolean,
    enabled: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalApplePalette.current
    val interaction = remember { MutableInteractionSource() }
    val borderColor by animateColorAsState(
        targetValue = if (selected) palette.primaryFocus else palette.hairline,
        animationSpec = AppleColorMotion,
        label = "chipBorderColor",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 2.dp else 1.dp,
        animationSpec = AppleDpMotion,
        label = "chipBorderWidth",
    )
    val contentColor = when {
        !enabled -> palette.inkMuted.copy(alpha = 0.5f)
        selected -> palette.ink
        else -> palette.inkSecondary
    }

    Row(
        modifier = modifier
            .heightIn(min = 44.dp)
            .applePressScale(interaction, enabled)
            .clip(CircleShape)
            .background(palette.cardBackground)
            .border(borderWidth, borderColor, CircleShape)
            .toggleable(
                value = selected,
                enabled = enabled,
                role = Role.RadioButton,
                interactionSource = interaction,
                indication = null,
                onValueChange = { onSelect() },
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            text = preset.flag,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = preset.carrier,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private const val QuickPicksPerRow = 3
