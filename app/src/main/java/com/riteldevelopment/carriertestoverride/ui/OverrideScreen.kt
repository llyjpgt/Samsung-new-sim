package com.riteldevelopment.carriertestoverride.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.riteldevelopment.carriertestoverride.R
import com.riteldevelopment.carriertestoverride.data.OverrideRepository
import com.riteldevelopment.carriertestoverride.data.ShizukuStatus
import com.riteldevelopment.carriertestoverride.data.SimInfo
import com.riteldevelopment.carriertestoverride.data.TargetApp
import com.riteldevelopment.carriertestoverride.data.WipeMode
import com.riteldevelopment.carriertestoverride.ui.components.AppearingStateBadge
import com.riteldevelopment.carriertestoverride.ui.components.AppleMotionFast
import com.riteldevelopment.carriertestoverride.ui.components.AppleMotionStandard
import com.riteldevelopment.carriertestoverride.ui.components.ApplePrimaryButton
import com.riteldevelopment.carriertestoverride.ui.components.AppleSecondaryPillButton
import com.riteldevelopment.carriertestoverride.ui.components.AppleTextActionButton
import com.riteldevelopment.carriertestoverride.ui.components.AppleUtilityCard
import com.riteldevelopment.carriertestoverride.ui.components.BlockGap
import com.riteldevelopment.carriertestoverride.ui.components.DisclosureChevron
import com.riteldevelopment.carriertestoverride.ui.components.HazardNote
import com.riteldevelopment.carriertestoverride.ui.components.LayerSection
import com.riteldevelopment.carriertestoverride.ui.components.MicroLabel
import com.riteldevelopment.carriertestoverride.ui.components.OverrideDialogs
import com.riteldevelopment.carriertestoverride.ui.components.PresetField
import com.riteldevelopment.carriertestoverride.ui.components.QuickPickRow
import com.riteldevelopment.carriertestoverride.ui.components.RealVersusDisguise
import com.riteldevelopment.carriertestoverride.ui.components.ResultPanel
import com.riteldevelopment.carriertestoverride.ui.components.SimSelector
import com.riteldevelopment.carriertestoverride.ui.components.TargetAppsPanel
import com.riteldevelopment.carriertestoverride.ui.components.cardHeaderClick
import com.riteldevelopment.carriertestoverride.ui.components.rememberAppIcon
import com.riteldevelopment.carriertestoverride.ui.components.rememberCardInteractionSource
import com.riteldevelopment.carriertestoverride.ui.theme.AppleTokens
import com.riteldevelopment.carriertestoverride.ui.theme.LocalApplePalette
import com.riteldevelopment.carriertestoverride.ui.theme.LocalOverrideColors

/** Everything the screen can do, hoisted and marked [@Immutable] to stabilize recompositions. */
@Immutable
data class OverrideActions(
    val onSelectSim: (Int) -> Unit,
    val onSelectPreset: (RegionPreset) -> Unit,
    val onMccMncChange: (String) -> Unit,
    val onCountryIsoChange: (String) -> Unit,
    val onCarrierNameChange: (String) -> Unit,
    val onSimIdentityLayerChange: (Boolean) -> Unit,
    val onAppCountryLayerChange: (Boolean) -> Unit,
    val onCarrierNameOverrideChange: (Boolean) -> Unit,
    val onWipeModeChange: (WipeMode) -> Unit,
    val onRelaunchChange: (Boolean) -> Unit,
    val onApply: () -> Unit,
    val onRestore: () -> Unit,
    val onClearAll: () -> Unit,
    val onRefreshApps: (TargetApp) -> Unit,
    val onRescan: () -> Unit,
    val onCancel: () -> Unit,
    val onOpenShizuku: () -> Unit,
    val onOpenGitHub: () -> Unit,
    val onReportIssue: () -> Unit,
    val onOpenLanguageSettings: () -> Unit,
    val onChooseTargetApps: () -> Unit,
    val onToggleTargetApp: (String) -> Unit,
    val onConfirmTargetApps: (DialogRequest.ChooseTargetApps) -> Unit,
    val onResetTargetApps: () -> Unit,
    val onDismissDialog: () -> Unit,
    val onConfirmRestoreWithoutMarkers: (SimInfo) -> Unit,
    val onConfirmClearAll: (SimInfo) -> Unit,
    val onConfirmWipeData: (List<TargetApp>) -> Unit,
    val onConfirmDialog: (DialogRequest) -> Unit,
    val onVerifySim: () -> Unit,
    val onForgetLegacy: () -> Unit,
    val onDismissNotice: () -> Unit,
)

