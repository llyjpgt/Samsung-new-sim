package com.riteldevelopment.carriertestoverride.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.riteldevelopment.carriertestoverride.R
import com.riteldevelopment.carriertestoverride.data.SimInfo
import com.riteldevelopment.carriertestoverride.data.flagEmoji
import com.riteldevelopment.carriertestoverride.ui.theme.AppleTokens
import com.riteldevelopment.carriertestoverride.ui.theme.LocalApplePalette
import com.riteldevelopment.carriertestoverride.ui.theme.TabularFigures
import java.util.Locale

/**
 * Hardware-slot SIM selector modeled after DESIGN-apple `store-utility-card` tiles:
 * clean 18dp cards, 1dp hairline resting, upgrading to 2dp Focus Blue (#0071E3) when selected.
 */
@Composable
fun SimSelector(
    sims: List<SimInfo>,
    slotCount: Int,
    selectedSubId: Int,
    scanError: String?,
    enabled: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalApplePalette.current
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        var lastScanError by remember { mutableStateOf<String?>(null) }
        if (scanError != null) lastScanError = scanError
        AnimatedVisibility(
            visible = scanError != null,
            enter = fadeIn(animationSpec = AppleMotionFast) + expandVertically(),
            exit = fadeOut(animationSpec = AppleMotionFast) + shrinkVertically(),
        ) {
            Column {
                ScanErrorBlock(message = lastScanError.orEmpty())
                Spacer(Modifier.height(10.dp))
            }
        }

        if (sims.isEmpty() && scanError != null) return@Column

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            for (slot in 0 until slotCount.coerceAtLeast(1)) {
                val sim = sims.firstOrNull { it.slotIndex == slot }
                val slotModifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                if (sim == null) {
                    EmptySlotCard(slotIndex = slot, modifier = slotModifier)
                } else {
                    SimCard(
                        sim = sim,
                        selected = sim.subId == selectedSubId,
                        enabled = enabled,
                        onSelect = { onSelect(sim.subId) },
                        modifier = slotModifier,
                    )
                }
            }
        }

        if (sims.isEmpty() && scanError == null) {
            Column {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.no_subscription),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkMuted,
                )
            }
        }

        val selected = sims.firstOrNull { it.subId == selectedSubId }
        val dataSim = sims.firstOrNull { it.isDefaultData }
        val mismatched = selected != null && dataSim != null && selected.subId != dataSim.subId

        var wording by remember { mutableStateOf<Pair<Int, Int>?>(null) }
        if (mismatched) wording = dataSim.slotIndex to selected.slotIndex

        AnimatedVisibility(
            visible = mismatched,
            enter = fadeIn(animationSpec = AppleMotionFast) + expandVertically(),
            exit = fadeOut(animationSpec = AppleMotionFast) + shrinkVertically(),
        ) {
            wording?.let { (dataSlot, selectedSlot) ->
                Text(
                    modifier = Modifier.padding(top = 10.dp),
                    text = stringResource(
                        R.string.not_data_sim,
                        stringResource(R.string.sim_number, dataSlot + 1),
                        stringResource(R.string.sim_number, selectedSlot + 1),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

private val CardCorner: Dp = AppleTokens.RadiusLg
private val CardPadding: Dp = 16.dp

@Composable
private fun SimCard(
    sim: SimInfo,
    selected: Boolean,
    enabled: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalApplePalette.current
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val borderColor by animateColorAsState(
        targetValue = if (selected) palette.primaryFocus else palette.hairline,
        animationSpec = AppleColorMotion,
        label = "simCardBorderColor",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 2.dp else 1.dp,
        animationSpec = AppleDpMotion,
        label = "simCardBorderWidth",
    )
    val cardColor = palette.cardBackground
    val cardShape = RoundedCornerShape(CardCorner)
    val dataBadgeBg = if (palette.isDark) AppleTokens.SurfaceTile2 else AppleTokens.CanvasParchment
    val dataBadgeInk = if (palette.isDark) AppleTokens.BodyOnDark else AppleTokens.InkMuted80

    Column(
        modifier = modifier
            .applePressScale(interaction, enabled, pressedScale = 0.98f)
            .clip(cardShape)
            .background(cardColor)
            .border(borderWidth, borderColor, cardShape)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                interactionSource = interaction,
                indication = null,
                onClick = onSelect,
            )
            .padding(CardPadding),
    ) {
        Row(
            modifier = Modifier.heightIn(min = stateBadgeMinimumHeight()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MicroLabel(text = stringResource(R.string.sim_number, sim.slotIndex + 1))
            AppearingStateBadge(
                text = stringResource(R.string.badge_data),
                visible = sim.isDefaultData,
                activeColor = dataBadgeBg,
                onActiveColor = dataBadgeInk,
            )
            Spacer(Modifier.weight(1f))
            SelectionMark(selected = selected)
        }

        Spacer(Modifier.height(10.dp))
        val iso = sim.countryIso.uppercase(Locale.ROOT).ifBlank { Absent }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            flagEmoji(sim.countryIso).takeIf { it.isNotEmpty() }?.let { flag ->
                Text(
                    text = flag,
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
            Text(
                text = iso,
                style = MaterialTheme.typography.headlineSmall,
                color = palette.ink,
                maxLines = 1,
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = listOf(
                sim.operatorNumeric.ifBlank { Absent },
                sim.operatorName.ifBlank { Absent },
            ).joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium.merge(TabularFigures),
            color = palette.inkMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.sub_id, sim.subId),
                style = MaterialTheme.typography.labelSmall.merge(TabularFigures),
                color = palette.inkMuted,
                maxLines = 1,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = simStateLabel(sim.simState),
                style = MaterialTheme.typography.labelSmall,
                color = if (sim.isReady) palette.inkMuted else scheme.error,
                maxLines = 1,
            )
        }

        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            MicroLabel(text = stringResource(R.string.badge_set))
            StateBadge(text = stringResource(R.string.badge_identity), active = sim.flags.simIdentity)
            StateBadge(text = stringResource(R.string.badge_country), active = sim.flags.appCountry)
        }
    }
}

@Composable
private fun EmptySlotCard(
    slotIndex: Int,
    modifier: Modifier = Modifier,
) {
    val palette = LocalApplePalette.current
    val outline = palette.hairline
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(CardCorner))
            .background(palette.cardBackgroundAlt.copy(alpha = 0.55f))
            .drawBehind {
                val stroke = 1.dp.toPx()
                val radius = CornerRadius(CardCorner.toPx())
                drawRoundRect(
                    color = outline,
                    topLeft = Offset(stroke / 2f, stroke / 2f),
                    size = Size(size.width - stroke, size.height - stroke),
                    cornerRadius = radius,
                    style = Stroke(
                        width = stroke,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(5.dp.toPx(), 4.dp.toPx())
                        ),
                    ),
                )
            }
            .padding(CardPadding),
        verticalArrangement = Arrangement.Center,
    ) {
        MicroLabel(text = stringResource(R.string.sim_number, slotIndex + 1))
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.empty_slot),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.inkMuted,
        )
    }
}

