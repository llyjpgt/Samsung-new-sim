package com.riteldevelopment.carriertestoverride.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.riteldevelopment.carriertestoverride.R
import com.riteldevelopment.carriertestoverride.data.TargetApp
import com.riteldevelopment.carriertestoverride.data.WipeMode
import com.riteldevelopment.carriertestoverride.ui.theme.AppleTokens
import com.riteldevelopment.carriertestoverride.ui.theme.LocalApplePalette

/**
 * Target apps refresh panel in Apple's clean gallery/configurator style.
 *
 * Supports both light utility surfaces and dark full-bleed tiles (`onDarkSurface = true`), with
 * an Apple-style 3-segment control for Keep / Cache / Data and pill CTAs per app.
 */
@Composable
fun TargetAppsPanel(
    apps: List<TargetApp>,
    wipeMode: WipeMode,
    relaunch: Boolean,
    enabled: Boolean,
    onWipeModeChange: (WipeMode) -> Unit,
    onRelaunchChange: (Boolean) -> Unit,
    onRun: (TargetApp) -> Unit,
    onChoose: () -> Unit,
    modifier: Modifier = Modifier,
    onDarkSurface: Boolean = false,
) {
    val palette = LocalApplePalette.current
    val dark = onDarkSurface || palette.isDark
    var expanded by rememberSaveable { mutableStateOf(false) }
    val interactionSource = rememberCardInteractionSource()
    val duplicateLabels = remember(apps) { apps.groupingBy { it.label }.eachCount() }

    val cardBg = if (dark) AppleTokens.SurfaceCardDark else palette.cardBackground
    val cardBorder = if (dark) AppleTokens.HairlineDark else palette.hairline
    val titleInk = if (dark) AppleTokens.BodyOnDark else palette.ink
    val mutedInk = if (dark) AppleTokens.BodyMuted else palette.inkMuted
    val errorInk = if (dark) AppleTokens.ErrorDark else MaterialTheme.colorScheme.error
    val shape = RoundedCornerShape(AppleTokens.RadiusLg)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(cardBg)
            .border(1.dp, cardBorder, shape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .cardHeaderClick(interactionSource) { expanded = !expanded }
                .semantics(mergeDescendants = true) {}
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TargetAppIconStack(apps = apps, dark = dark)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.target_apps_heading),
                    style = MaterialTheme.typography.titleMedium,
                    color = titleInk,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (apps.isEmpty()) {
                        stringResource(R.string.target_apps_empty_summary)
                    } else {
                        pluralStringResource(
                            R.plurals.target_apps_selected_summary,
                            apps.size,
                            apps.size,
                        )
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = mutedInk,
                )
            }
            Spacer(Modifier.width(10.dp))
            DisclosureChevron(
                expanded = expanded,
                tint = mutedInk,
                onToggle = { expanded = !expanded },
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(animationSpec = AppleMotionFast) + expandVertically(),
            exit = fadeOut(animationSpec = AppleMotionFast) + shrinkVertically(),
        ) {
            Column {
                HorizontalDivider(color = cardBorder)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppleSecondaryPillButton(
                        onClick = onChoose,
                        enabled = enabled,
                        onDarkSurface = dark,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.action_choose),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }

                if (apps.isEmpty()) {
                    Text(
                        text = stringResource(R.string.target_apps_none),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = mutedInk,
                    )
                }

                apps.forEachIndexed { index, app ->
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            color = cardBorder.copy(alpha = 0.7f),
                        )
                    }
                    val subtitle = when {
                        !app.installed -> stringResource(R.string.badge_absent)
                        (duplicateLabels[app.label] ?: 0) > 1 -> app.packageName
                        else -> null
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppIcon(app.packageName)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (app.installed) titleInk else mutedInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (subtitle != null) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = mutedInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        ApplePearlCapsuleButton(
                            onClick = { onRun(app) },
                            enabled = enabled && app.installed,
                            containerColor = if (dark) AppleTokens.SurfaceTile2 else AppleTokens.SurfacePearl,
                            contentColor = if (dark) AppleTokens.PrimaryOnDark else AppleTokens.Primary,
                            ringColor = if (dark) AppleTokens.HairlineDark else AppleTokens.DividerSoft,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            AnimatedContent(
                                targetState = relaunch,
                                transitionSpec = {
                                    fadeIn(animationSpec = AppleMotionFast) togetherWith
                                        fadeOut(animationSpec = AppleMotionFast)
                                },
                                contentAlignment = Alignment.Center,
                                label = "targetAppActionLabel",
                            ) { openAfterward ->
                                Text(
                                    text = stringResource(
                                        if (openAfterward) R.string.target_app_stop_open
                                        else R.string.target_app_force_stop
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                AppleSegmentedWipeControl(
                    selected = wipeMode,
                    enabled = enabled,
                    dark = dark,
                    onSelect = onWipeModeChange,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = wipeExplanation(wipeMode),
                    modifier = Modifier.padding(horizontal = 20.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (wipeMode.destructive) errorInk else mutedInk,
                )

                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .toggleable(
                            value = relaunch,
                            enabled = enabled,
                            role = Role.Switch,
                            onValueChange = onRelaunchChange,
                        )
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.target_app_open_after),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                        color = titleInk,
                    )
                    Switch(
                        checked = relaunch,
                        onCheckedChange = null,
                        enabled = enabled,
                        colors = appleSwitchColors(),
                    )
                }
            }
        }
    }
}

