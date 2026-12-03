package com.riteldevelopment.carriertestoverride.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.riteldevelopment.carriertestoverride.R
import com.riteldevelopment.carriertestoverride.ui.theme.AppleTokens
import com.riteldevelopment.carriertestoverride.ui.theme.LocalApplePalette
import com.riteldevelopment.carriertestoverride.ui.theme.LocalOverrideColors

/** Structural spacing unit (DESIGN-apple 8dp grid; 16dp between cards inside a tile). */
val BlockGap: Dp = 16.dp

internal val AppleMotionFast = tween<Float>(durationMillis = 150, easing = FastOutSlowInEasing)
internal val AppleMotionStandard = tween<Float>(durationMillis = 220, easing = FastOutSlowInEasing)
internal val AppleColorMotion = tween<Color>(durationMillis = 180, easing = FastOutSlowInEasing)
internal val AppleDpMotion = tween<Dp>(durationMillis = 180, easing = FastOutSlowInEasing)

@Composable
internal fun rememberCardInteractionSource(): MutableInteractionSource = remember {
    MutableInteractionSource()
}

/**
 * DESIGN-apple system-wide press micro-interaction: `transform: scale(0.95)` while pressed.
 */
@Composable
internal fun Modifier.applePressScale(
    interactionSource: InteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.95f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed) pressedScale else 1f,
        animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
        label = "applePressScale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * DESIGN-apple `button-primary`: Action Blue (#0066CC) full pill, white text, scale(0.95) active.
 */
@Composable
internal fun ApplePrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 22.dp, vertical = 11.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val palette = LocalApplePalette.current
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        interactionSource = interaction,
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.primary,
            contentColor = palette.onPrimary,
            disabledContainerColor = palette.primary.copy(alpha = 0.35f),
            disabledContentColor = palette.onPrimary.copy(alpha = 0.72f),
        ),
        contentPadding = contentPadding,
        modifier = modifier
            .heightIn(min = 44.dp)
            .applePressScale(interaction, enabled),
        content = content,
    )
}

/**
 * DESIGN-apple `button-secondary-pill`: ghost pill with 1dp Action Blue border & blue text.
 */
@Composable
internal fun AppleSecondaryPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onDarkSurface: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 22.dp, vertical = 11.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val palette = LocalApplePalette.current
    val accent = if (onDarkSurface || palette.isDark) palette.primaryOnDark else palette.primary
    val effectiveAccent = if (enabled) accent else palette.inkMuted.copy(alpha = 0.5f)
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        interactionSource = interaction,
        border = BorderStroke(1.dp, effectiveAccent),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = accent,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = palette.inkMuted.copy(alpha = 0.5f),
        ),
        contentPadding = contentPadding,
        modifier = modifier
            .heightIn(min = 44.dp)
            .applePressScale(interaction, enabled),
        content = content,
    )
}

/**
 * DESIGN-apple `button-pearl-capsule`: Pearl (#FAFAFC) capsule with soft ring border, 11dp radius.
 */
@Composable
internal fun ApplePearlCapsuleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = LocalApplePalette.current.pearlBackground,
    contentColor: Color = LocalApplePalette.current.pearlInk,
    ringColor: Color = LocalApplePalette.current.pearlRing,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(AppleTokens.RadiusMd)
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        color = if (enabled) containerColor else containerColor.copy(alpha = 0.5f),
        contentColor = if (enabled) contentColor else contentColor.copy(alpha = 0.45f),
        border = BorderStroke(1.5.dp, ringColor),
        interactionSource = interaction,
        modifier = modifier
            .heightIn(min = 40.dp)
            .applePressScale(interaction, enabled),
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content,
        )
    }
}

/**
 * DESIGN-apple `text-link` / `text-link-on-dark` action button with scale(0.95) press feedback.
 */
@Composable
internal fun AppleTextActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onDarkSurface: Boolean = false,
    destructive: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val palette = LocalApplePalette.current
    val tint = when {
        destructive -> MaterialTheme.colorScheme.error
        onDarkSurface || palette.isDark -> palette.primaryOnDark
        else -> palette.primary
    }
    TextButton(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        interactionSource = interaction,
        colors = ButtonDefaults.textButtonColors(
            contentColor = tint,
            disabledContentColor = palette.inkMuted.copy(alpha = 0.45f),
        ),
        contentPadding = contentPadding,
        modifier = modifier
            .heightIn(min = 44.dp)
            .applePressScale(interaction, enabled),
        content = content,
    )
}

/**
 * DESIGN-apple `store-utility-card`: 18dp rounded card with 1dp hairline border and zero shadow.
 */
@Composable
internal fun AppleUtilityCard(
    modifier: Modifier = Modifier,
    containerColor: Color = LocalApplePalette.current.cardBackground,
    borderColor: Color = LocalApplePalette.current.hairline,
    borderWidth: Dp = 1.dp,
    shape: Shape = RoundedCornerShape(AppleTokens.RadiusLg),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(containerColor)
            .border(borderWidth, borderColor, shape),
        content = content,
    )
}