private const val RESULT_ITEM_KEY = "result"
private const val WIDE_RESULT_ITEM_KEY = "wide-secondary"

@Composable
fun OverrideScreen(
    state: OverrideUiState,
    actions: OverrideActions,
    modifier: Modifier = Modifier,
) {
    val palette = LocalApplePalette.current
    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    val wide = windowSizeClass.isWidthAtLeastBreakpoint(
        androidx.window.core.layout.WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND
    )
    val listState = rememberLazyListState()
    val snackbars = remember { SnackbarHostState() }
    val headline = state.result.headline.resolve()
    val notice = state.notice?.resolve()
    val showResult = stringResource(R.string.result_show)
    var presentedRevision by rememberSaveable { mutableLongStateOf(0L) }

    val compactResultIndex = 5 // sims(0), hero(1), target(2), layers(3), apps(4), result(5), footer(6)
    val wideResultIndex = 3    // primary(0), layers(1), apps(2), result(3), footer(4)

    LaunchedEffect(state.resultRevision, notice, state.isBusy) {
        if (notice != null) {
            snackbars.showSnackbar(notice, withDismissAction = true, duration = SnackbarDuration.Short)
            actions.onDismissNotice()
        } else if (!state.isBusy && state.resultRevision > presentedRevision && headline.isNotBlank()) {
            presentedRevision = state.resultRevision
            val outcome = snackbars.showSnackbar(headline, actionLabel = showResult, withDismissAction = true)
            if (outcome == SnackbarResult.ActionPerformed) {
                val targetIndex = if (wide) wideResultIndex else compactResultIndex
                val maxIndex = (listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)
                listState.animateScrollToItem(targetIndex.coerceAtMost(maxIndex))
            }
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = palette.footerBackground,
        snackbarHost = {
            SnackbarHost(snackbars) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(AppleTokens.RadiusLg),
                    containerColor = AppleTokens.Ink,
                    contentColor = AppleTokens.BodyOnDark,
                    actionColor = AppleTokens.PrimaryOnDark,
                    dismissActionContentColor = AppleTokens.BodyMuted,
                )
            }
        },
        topBar = {
            AppleTopNavigation(state = state, actions = actions)
        },
        bottomBar = {
            ActionBar(state = state, actions = actions)
        },
    ) { padding ->
        OverrideBody(
            padding = padding,
            state = state,
            actions = actions,
            wide = wide,
            listState = listState,
        )
    }

    OverrideDialogs(
        dialog = state.dialog,
        targetAppsAreDefault = state.targetAppsAreDefault,
        onDismiss = actions.onDismissDialog,
        onConfirmRestore = actions.onConfirmRestoreWithoutMarkers,
        onConfirmClearAll = actions.onConfirmClearAll,
        onConfirmDialog = actions.onConfirmDialog,
        onConfirmWipeData = actions.onConfirmWipeData,
        onToggleTargetApp = actions.onToggleTargetApp,
        onConfirmTargetApps = actions.onConfirmTargetApps,
        onResetTargetApps = actions.onResetTargetApps,
    )
}

/**
 * DESIGN-apple two-row top chrome:
 *  1. `global-nav`: ultra-thin Pure Black (#000000) bar with quiet brand label and global utility controls.
 *  2. `sub-nav-frosted`: Parchment translucent 52dp strip with 21sp SemiBold title and live status pill.
 */
@Composable
private fun AppleTopNavigation(
    state: OverrideUiState,
    actions: OverrideActions,
) {
    val palette = LocalApplePalette.current
    val isLive = state.selectedSim?.disguised == true

    Column(modifier = Modifier.fillMaxWidth()) {
        // Row 1: global-nav (Pure Black #000000)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.globalNavBackground)
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .padding(start = 20.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        letterSpacing = (-0.12).sp,
                    ),
                    color = palette.globalNavContent.copy(alpha = 0.88f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                ShizukuButton(
                    status = state.shizuku,
                    onClick = actions.onOpenShizuku,
                )
                OverflowMenu(state = state, actions = actions)
            }
        }

        // Row 2: sub-nav-frosted (Parchment 94% + 1dp hairline)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.subNavBackground),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.screen_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.subNavContent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                AppearingStateBadge(
                    text = stringResource(R.string.badge_live),
                    visible = isLive,
                )
            }
        }
        HorizontalDivider(color = palette.hairline)
    }
}

