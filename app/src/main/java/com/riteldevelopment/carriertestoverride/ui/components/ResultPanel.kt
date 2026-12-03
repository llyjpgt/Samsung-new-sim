package com.riteldevelopment.carriertestoverride.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.riteldevelopment.carriertestoverride.R
import com.riteldevelopment.carriertestoverride.data.OverrideRepository
import com.riteldevelopment.carriertestoverride.ui.BusyState
import com.riteldevelopment.carriertestoverride.ui.ResultState
import com.riteldevelopment.carriertestoverride.ui.ResultTone
import com.riteldevelopment.carriertestoverride.ui.theme.AppleTokens
import com.riteldevelopment.carriertestoverride.ui.theme.LocalApplePalette
import com.riteldevelopment.carriertestoverride.ui.theme.LocalOverrideColors
import kotlinx.coroutines.delay

private const val CopiedFeedbackMillis = 1600L
private const val MaxLocalDetailChars = 12_000
private const val ResultResizeMillis = 360
private const val ResultFadeMillis = 220

private enum class ResultShellMode { BUSY, RESULT }

/**
 * Operation report and diagnostic card styled after DESIGN-apple `store-utility-card`:
 * clean 18dp card with hairline border, restrained geometric status badge, and Pearl capsule actions.
 */
@Composable
fun ResultPanel(
    result: ResultState,
    modifier: Modifier = Modifier,
    busy: BusyState? = null,
    onReportIssue: () -> Unit = {},
) {
    val detail = result.detail
    val probe = result.probe
    val headline = result.headline.ifBlank { stringResource(R.string.result_nothing_run) }

    var lastBusy by remember { mutableStateOf<BusyState?>(null) }
    if (busy != null) lastBusy = busy
    val shellMode = if (busy != null) ResultShellMode.BUSY else ResultShellMode.RESULT

    Crossfade(
        targetState = shellMode,
        modifier = modifier.fillMaxWidth(),
        animationSpec = AppleMotionStandard,
        label = "resultShell",
    ) { mode ->
        when (mode) {
            ResultShellMode.BUSY -> lastBusy?.let { ResultProgressBody(it) }
            ResultShellMode.RESULT -> ResultBody(
                result = result,
                headline = headline,
                detail = detail,
                probe = probe,
                onReportIssue = onReportIssue,
            )
        }
    }
}

@Composable
private fun ResultProgressBody(busy: BusyState) {
    val stages = OverrideRepository.Stage.entries
    val step = stages.indexOf(busy.stage) + 1
    val palette = LocalApplePalette.current
    val accent = if (palette.isDark) palette.primaryOnDark else palette.primary
    val shape = RoundedCornerShape(AppleTokens.RadiusLg)
    val progress by animateFloatAsState(
        targetValue = step.toFloat() / stages.size,
        animationSpec = AppleMotionStandard,
        label = "resultProgress",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.cardBackground)
            .border(1.dp, palette.hairline, shape)
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(20.dp)
                    .clearAndSetSemantics { },
                strokeWidth = 2.dp,
                color = accent,
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(
                    R.string.busy_step,
                    step,
                    stages.size,
                    stringResource(busy.labelRes),
                ),
                style = MaterialTheme.typography.titleMedium,
                color = palette.ink,
            )
        }
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape)
                .clearAndSetSemantics { },
            color = accent,
            trackColor = palette.hairline,
            strokeCap = StrokeCap.Round,
            drawStopIndicator = {},
        )
    }
}