/**
 * DESIGN-apple `search-input`: full-pill white search bar with 1dp hairline (2dp Focus Blue on focus)
 * and a clear button when non-empty.
 */
@Composable
internal fun AppleSearchInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = LocalApplePalette.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        targetValue = if (focused) palette.primaryFocus else palette.hairline,
        animationSpec = AppleColorMotion,
        label = "searchBorderColor",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (focused) 2.dp else 1.dp,
        animationSpec = AppleDpMotion,
        label = "searchBorderWidth",
    )
    val bgColor = if (palette.isDark) AppleTokens.SurfaceCardDark else AppleTokens.Canvas
    val textColor = if (enabled) palette.ink else palette.inkMuted

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(borderWidth, borderColor, CircleShape)
            .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = palette.inkMuted,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 20.sp),
                    color = palette.inkMuted,
                    maxLines = 1,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = true,
                interactionSource = interaction,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    color = textColor,
                ),
                cursorBrush = SolidColor(palette.primaryFocus),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (value.isNotEmpty() && enabled) {
            IconButton(
                onClick = { onValueChange("") },
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.action_clear),
                    tint = palette.inkMuted,
                    modifier = Modifier.size(16.dp),
                )
            }
        } else {
            Spacer(Modifier.width(10.dp))
        }
    }
}

@Composable
internal fun appleSwitchColors(
    checkedTrackColor: Color = LocalApplePalette.current.primary,
): SwitchColors {
    val palette = LocalApplePalette.current
    return SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = checkedTrackColor,
        checkedBorderColor = Color.Transparent,
        uncheckedThumbColor = Color.White,
        uncheckedTrackColor = if (palette.isDark) Color(0xFF48484A) else Color(0xFFD2D2D7),
        uncheckedBorderColor = Color.Transparent,
        disabledCheckedThumbColor = Color.White.copy(alpha = 0.7f),
        disabledCheckedTrackColor = checkedTrackColor.copy(alpha = 0.4f),
        disabledUncheckedThumbColor = Color.White.copy(alpha = 0.7f),
        disabledUncheckedTrackColor = if (palette.isDark) Color(0xFF323234) else Color(0xFFE5E5EA),
    )
}

/** Header click modifier without Material's oversized card ripple; tactile feedback stays quiet. */
internal fun Modifier.cardHeaderClick(
    source: MutableInteractionSource,
    onClick: () -> Unit,
): Modifier = clickable(
    interactionSource = source,
    indication = null,
    role = Role.Button,
    onClick = onClick,
)

/** Keeps switch semantics on the entire layer header row. */
internal fun Modifier.cardHeaderToggleable(
    source: MutableInteractionSource,
    value: Boolean,
    enabled: Boolean,
    onValueChange: (Boolean) -> Unit,
): Modifier = toggleable(
    value = value,
    enabled = enabled,
    role = Role.Switch,
    interactionSource = source,
    indication = null,
    onValueChange = onValueChange,
)

private val LayerReaderIconSize: Dp = 16.dp
private val StateBadgeVerticalPadding: Dp = 2.dp

/** Exact minimum height of a badge row, shared with SIM card headers so rows stay level. */
@Composable
internal fun stateBadgeMinimumHeight(): Dp = with(LocalDensity.current) {
    MaterialTheme.typography.labelMedium.lineHeight.toDp()
} + StateBadgeVerticalPadding * 2

/** Quiet uppercase/editorial section kicker (12sp SemiBold). */
@Composable
fun MicroLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalApplePalette.current.inkMuted,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp,
        ),
        color = color,
    )
}

/**
 * Pill state marker whose shape & fill both encode state (filled when active, hairline outline when idle).
 * Keeps constant width and height across active/inactive flips.
 */
@Composable
fun StateBadge(
    text: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    activeColor: Color = LocalOverrideColors.current.success,
    onActiveColor: Color = LocalOverrideColors.current.onSuccess,
) {
    val palette = LocalApplePalette.current
    val shape = CircleShape
    val container by animateColorAsState(
        targetValue = if (active) activeColor else Color.Transparent,
        animationSpec = AppleColorMotion,
        label = "badgeContainer",
    )
    val edge by animateColorAsState(
        targetValue = if (active) Color.Transparent else palette.hairline,
        animationSpec = AppleColorMotion,
        label = "badgeEdge",
    )
    val ink by animateColorAsState(
        targetValue = if (active) onActiveColor else palette.inkMuted,
        animationSpec = AppleColorMotion,
        label = "badgeInk",
    )
    Box(
        modifier = modifier
            .clip(shape)
            .background(container)
            .border(1.dp, edge, shape)
            .padding(horizontal = 8.dp, vertical = StateBadgeVerticalPadding)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = ink,
        )
    }
}