private val WideContentMaxWidth = 1120.dp
private val TileVerticalPadding = 24.dp

@Composable
private fun OverrideBody(
    padding: PaddingValues,
    state: OverrideUiState,
    actions: OverrideActions,
    wide: Boolean,
    listState: LazyListState,
) {
    val direction = LocalLayoutDirection.current
    val horizontalInsetStart = 20.dp + padding.calculateStartPadding(direction)
    val horizontalInsetEnd = 20.dp + padding.calculateEndPadding(direction)
    val listPadding = PaddingValues(
        top = padding.calculateTopPadding(),
        bottom = padding.calculateBottomPadding(),
    )

    if (wide) {
        WideBody(
            listPadding = listPadding,
            horizontalStart = horizontalInsetStart,
            horizontalEnd = horizontalInsetEnd,
            state = state,
            actions = actions,
            listState = listState,
        )
    } else {
        CompactBody(
            listPadding = listPadding,
            horizontalStart = horizontalInsetStart,
            horizontalEnd = horizontalInsetEnd,
            state = state,
            actions = actions,
            listState = listState,
        )
    }
}

/**
 * Full-bleed edge-to-edge section band (`rounded.none` = 0dp). The surface color alternation
 * (`tileLight` ↔ `tileDark1` ↔ `tileParchment` ↔ `tileLight` ↔ `tileDark2` ↔ `footer`) acts as
 * the section divider itself, faithful to DESIGN-apple.
 */