@Composable
private fun ResultBody(
    result: ResultState,
    headline: String,
    detail: String?,
    probe: String?,
    onReportIssue: () -> Unit,
) {
    val palette = panelColors(result.tone)
    val applePalette = LocalApplePalette.current
    val container by animateColorAsState(
        targetValue = palette.container,
        animationSpec = AppleColorMotion,
        label = "resultContainer",
    )
    val border by animateColorAsState(
        targetValue = palette.border,
        animationSpec = AppleColorMotion,
        label = "resultBorder",
    )
    val content by animateColorAsState(
        targetValue = palette.content,
        animationSpec = AppleColorMotion,
        label = "resultContent",
    )
    val iconTint by animateColorAsState(
        targetValue = palette.iconTint,
        animationSpec = AppleColorMotion,
        label = "resultIconTint",
    )

    val context = LocalContext.current
    val diagnostic = result.diagnostic
    val diagnosticText = remember(diagnostic, result.tone) {
        diagnostic?.toSafeText()
            ?: "SRO-DIAGNOSTIC/1\nresult=${result.tone.name}; failure=UNKNOWN"
    }
    val hasDetails = !detail.isNullOrBlank() || !probe.isNullOrBlank() || diagnostic != null
    val interactionSource = rememberCardInteractionSource()
    var detailsExpanded by remember(result) { mutableStateOf(false) }
    val headerClick = if (hasDetails) {
        Modifier.cardHeaderClick(interactionSource) { detailsExpanded = !detailsExpanded }
    } else {
        Modifier
    }
    var copied by remember(result) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(CopiedFeedbackMillis)
            copied = false
        }
    }

    val shape = RoundedCornerShape(AppleTokens.RadiusLg)
    val actionBg = if (applePalette.isDark) AppleTokens.SurfaceTile2 else AppleTokens.SurfacePearl
    val actionRing = if (applePalette.isDark) AppleTokens.HairlineDark else AppleTokens.DividerSoft
    val actionInk = if (applePalette.isDark) AppleTokens.PrimaryOnDark else AppleTokens.Primary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(container)
            .border(1.dp, border, shape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(headerClick)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ToneMark(tone = result.tone, tint = iconTint)
            Spacer(Modifier.width(12.dp))
            Text(
                text = headline,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = content,
            )
            if (hasDetails) {
                Spacer(Modifier.width(8.dp))
                DisclosureChevron(
                    expanded = detailsExpanded,
                    modifier = Modifier.size(22.dp),
                    tint = content.copy(alpha = 0.72f),
                    onToggle = { detailsExpanded = !detailsExpanded },
                )
            }
        }

        AnimatedVisibility(
            visible = detailsExpanded,
            enter = fadeIn(animationSpec = tween(ResultFadeMillis, easing = LinearOutSlowInEasing)) +
                expandVertically(
                    animationSpec = tween(ResultResizeMillis, easing = LinearOutSlowInEasing),
                ),
            exit = fadeOut(animationSpec = tween(ResultFadeMillis, easing = LinearOutSlowInEasing)) +
                shrinkVertically(
                    animationSpec = tween(ResultResizeMillis, easing = LinearOutSlowInEasing),
                ),
        ) {
            Column(
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HorizontalDivider(color = border)
                if (detail != null) {
                    SelectionContainer {
                        Text(
                            text = detail.take(MaxLocalDetailChars),
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = content,
                        )
                    }
                }
                if (probe != null) {
                    ProbeBlock(probe = probe.take(MaxLocalDetailChars), tint = content)
                }
                if (diagnostic != null) {
                    Text(
                        text = stringResource(R.string.diagnostic_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = content,
                    )
                    ProbeBlock(probe = diagnosticText, tint = content)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ApplePearlCapsuleButton(
                        onClick = {
                            runCatching {
                                val clipboard = context.getSystemService(ClipboardManager::class.java)
                                clipboard?.setPrimaryClip(
                                    ClipData.newPlainText("SRO diagnostic", diagnosticText)
                                )
                            }.onSuccess { copied = true }
                        },
                        containerColor = actionBg,
                        contentColor = actionInk,
                        ringColor = actionRing,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        AnimatedContent(
                            targetState = copied,
                            contentAlignment = Alignment.Center,
                            label = "copyFeedback",
                        ) { didCopy ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (didCopy) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                    )
                                } else {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_content_copy),
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = stringResource(
                                        if (didCopy) R.string.action_copied
                                        else R.string.action_copy
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    ApplePearlCapsuleButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent.createChooser(
                                        Intent(Intent.ACTION_SEND)
                                            .setType("text/plain")
                                            .putExtra(Intent.EXTRA_TEXT, diagnosticText),
                                        null,
                                    )
                                )
                            }
                        },
                        containerColor = actionBg,
                        contentColor = actionInk,
                        ringColor = actionRing,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.action_share),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    ApplePearlCapsuleButton(
                        onClick = onReportIssue,
                        containerColor = actionBg,
                        contentColor = actionInk,
                        ringColor = actionRing,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1.25f),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.action_report_issue),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProbeBlock(
    probe: String,
    tint: Color,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(AppleTokens.RadiusMd))
            .background(tint.copy(alpha = 0.06f))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = probe,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            color = tint,
            softWrap = false,
        )
    }
}

@Composable
private fun ToneMark(
    tone: ResultTone,
    tint: Color,
) {
    val icon: ImageVector = when (tone) {
        ResultTone.SUCCESS -> Icons.Filled.CheckCircle
        ResultTone.PARTIAL -> Icons.Filled.Warning
        ResultTone.ERROR -> Icons.Filled.Close
        ResultTone.IDLE -> Icons.Filled.Info
    }
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.14f))
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = tint,
        )
    }
}

@Immutable
private data class PanelColors(
    val container: Color,
    val border: Color,
    val content: Color,
    val iconTint: Color,
)

@Composable
private fun panelColors(tone: ResultTone): PanelColors {
    val scheme = MaterialTheme.colorScheme
    val override = LocalOverrideColors.current
    val palette = LocalApplePalette.current
    return when (tone) {
        ResultTone.ERROR -> PanelColors(
            container = scheme.errorContainer,
            border = scheme.error.copy(alpha = 0.28f),
            content = scheme.onErrorContainer,
            iconTint = scheme.error,
        )
        ResultTone.PARTIAL -> PanelColors(
            container = scheme.tertiaryContainer,
            border = scheme.tertiary.copy(alpha = 0.28f),
            content = scheme.onTertiaryContainer,
            iconTint = scheme.tertiary,
        )
        ResultTone.SUCCESS -> PanelColors(
            container = override.successContainer,
            border = override.success.copy(alpha = 0.28f),
            content = override.onSuccessContainer,
            iconTint = override.success,
        )
        ResultTone.IDLE -> PanelColors(
            container = palette.cardBackground,
            border = palette.hairline,
            content = palette.inkSecondary,
            iconTint = palette.inkMuted,
        )
    }
}