@Composable
fun AppearingStateBadge(
    text: String,
    visible: Boolean,
    modifier: Modifier = Modifier,
    activeColor: Color = LocalOverrideColors.current.success,
    onActiveColor: Color = LocalOverrideColors.current.onSuccess,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = AppleMotionFast) +
            scaleIn(animationSpec = AppleMotionStandard, initialScale = 0.85f) +
            expandHorizontally(clip = false),
        exit = fadeOut(animationSpec = AppleMotionFast) +
            scaleOut(animationSpec = AppleMotionFast, targetScale = 0.85f) +
            shrinkHorizontally(clip = false),
    ) {
        StateBadge(
            text = text,
            active = true,
            activeColor = activeColor,
            onActiveColor = onActiveColor,
        )
    }
}

@Composable
fun DisclosureChevron(
    expanded: Boolean,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    onToggle: (() -> Unit)? = null,
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = AppleMotionStandard,
        label = "chevronRotation",
    )
    Icon(
        imageVector = Icons.Filled.KeyboardArrowDown,
        contentDescription = null,
        tint = tint,
        modifier = modifier
            .rotate(rotation)
            .then(
                if (onToggle == null) Modifier else Modifier.semantics {
                    if (expanded) collapse { onToggle(); true } else expand { onToggle(); true }
                }
            ),
    )
}

/**
 * Editorial caution callout in Apple's restrained style: crisp 18dp card, hairline border,
 * and a clean leading amber indicator bar with warning glyph.
 */
@Composable
fun HazardNote(
    text: String,
    modifier: Modifier = Modifier,
    onDarkSurface: Boolean = false,
) {
    val palette = LocalApplePalette.current
    val accentColor = LocalOverrideColors.current.hazardStripe
    val container = if (onDarkSurface) AppleTokens.SurfaceTile2 else palette.cardBackground
    val border = if (onDarkSurface) palette.hairlineOnDark else palette.hairline
    val textColor = if (onDarkSurface) palette.onDarkMuted else palette.inkSecondary
    val layoutDirection = LocalLayoutDirection.current
    val shape = RoundedCornerShape(AppleTokens.RadiusLg)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(container)
            .border(1.dp, border, shape)
            .drawBehind {
                val barWidth = 3.dp.toPx()
                drawRect(
                    color = accentColor,
                    topLeft = Offset(
                        if (layoutDirection == LayoutDirection.Ltr) 0f else size.width - barWidth,
                        0f,
                    ),
                    size = Size(barWidth, size.height),
                )
            }
            .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 14.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(16.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = textColor,
        )
    }
}

/**
 * One override layer rendered as an Apple `store-utility-card` (18dp radius, 1dp hairline resting,
 * upgrading to 2dp Focus Blue when armed or Live Green when active).
 */
@Composable
fun LayerSection(
    title: String,
    subtitle: String,
    enabled: Boolean,
    applied: Boolean,
    accent: Color,
    controlsEnabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    readerPackages: List<String> = emptyList(),
    liveButDisarmedText: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalApplePalette.current
    val success = LocalOverrideColors.current.success
    val borderColor by animateColorAsState(
        targetValue = when {
            applied -> success
            enabled -> palette.primaryFocus
            else -> palette.hairline
        },
        animationSpec = AppleColorMotion,
        label = "layerBorderColor",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (applied || enabled) 1.5.dp else 1.dp,
        animationSpec = AppleDpMotion,
        label = "layerBorderWidth",
    )
    val interactionSource = rememberCardInteractionSource()
    val shape = RoundedCornerShape(AppleTokens.RadiusLg)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.cardBackground)
            .border(borderWidth, borderColor, shape)
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .cardHeaderToggleable(
                    source = interactionSource,
                    value = enabled,
                    enabled = controlsEnabled,
                    onValueChange = onEnabledChange,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.ink,
                    )
                    AppearingStateBadge(
                        text = stringResource(R.string.badge_live),
                        visible = applied,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    readerPackages.forEach { packageName ->
                        rememberAppIcon(packageName)?.let { bitmap ->
                            Image(
                                bitmap = bitmap,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(LayerReaderIconSize)
                                    .clip(RoundedCornerShape(4.dp)),
                            )
                        }
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkMuted,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = enabled,
                onCheckedChange = null,
                enabled = controlsEnabled,
                colors = appleSwitchColors(
                    checkedTrackColor = if (applied) success else palette.primary,
                ),
            )
        }

        AnimatedVisibility(
            visible = applied && !enabled && liveButDisarmedText != null,
            enter = fadeIn(animationSpec = AppleMotionFast) + expandVertically(),
            exit = fadeOut(animationSpec = AppleMotionFast) + shrinkVertically(),
        ) {
            Column {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = liveButDisarmedText.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }

        AnimatedVisibility(
            visible = enabled,
            enter = fadeIn(animationSpec = AppleMotionFast) + expandVertically(),
            exit = fadeOut(animationSpec = AppleMotionFast) + shrinkVertically(),
        ) {
            Column {
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(palette.hairline),
                )
                Spacer(Modifier.height(14.dp))
                content()
            }
        }
    }
}