@Composable
private fun AppleTileBand(
    backgroundColor: Color,
    horizontalStart: Dp,
    horizontalEnd: Dp,
    modifier: Modifier = Modifier,
    verticalPadding: Dp = TileVerticalPadding,
    maxContentWidth: Dp = Dp.Unspecified,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(
                start = horizontalStart,
                end = horizontalEnd,
                top = verticalPadding,
                bottom = verticalPadding,
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        if (maxContentWidth != Dp.Unspecified) {
            Box(
                modifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .fillMaxWidth(),
            ) {
                content()
            }
        } else {
            Box(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun CompactBody(
    listPadding: PaddingValues,
    horizontalStart: Dp,
    horizontalEnd: Dp,
    state: OverrideUiState,
    actions: OverrideActions,
    listState: LazyListState,
) {
    val palette = LocalApplePalette.current
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        state = listState,
        contentPadding = listPadding,
    ) {
        // Band 1: Light Tile — SIM selector
        item("sims") {
            AppleTileBand(
                backgroundColor = palette.tileLight,
                horizontalStart = horizontalStart,
                horizontalEnd = horizontalEnd,
                modifier = Modifier.animateItem(),
            ) {
                SimBlock(state = state, actions = actions)
            }
        }

        // Band 2: Dark Hero Tile (#272729) — Real vs. Disguise centerpiece
        item("hero-identity") {
            val showIdentity = state.selectedSim?.needsVerification != true &&
                state.selectedSim?.flags?.uncertain != true
            val showPending = state.selectedSim?.flags?.uncertain == true
            if (showIdentity || showPending) {
                AppleTileBand(
                    backgroundColor = palette.tileDark1,
                    horizontalStart = horizontalStart,
                    horizontalEnd = horizontalEnd,
                    modifier = Modifier.animateItem(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (showIdentity) {
                            IdentityBlock(state = state, embeddedInDarkTile = true)
                        }
                        if (showPending) {
                            HazardNote(
                                text = stringResource(R.string.pending_state_warning),
                                onDarkSurface = true,
                            )
                        }
                    }
                }
            }
        }

        // Band 3: Parchment Tile (#F5F5F7) — Apple Store Region Configurator
        item("target") {
            AppleTileBand(
                backgroundColor = palette.tileParchment,
                horizontalStart = horizontalStart,
                horizontalEnd = horizontalEnd,
                modifier = Modifier.animateItem(),
            ) {
                TargetBlock(state = state, actions = actions)
            }
        }

        // Band 4: Light Tile (#FFFFFF) — Override Layers (App Country & SIM Operator)
        item("layers") {
            AppleTileBand(
                backgroundColor = palette.tileLight,
                horizontalStart = horizontalStart,
                horizontalEnd = horizontalEnd,
                modifier = Modifier.animateItem(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(BlockGap)) {
                    CountryLayer(state = state, actions = actions)
                    NetworkLayer(state = state, actions = actions)
                }
            }
        }

        // Band 5: Dark Tile 2 (#2A2A2C) — Target Apps Refresh Panel
        item("apps") {
            AppleTileBand(
                backgroundColor = palette.tileDark2,
                horizontalStart = horizontalStart,
                horizontalEnd = horizontalEnd,
                modifier = Modifier.animateItem(),
            ) {
                TargetAppsBlock(state = state, actions = actions, onDarkSurface = true)
            }
        }

        // Band 6: Light Tile (#FFFFFF) — Operation Result & Diagnostics
        item(RESULT_ITEM_KEY) {
            AppleTileBand(
                backgroundColor = palette.tileLight,
                horizontalStart = horizontalStart,
                horizontalEnd = horizontalEnd,
                modifier = Modifier.animateItem(),
            ) {
                ResultPanel(
                    result = state.result,
                    busy = state.busy,
                    onReportIssue = actions.onReportIssue,
                )
            }
        }

        // Band 7: Parchment Footer — Device & build fine print
        item("device") {
            Column(modifier = Modifier.animateItem()) {
                HorizontalDivider(color = palette.hairline)
                AppleTileBand(
                    backgroundColor = palette.footerBackground,
                    horizontalStart = horizontalStart,
                    horizontalEnd = horizontalEnd,
                    verticalPadding = 20.dp,
                ) {
                    DeviceLine(state.device)
                }
            }
        }
    }
}

@Composable
private fun WideBody(
    listPadding: PaddingValues,
    horizontalStart: Dp,
    horizontalEnd: Dp,
    state: OverrideUiState,
    actions: OverrideActions,
    listState: LazyListState,
) {
    val palette = LocalApplePalette.current
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        state = listState,
        contentPadding = listPadding,
    ) {
        // Band 1: Parchment — Primary SIM + Target Configurator split
        item("wide-primary") {
            AppleTileBand(
                backgroundColor = palette.tileParchment,
                horizontalStart = horizontalStart,
                horizontalEnd = horizontalEnd,
                maxContentWidth = WideContentMaxWidth,
                modifier = Modifier.animateItem(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(BlockGap),
                    ) {
                        SimBlock(state = state, actions = actions)
                        if (state.selectedSim?.flags?.uncertain == true) {
                            HazardNote(text = stringResource(R.string.pending_state_warning))
                        } else if (state.selectedSim?.needsVerification != true) {
                            IdentityBlock(state = state, embeddedInDarkTile = false)
                        }
                    }
                    TargetBlock(
                        state = state,
                        actions = actions,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Band 2: Light — Side-by-side Override Layers
        item("wide-layers") {
            AppleTileBand(
                backgroundColor = palette.tileLight,
                horizontalStart = horizontalStart,
                horizontalEnd = horizontalEnd,
                maxContentWidth = WideContentMaxWidth,
                modifier = Modifier.animateItem(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    CountryLayer(
                        state = state,
                        actions = actions,
                        modifier = Modifier.weight(1f),
                    )
                    NetworkLayer(
                        state = state,
                        actions = actions,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Band 3: Dark Tile 2 — Target Apps
        item("wide-apps") {
            AppleTileBand(
                backgroundColor = palette.tileDark2,
                horizontalStart = horizontalStart,
                horizontalEnd = horizontalEnd,
                maxContentWidth = WideContentMaxWidth,
                modifier = Modifier.animateItem(),
            ) {
                TargetAppsBlock(state = state, actions = actions, onDarkSurface = true)
            }
        }

        // Band 4: Light — Result Panel
        item(WIDE_RESULT_ITEM_KEY) {
            AppleTileBand(
                backgroundColor = palette.tileLight,
                horizontalStart = horizontalStart,
                horizontalEnd = horizontalEnd,
                maxContentWidth = WideContentMaxWidth,
                modifier = Modifier.animateItem(),
            ) {
                ResultPanel(
                    result = state.result,
                    busy = state.busy,
                    onReportIssue = actions.onReportIssue,
                )
            }
        }

        // Band 5: Parchment Footer
        item("wide-device") {
            Column(modifier = Modifier.animateItem()) {
                HorizontalDivider(color = palette.hairline)
                AppleTileBand(
                    backgroundColor = palette.footerBackground,
                    horizontalStart = horizontalStart,
                    horizontalEnd = horizontalEnd,
                    verticalPadding = 20.dp,
                    maxContentWidth = WideContentMaxWidth,
                ) {
                    DeviceLine(state.device)
                }
            }
        }
    }
}

@Composable
private fun SimBlock(
    state: OverrideUiState,
    actions: OverrideActions,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SimSelector(
            sims = state.sims,
            slotCount = state.slotCount,
            selectedSubId = state.selectedSubId,
            scanError = state.simScanError,
            enabled = !state.isBusy,
            onSelect = actions.onSelectSim,
        )
        val sim = state.selectedSim
        if (sim != null && (sim.cardFingerprint == null || sim.needsVerification)) {
            HazardNote(text = stringResource(R.string.unverified_sim))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ApplePrimaryButton(
                    onClick = actions.onVerifySim,
                    enabled = !state.isBusy,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.verify_sim),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                if (sim.legacyRecovery) {
                    AppleTextActionButton(
                        onClick = actions.onForgetLegacy,
                        enabled = !state.isBusy,
                        destructive = true,
                    ) {
                        Text(
                            text = stringResource(R.string.forget_legacy),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        } else if (sim?.flags?.displayNamePending == true) {
            HazardNote(text = stringResource(R.string.saved_label_pending))
        }
    }
}

@Composable
private fun IdentityBlock(
    state: OverrideUiState,
    embeddedInDarkTile: Boolean,
    modifier: Modifier = Modifier,
) {
    val sim = state.selectedSim
    if (sim?.needsVerification == true || sim?.flags?.uncertain == true) return
    RealVersusDisguise(
        sim = state.selectedSim,
        targetMccMnc = state.mccMnc,
        targetCountryIso = state.countryIso,
        targetCarrierName = state.carrierName,
        countryLayerArmed = state.layers.appCountry,
        networkLayerArmed = state.layers.simIdentity,
        renameSim = state.layers.carrierNameOverride,
        embeddedInDarkTile = embeddedInDarkTile,
        modifier = modifier,
    )
}

@Composable
private fun TargetAppsBlock(
    state: OverrideUiState,
    actions: OverrideActions,
    onDarkSurface: Boolean,
    modifier: Modifier = Modifier,
) {
    TargetAppsPanel(
        apps = state.targetApps,
        wipeMode = state.wipeMode,
        relaunch = state.relaunchApps,
        enabled = !state.isBusy,
        onWipeModeChange = actions.onWipeModeChange,
        onRelaunchChange = actions.onRelaunchChange,
        onRun = actions.onRefreshApps,
        onChoose = actions.onChooseTargetApps,
        onDarkSurface = onDarkSurface,
        modifier = modifier,
    )
}

/** Shizuku status button rendered cleanly inside the Pure Black `global-nav` bar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShizukuButton(
    status: ShizukuStatus,
    onClick: () -> Unit,
) {
    val icon = rememberAppIcon(KnownPackages.SHIZUKU)
    val openLabel = stringResource(R.string.open_shizuku)
    val statusLabel = when (status) {
        ShizukuStatus.NotRunning -> stringResource(R.string.shizuku_not_running)
        is ShizukuStatus.Connected -> stringResource(
            R.string.shizuku_connected,
            status.uid,
            stringResource(
                if (status.granted) R.string.shizuku_granted else R.string.shizuku_not_granted
            ),
        )
        is ShizukuStatus.Unavailable -> stringResource(
            R.string.shizuku_unavailable,
            status.reason,
        )
    }
    val visual = when (status) {
        is ShizukuStatus.Connected -> when {
            !status.privileged -> ShizukuStatusVisual(Icons.Filled.Warning, AppleTokens.ErrorDark)
            !status.granted -> ShizukuStatusVisual(Icons.Filled.Lock, AppleTokens.WarningDark)
            else -> ShizukuStatusVisual(Icons.Filled.CheckCircle, AppleTokens.SuccessDark)
        }
        else -> ShizukuStatusVisual(Icons.Filled.Warning, AppleTokens.ErrorDark)
    }
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
            TooltipAnchorPosition.Below
        ),
        tooltip = { PlainTooltip { Text("$openLabel · $statusLabel") } },
        state = rememberTooltipState(),
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(44.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "$openLabel - $statusLabel"
                },
        ) {
            Box(
                modifier = Modifier.size(28.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (icon != null) {
                    Image(
                        bitmap = icon,
                        contentDescription = null,
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(5.dp)),
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(13.dp)
                        .clip(CircleShape)
                        .background(AppleTokens.SurfaceBlack)
                        .padding(1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = null,
                        tint = visual.tint,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

private data class ShizukuStatusVisual(val icon: ImageVector, val tint: Color)

@Composable
private fun OverflowMenu(state: OverrideUiState, actions: OverrideActions) {
    var expanded by remember { mutableStateOf(false) }
    val palette = LocalApplePalette.current
    val menuBg = if (palette.isDark) AppleTokens.SurfaceTile1 else AppleTokens.Canvas
    val menuInk = palette.ink
    val errorInk = MaterialTheme.colorScheme.error

    IconButton(
        onClick = { expanded = true },
        modifier = Modifier.size(44.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.MoreVert,
            contentDescription = stringResource(R.string.more_options),
            tint = Color.White,
            modifier = Modifier.size(20.dp),
        )
    }
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
        modifier = Modifier.widthIn(min = 240.dp, max = 340.dp),
        shape = RoundedCornerShape(AppleTokens.RadiusLg),
        containerColor = menuBg,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, palette.hairline),
    ) {
        DropdownMenuItem(
            onClick = {
                expanded = false
                actions.onRescan()
            },
            text = { Text(stringResource(R.string.menu_rescan_sims), color = menuInk) },
            leadingIcon = {
                Icon(Icons.Filled.Refresh, contentDescription = null, tint = menuInk)
            },
            enabled = !state.isBusy,
        )
        DropdownMenuItem(
            onClick = {
                expanded = false
                actions.onOpenLanguageSettings()
            },
            text = { Text(stringResource(R.string.menu_app_language), color = menuInk) },
            leadingIcon = {
                Icon(Icons.Filled.Settings, contentDescription = null, tint = menuInk)
            },
            enabled = !state.isBusy,
        )
        DropdownMenuItem(
            onClick = {
                expanded = false
                actions.onOpenGitHub()
            },
            text = { Text(stringResource(R.string.menu_github_project), color = menuInk) },
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_github),
                    contentDescription = null,
                    tint = menuInk,
                )
            },
            enabled = !state.isBusy,
        )
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            color = palette.hairline,
        )
        DropdownMenuItem(
            onClick = {
                expanded = false
                actions.onClearAll()
            },
            text = {
                Text(
                    text = stringResource(R.string.menu_clear_all),
                    color = if (state.canClearAll) errorInk else palette.inkMuted.copy(alpha = 0.45f),
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = null,
                    tint = if (state.canClearAll) errorInk else palette.inkMuted.copy(alpha = 0.45f),
                )
            },
            enabled = state.canClearAll,
        )
    }
}

@Composable
private fun TargetBlock(
    state: OverrideUiState,
    actions: OverrideActions,
    modifier: Modifier = Modifier,
) {
    val palette = LocalApplePalette.current
    var customExpanded by rememberSaveable { mutableStateOf(state.preset == null) }
    val interactionSource = rememberCardInteractionSource()
    val quickPicks = remember(state.recentPresetIds) { state.quickPicks }
    val fieldShape = RoundedCornerShape(AppleTokens.RadiusMd)
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.primaryFocus,
        unfocusedBorderColor = palette.hairline,
        focusedLabelColor = if (palette.isDark) palette.primaryOnDark else palette.primary,
        unfocusedLabelColor = palette.inkMuted,
        focusedTextColor = palette.ink,
        unfocusedTextColor = palette.ink,
        cursorColor = palette.primaryFocus,
    )

    Column(modifier = modifier) {
        MicroLabel(stringResource(R.string.label_pretend_to_be))
        Spacer(Modifier.height(10.dp))
        PresetField(
            preset = state.preset,
            enabled = !state.isBusy,
            onSelect = {
                customExpanded = false
                actions.onSelectPreset(it)
            },
        )
        Spacer(Modifier.height(12.dp))
        QuickPickRow(
            quickPicks = quickPicks,
            selectedId = state.presetId,
            enabled = !state.isBusy,
            onSelect = {
                customExpanded = false
                actions.onSelectPreset(it)
            },
        )
        Spacer(Modifier.height(14.dp))
        AppleUtilityCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .cardHeaderClick(interactionSource) { customExpanded = !customExpanded }
                    .semantics(mergeDescendants = true) {}
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.preset_custom),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.ink,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = listOf(
                            stringResource(R.string.mcc_mnc),
                            stringResource(R.string.country_iso),
                            stringResource(R.string.carrier_name),
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkMuted,
                    )
                }
                Spacer(Modifier.width(10.dp))
                DisclosureChevron(
                    expanded = customExpanded,
                    tint = palette.inkMuted,
                    onToggle = { customExpanded = !customExpanded },
                )
            }
            AnimatedVisibility(
                visible = customExpanded,
                enter = fadeIn(animationSpec = AppleMotionFast) + expandVertically(),
                exit = fadeOut(animationSpec = AppleMotionFast) + shrinkVertically(),
            ) {
                Column(
                    modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HorizontalDivider(color = palette.hairline)
                    Spacer(Modifier.height(2.dp))
                    OutlinedTextField(
                        value = state.countryIso,
                        onValueChange = actions.onCountryIsoChange,
                        isError = state.layers.appCountry && !COUNTRY_ISO_REGEX.matches(state.countryIso),
                        enabled = !state.isBusy && state.supportsCountry,
                        singleLine = true,
                        shape = fieldShape,
                        colors = textFieldColors,
                        label = { Text(stringResource(R.string.country_iso)) },
                        supportingText = { Text(stringResource(R.string.country_iso_hint)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.mccMnc,
                        onValueChange = actions.onMccMncChange,
                        isError = state.layers.simIdentity && !isValidMccMnc(state.mccMnc),
                        enabled = !state.isBusy,
                        singleLine = true,
                        shape = fieldShape,
                        colors = textFieldColors,
                        label = { Text(stringResource(R.string.mcc_mnc)) },
                        supportingText = { Text(stringResource(R.string.mcc_mnc_hint)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.carrierName,
                        onValueChange = actions.onCarrierNameChange,
                        isError = (state.layers.simIdentity || state.layers.appCountry && state.layers.carrierNameOverride) &&
                            state.carrierName.isBlank(),
                        enabled = !state.isBusy,
                        singleLine = true,
                        shape = fieldShape,
                        colors = textFieldColors,
                        label = { Text(stringResource(R.string.carrier_name)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun CountryLayer(
    state: OverrideUiState,
    actions: OverrideActions,
    modifier: Modifier = Modifier,
) {
    val sim = state.selectedSim
    val palette = LocalApplePalette.current
    LayerSection(
        title = stringResource(R.string.country_layer_title),
        subtitle = listOf(
            stringResource(if (state.supportsCountry) R.string.country_layer_subtitle else R.string.country_api_requirement),
            state.countryIso.uppercase(),
        ).filter { it.isNotBlank() }.joinToString(" · "),
        enabled = state.layers.appCountry,
        applied = sim?.flags?.appCountry == true && !sim.flags.appCountryPending,
        accent = palette.primaryFocus,
        controlsEnabled = !state.isBusy && state.supportsCountry,
        onEnabledChange = actions.onAppCountryLayerChange,
        modifier = modifier,
        readerPackages = KnownPackages.COUNTRY_READERS,
        liveButDisarmedText = stringResource(R.string.layer_still_live),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = state.layers.carrierNameOverride,
                    enabled = !state.isBusy,
                    role = Role.Checkbox,
                    onValueChange = actions.onCarrierNameOverrideChange,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = state.layers.carrierNameOverride,
                onCheckedChange = null,
                enabled = !state.isBusy,
                colors = CheckboxDefaults.colors(
                    checkedColor = palette.primary,
                    uncheckedColor = palette.hairline,
                    checkmarkColor = Color.White,
                ),
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = stringResource(R.string.rename_sim_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.ink,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.rename_sim_summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkMuted,
                )
            }
        }
        AnimatedVisibility(
            visible = state.layers.simIdentity || sim?.simLayerLive == true,
            enter = fadeIn(animationSpec = AppleMotionFast) + expandVertically(),
            exit = fadeOut(animationSpec = AppleMotionFast) + shrinkVertically(),
        ) {
            Column {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.country_network_trigger_warning),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun NetworkLayer(
    state: OverrideUiState,
    actions: OverrideActions,
    modifier: Modifier = Modifier,
) {
    val sim = state.selectedSim
    val palette = LocalApplePalette.current
    LayerSection(
        title = stringResource(R.string.network_layer_title),
        subtitle = listOf(
            stringResource(R.string.network_layer_subtitle),
            state.mccMnc,
        ).filter { it.isNotBlank() }.joinToString(" · "),
        enabled = state.layers.simIdentity,
        applied = sim?.flags?.simIdentity == true && !sim.flags.simPending,
        accent = palette.primaryFocus,
        controlsEnabled = !state.isBusy,
        onEnabledChange = actions.onSimIdentityLayerChange,
        modifier = modifier,
        readerPackages = KnownPackages.NETWORK_READERS,
        liveButDisarmedText = stringResource(R.string.layer_still_live),
    ) {
        val notReady = sim != null && !sim.isReady
        var lastNotReady by remember { mutableStateOf<Pair<Int, Int>?>(null) }
        if (notReady) lastNotReady = sim.slotIndex to sim.simState
        AnimatedVisibility(
            visible = notReady,
            enter = fadeIn(animationSpec = AppleMotionFast) + expandVertically(),
            exit = fadeOut(animationSpec = AppleMotionFast) + shrinkVertically(),
        ) {
            lastNotReady?.let { (slotIndex, simState) ->
                Column {
                    Text(
                        text = stringResource(
                            R.string.network_not_ready,
                            stringResource(R.string.sim_number, slotIndex + 1),
                            stringResource(SimInfo.simStateNameRes(simState)),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
        Text(
            text = stringResource(R.string.network_reconnect_warning),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

/**
 * DESIGN-apple `floating-sticky-bar`: edge-to-edge translucent parchment bottom bar with a crisp
 * 1dp top hairline and the two signature pill CTAs (`button-primary` + `button-secondary-pill`).
 */
@Composable
private fun ActionBar(
    state: OverrideUiState,
    actions: OverrideActions,
) {
    val palette = LocalApplePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.stickyBarBackground)
            .navigationBarsPadding()
            .imePadding(),
    ) {
        HorizontalDivider(color = palette.hairline)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            val busy = state.busy
            var lastBusy by remember { mutableStateOf<BusyState?>(null) }
            if (busy != null) lastBusy = busy
            Crossfade(
                targetState = busy == null,
                animationSpec = AppleMotionFast,
                label = "actionBar",
                modifier = Modifier
                    .widthIn(max = WideContentMaxWidth)
                    .fillMaxWidth(),
            ) { idle ->
                if (idle) {
                    val live = state.selectedSim?.flags?.any == true
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val applyLabel = stringResource(
                            if (live) R.string.action_update_disguise
                            else R.string.action_start_disguise
                        )
                        val restoreLabel = stringResource(
                            if (live) R.string.action_end_restore
                            else R.string.action_restore_saved
                        )
                        if (live) {
                            AppleSecondaryPillButton(
                                onClick = actions.onApply,
                                enabled = state.canApply,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = applyLabel,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            ApplePrimaryButton(
                                onClick = actions.onRestore,
                                enabled = state.canRestore,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = restoreLabel,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        } else {
                            ApplePrimaryButton(
                                onClick = actions.onApply,
                                enabled = state.canApply,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = applyLabel,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            AppleSecondaryPillButton(
                                onClick = actions.onRestore,
                                enabled = state.canRestore,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = restoreLabel,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                } else {
                    lastBusy?.let { BusyBar(busy = it, onCancel = actions.onCancel) }
                }
            }
        }
    }
}

@Composable
private fun BusyBar(busy: BusyState, onCancel: () -> Unit) {
    val stages = OverrideRepository.Stage.entries
    val step = stages.indexOf(busy.stage) + 1
    val palette = LocalApplePalette.current
    val accent = if (palette.isDark) palette.primaryOnDark else palette.primary
    val progress by animateFloatAsState(
        targetValue = step.toFloat() / stages.size,
        animationSpec = AppleMotionStandard,
        label = "busyProgress",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = accent,
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(
                    R.string.busy_step,
                    step,
                    stages.size,
                    stringResource(busy.labelRes),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.ink,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (busy.cancellable) {
                AppleTextActionButton(
                    onClick = onCancel,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape),
            color = accent,
            trackColor = palette.hairline,
            strokeCap = StrokeCap.Round,
            drawStopIndicator = {},
        )
    }
}

@Composable
private fun DeviceLine(device: DeviceInfo, modifier: Modifier = Modifier) {
    val palette = LocalApplePalette.current
    Text(
        modifier = modifier,
        text = stringResource(
            R.string.device_line,
            device.manufacturer,
            device.model,
            device.apiLevel,
            device.appVersion,
        ),
        style = MaterialTheme.typography.labelSmall,
        color = palette.footerInk,
    )
}