@Composable
private fun SelectionMark(selected: Boolean, modifier: Modifier = Modifier) {
    val palette = LocalApplePalette.current
    val primary = palette.primary
    val onPrimary = Color.White
    val idle = palette.hairline
    val progress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = AppleMotionFast,
        label = "selectionMark",
    )
    Canvas(modifier = modifier.size(18.dp)) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val settled = progress.coerceIn(0f, 1f)

        if (settled < 1f) {
            val ring = radius * 0.16f
            drawCircle(
                color = idle.copy(alpha = idle.alpha * (1f - settled)),
                radius = radius - ring / 2f,
                center = center,
                style = Stroke(width = ring),
            )
        }
        if (settled > 0f) {
            drawCircle(color = primary, radius = radius * settled, center = center)
            val arm = radius * settled
            val tick = Path().apply {
                moveTo(center.x - arm * 0.44f, center.y + arm * 0.02f)
                lineTo(center.x - arm * 0.12f, center.y + arm * 0.34f)
                lineTo(center.x + arm * 0.46f, center.y - arm * 0.36f)
            }
            drawPath(
                path = tick,
                color = onPrimary.copy(alpha = onPrimary.alpha * settled),
                style = Stroke(
                    width = radius * 0.26f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }
    }
}

@Composable
private fun ScanErrorBlock(message: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(AppleTokens.RadiusLg))
            .background(MaterialTheme.colorScheme.errorContainer)
            .border(
                1.dp,
                MaterialTheme.colorScheme.error.copy(alpha = 0.25f),
                RoundedCornerShape(AppleTokens.RadiusLg),
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
        )
    }
}

private const val Absent = "—"

@Composable
private fun simStateLabel(state: Int): String = stringResource(
    SimInfo.simStateNameRes(state)
)