@Composable
private fun AppleSegmentedWipeControl(
    selected: WipeMode,
    enabled: Boolean,
    dark: Boolean,
    onSelect: (WipeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val trackColor = if (dark) AppleTokens.SurfaceTile3 else AppleTokens.CanvasParchment
    val trackBorder = if (dark) AppleTokens.HairlineDark else AppleTokens.Hairline
    val activeSegmentColor = if (dark) AppleTokens.SurfaceTile2 else AppleTokens.Canvas
    val activeText = if (dark) AppleTokens.BodyOnDark else AppleTokens.Ink
    val idleText = if (dark) AppleTokens.BodyMuted else AppleTokens.InkMuted48
    val destructiveAccent = if (dark) AppleTokens.ErrorDark else AppleTokens.ErrorLight

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(AppleTokens.RadiusMd))
            .background(trackColor)
            .border(1.dp, trackBorder, RoundedCornerShape(AppleTokens.RadiusMd))
            .padding(3.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        WipeMode.entries.forEach { mode ->
            val isSelected = selected == mode
            val interaction = remember { MutableInteractionSource() }
            val segBg by animateColorAsState(
                targetValue = if (isSelected) activeSegmentColor else Color.Transparent,
                animationSpec = AppleColorMotion,
                label = "wipeSegBg",
            )
            val segBorder by animateColorAsState(
                targetValue = when {
                    !isSelected -> Color.Transparent
                    mode.destructive -> destructiveAccent.copy(alpha = 0.55f)
                    dark -> Color.White.copy(alpha = 0.14f)
                    else -> AppleTokens.Hairline
                },
                animationSpec = AppleColorMotion,
                label = "wipeSegBorder",
            )
            val labelColor = when {
                !enabled -> idleText.copy(alpha = 0.45f)
                isSelected && mode.destructive -> destructiveAccent
                isSelected -> activeText
                else -> idleText
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .applePressScale(interaction, enabled, pressedScale = 0.96f)
                    .clip(RoundedCornerShape(AppleTokens.RadiusSm))
                    .background(segBg)
                    .border(1.dp, segBorder, RoundedCornerShape(AppleTokens.RadiusSm))
                    .selectable(
                        selected = isSelected,
                        enabled = enabled,
                        role = Role.RadioButton,
                        interactionSource = interaction,
                        indication = null,
                        onClick = { onSelect(mode) },
                    )
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(mode.labelRes),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun TargetAppIconStack(apps: List<TargetApp>, dark: Boolean) {
    val visible = apps.take(3)
    if (visible.isEmpty()) {
        Box(
            modifier = Modifier
                .size(AppIconSize)
                .clip(RoundedCornerShape(AppleTokens.RadiusSm))
                .background(if (dark) AppleTokens.SurfaceTile2 else AppleTokens.CanvasParchment),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "0",
                style = MaterialTheme.typography.labelMedium,
                color = if (dark) AppleTokens.BodyMuted else AppleTokens.InkMuted48,
            )
        }
        return
    }

    Box(modifier = Modifier.width(AppIconSize + 12.dp * (visible.size - 1))) {
        visible.forEachIndexed { index, app ->
            AppIcon(
                packageName = app.packageName,
                modifier = Modifier.offset(x = 12.dp * index),
            )
        }
    }
}

@Composable
private fun wipeExplanation(mode: WipeMode): String = stringResource(
    when (mode) {
        WipeMode.NONE -> R.string.wipe_keep_summary
        WipeMode.CACHE -> R.string.wipe_cache_summary
        WipeMode.DATA -> R.string.wipe_data_summary
    }
)
