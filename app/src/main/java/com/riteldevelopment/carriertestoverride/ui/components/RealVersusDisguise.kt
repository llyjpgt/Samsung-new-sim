package com.riteldevelopment.carriertestoverride.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.riteldevelopment.carriertestoverride.R
import com.riteldevelopment.carriertestoverride.data.SimInfo
import com.riteldevelopment.carriertestoverride.data.countryIsoForMccMnc
import com.riteldevelopment.carriertestoverride.data.flagEmoji
import com.riteldevelopment.carriertestoverride.ui.theme.AppleTokens
import com.riteldevelopment.carriertestoverride.ui.theme.LocalApplePalette
import com.riteldevelopment.carriertestoverride.ui.theme.TabularFigures
import java.util.Locale

private val Gutter: Dp = 28.dp
private val CardPadding: Dp = 18.dp
private val HighlightBleed: Dp = 8.dp

/**
 * Hero identity showcase comparing the SIM's true identity against its active or previewed disguise.
 *
 * Styled for Apple's dark showcase surface (`surface-tile-1` #272729): crisp white display typography,
 * Sky Link Blue (#2997FF) for the previewed disguise, Apple Green (#30D158) once live, and a quiet
 * sliding surface highlight that shifts columns without competing chrome.
 */
@Composable
fun RealVersusDisguise(
    sim: SimInfo?,
    targetMccMnc: String,
    targetCountryIso: String,
    targetCarrierName: String,
    countryLayerArmed: Boolean,
    networkLayerArmed: Boolean,
    renameSim: Boolean,
    modifier: Modifier = Modifier,
    embeddedInDarkTile: Boolean = false,
) {
    val live = sim?.disguised == true
    val noSimLabel = stringResource(R.string.no_sim)
    val unknownLabel = stringResource(R.string.unknown)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    val realNumeric = when {
        sim == null -> noSimLabel
        sim.realOperatorNumeric.isBlank() -> unknownLabel
        else -> sim.realOperatorNumeric
    }
    val realCountry = if (sim == null) noSimLabel else countryDisplay(sim.realCountryIso, unknownLabel)
    val realIdentity = if (sim == null) "" else identityDisplay(realNumeric, sim.realOperatorName, unknownLabel)

    val previewNumeric = if (networkLayerArmed) targetMccMnc else sim?.realOperatorNumeric.orEmpty()
    val previewCountryIso = if (countryLayerArmed) {
        targetCountryIso.ifEmpty { countryIsoForMccMnc(previewNumeric) }
    } else {
        countryIsoForMccMnc(previewNumeric).ifEmpty { sim?.realCountryIso.orEmpty() }
    }

    val disguiseNumeric = when {
        live -> sim.operatorNumeric.ifBlank { unknownLabel }
        else -> previewNumeric.ifBlank { unknownLabel }
    }
    val disguiseCountry = countryDisplay(
        if (live) sim.disguiseCountryIso else previewCountryIso,
        unknownLabel,
    )
    val disguiseIdentity = identityDisplay(
        disguiseNumeric,
        when {
            live -> sim.operatorName
            networkLayerArmed || (countryLayerArmed && renameSim) -> targetCarrierName
            else -> sim?.operatorName.orEmpty()
        },
        unknownLabel,
    )

    val palette = LocalApplePalette.current
    val liveAccent = AppleTokens.SuccessDark
    val previewAccent = AppleTokens.PrimaryOnDark
    val inkColor = AppleTokens.BodyOnDark
    val quietColor = AppleTokens.BodyMuted
    val chevronColor = Color.White.copy(alpha = 0.34f)

    val slide by animateFloatAsState(
        targetValue = if (live) 1f else 0f,
        animationSpec = AppleMotionStandard,
        label = "disguiseSlide",
    )

    val disguiseColor by animateColorAsState(
        targetValue = if (live) liveAccent else previewAccent,
        animationSpec = AppleColorMotion,
        label = "disguiseColor",
    )
    val highlightColor by animateColorAsState(
        targetValue = if (live) liveAccent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.08f),
        animationSpec = AppleColorMotion,
        label = "disguiseHighlight",
    )

    val countryStyle = MaterialTheme.typography.headlineMedium
    val containerColor = if (embeddedInDarkTile) AppleTokens.SurfaceTile2 else palette.tileDark1
    val shape = RoundedCornerShape(AppleTokens.RadiusLg)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(containerColor)
            .border(1.dp, Color.White.copy(alpha = 0.10f), shape)
            .drawBehind { drawSlidingHighlight(slide, highlightColor, rtl) }
            .padding(CardPadding),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SideLabel(
                text = stringResource(R.string.label_real),
                live = !live,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(Gutter))
            SideLabel(
                text = stringResource(R.string.label_disguise),
                live = live,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Crossfade(
                targetState = realCountry,
                modifier = Modifier.weight(1f),
                animationSpec = AppleMotionFast,
                label = "realCountry",
            ) { value ->
                Text(
                    text = value,
                    style = if (value == noSimLabel) MaterialTheme.typography.titleMedium else countryStyle,
                    color = inkColor.fade(1f - slide),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier.width(Gutter),
                contentAlignment = Alignment.Center,
            ) {
                DirectionMark(color = chevronColor, rtl = rtl)
            }
            Crossfade(
                targetState = disguiseCountry,
                modifier = Modifier.weight(1f),
                animationSpec = AppleMotionFast,
                label = "disguiseCountry",
            ) { value ->
                Text(
                    text = value,
                    style = countryStyle,
                    color = disguiseColor.fade(slide),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        Row {
            Crossfade(
                targetState = realIdentity,
                modifier = Modifier.weight(1f),
                animationSpec = AppleMotionFast,
                label = "realIdentity",
            ) { detail ->
                DetailLine(text = detail, color = quietColor.fade(1f - slide))
            }
            Spacer(Modifier.width(Gutter))
            Crossfade(
                targetState = disguiseIdentity,
                modifier = Modifier.weight(1f),
                animationSpec = AppleMotionFast,
                label = "disguiseIdentity",
            ) { detail ->
                DetailLine(
                    text = detail,
                    color = (if (live) liveAccent else quietColor).fade(slide),
                )
            }
        }
    }
}

private fun Color.fade(active: Float): Color =
    copy(alpha = (alpha * (0.50f + 0.50f * active)).coerceIn(0f, 1f))

private fun DrawScope.drawSlidingHighlight(slide: Float, color: Color, rtl: Boolean) {
    val pad = CardPadding.toPx()
    val bleed = HighlightBleed.toPx()
    val gutter = Gutter.toPx()
    val column = (size.width - 2 * pad - gutter) / 2f
    if (column <= 0f) return
    val left = pad - bleed
    val right = pad + column + gutter - bleed
    val start = if (rtl) right else left
    val end = if (rtl) left else right
    drawRoundRect(
        color = color,
        topLeft = Offset(start + (end - start) * slide, bleed),
        size = Size(column + bleed * 2, size.height - bleed * 2),
        cornerRadius = CornerRadius(12.dp.toPx()),
    )
}

@Composable
private fun SideLabel(text: String, live: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        MicroLabel(text = text, color = AppleTokens.BodyMuted)
        AppearingStateBadge(
            text = stringResource(R.string.badge_live),
            visible = live,
            activeColor = AppleTokens.SuccessDark,
            onActiveColor = AppleTokens.OnSuccessDark,
        )
    }
}

private fun countryDisplay(countryIso: String, unknown: String): String {
    val iso = countryIso.trim().uppercase(Locale.ROOT)
    val flag = flagEmoji(countryIso)
    return listOf(flag, iso.takeIf { it.length == 2 }).filterNotNull().joinToString(" ")
        .ifEmpty { unknown }
}

private fun identityDisplay(numeric: String, operatorName: String, unknown: String): String =
    listOf(numeric.ifBlank { unknown }, operatorName.ifBlank { unknown })
        .joinToString(" · ")

@Composable
private fun DetailLine(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium.merge(TabularFigures),
        color = color,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun DirectionMark(
    color: Color,
    rtl: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(width = 6.dp, height = 12.dp)) {
        val stroke = 1.6.dp.toPx()
        val inset = stroke / 2f
        val tipX = if (rtl) inset else size.width - inset
        val baseX = if (rtl) size.width - inset else inset
        val tip = Offset(tipX, size.height / 2f)
        drawLine(color, Offset(baseX, inset), tip, strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(
            color,
            Offset(baseX, size.height - inset),
            tip,
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}
