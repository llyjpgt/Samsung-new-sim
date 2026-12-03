package com.riteldevelopment.carriertestoverride.ui.components

import android.icu.text.ListFormatter
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.riteldevelopment.carriertestoverride.R
import com.riteldevelopment.carriertestoverride.data.SimInfo
import com.riteldevelopment.carriertestoverride.data.TargetApp
import com.riteldevelopment.carriertestoverride.ui.DialogRequest
import com.riteldevelopment.carriertestoverride.ui.theme.AppleTokens
import com.riteldevelopment.carriertestoverride.ui.theme.LocalApplePalette

/**
 * Confirmation modals styled in Apple's crisp 18dp modal language: pure white/dark container,
 * zero heavy tonal tint, Action Blue primary/text actions, and clear destructive styling.
 */
@Composable
fun OverrideDialogs(
    dialog: DialogRequest?,
    targetAppsAreDefault: Boolean,
    onDismiss: () -> Unit,
    onConfirmRestore: (SimInfo) -> Unit,
    onConfirmClearAll: (SimInfo) -> Unit,
    onConfirmDialog: (DialogRequest) -> Unit,
    onConfirmWipeData: (List<TargetApp>) -> Unit,
    onToggleTargetApp: (String) -> Unit,
    onConfirmTargetApps: (DialogRequest.ChooseTargetApps) -> Unit,
    onResetTargetApps: () -> Unit,
) {
    when (dialog) {
        null -> Unit

        is DialogRequest.ChooseTargetApps -> TargetAppPickerDialog(
            request = dialog,
            showReset = !targetAppsAreDefault,
            onToggle = onToggleTargetApp,
            onConfirm = onConfirmTargetApps,
            onReset = onResetTargetApps,
            onDismiss = onDismiss,
        )

        is DialogRequest.ApplyCountry -> {
            val slot = stringResource(R.string.sim_number, dialog.sim.slotIndex + 1)
            AppleAlertModal(
                title = stringResource(R.string.dialog_apply_country_title, slot),
                body = stringResource(R.string.dialog_apply_country_body, slot),
                confirmLabel = stringResource(R.string.action_apply),
                destructive = false,
                onDismiss = onDismiss,
                onConfirm = { onConfirmDialog(dialog) },
            )
        }

        is DialogRequest.RestoreCountry -> {
            val slot = stringResource(R.string.sim_number, dialog.sim.slotIndex + 1)
            AppleAlertModal(
                title = stringResource(R.string.dialog_restore_country_title, slot),
                body = stringResource(R.string.dialog_apply_country_body, slot),
                confirmLabel = stringResource(R.string.action_restore_now),
                destructive = false,
                onDismiss = onDismiss,
                onConfirm = { onConfirmDialog(dialog) },
            )
        }

        is DialogRequest.ForgetLegacy -> {
            val slot = stringResource(R.string.sim_number, dialog.sim.slotIndex + 1)
            AppleAlertModal(
                title = stringResource(R.string.forget_legacy),
                body = stringResource(R.string.forget_legacy_body, slot),
                confirmLabel = stringResource(R.string.forget_legacy),
                destructive = true,
                onDismiss = onDismiss,
                onConfirm = { onConfirmDialog(dialog) },
            )
        }

        is DialogRequest.RestoreWithoutMarkers -> {
            val sim = dialog.sim
            val slot = stringResource(R.string.sim_number, sim.slotIndex + 1)
            AppleAlertModal(
                title = stringResource(R.string.dialog_restore_without_markers_title),
                body = "$slot\n${stringResource(R.string.dialog_restore_without_markers_body)}",
                confirmLabel = stringResource(R.string.dialog_restore_anyway),
                destructive = false,
                onDismiss = onDismiss,
                onConfirm = { onConfirmRestore(sim) },
            )
        }

        is DialogRequest.ConfirmClearAll -> {
            val sim = dialog.sim
            AppleAlertModal(
                title = stringResource(R.string.dialog_clear_all_title),
                body = clearAllDialogBody(sim).text,
                confirmLabel = stringResource(R.string.action_clear),
                destructive = true,
                onDismiss = onDismiss,
                onConfirm = { onConfirmClearAll(sim) },
            )
        }

        is DialogRequest.ConfirmWipeData -> {
            val apps = dialog.apps
            AppleAlertModal(
                title = stringResource(R.string.dialog_erase_data_title),
                body = stringResource(
                    R.string.dialog_erase_data_body,
                    ListFormatter.getInstance(LocalConfiguration.current.locales[0])
                        .format(apps.map { "${it.label} (${it.packageName})" }),
                ),
                confirmLabel = stringResource(R.string.action_erase),
                destructive = true,
                onDismiss = onDismiss,
                onConfirm = { onConfirmWipeData(apps) },
            )
        }
    }
}

@Composable
private fun clearAllDialogBody(sim: SimInfo): AnnotatedString =
    AnnotatedString(stringResource(R.string.dialog_clear_all_body, sim.subId))

@Composable
private fun AppleAlertModal(
    title: String,
    body: String,
    confirmLabel: String,
    destructive: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val palette = LocalApplePalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(AppleTokens.RadiusLg),
        containerColor = if (palette.isDark) AppleTokens.SurfaceTile1 else AppleTokens.Canvas,
        tonalElevation = 0.dp,
        titleContentColor = palette.ink,
        textContentColor = palette.inkSecondary,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            AppleTextActionButton(
                onClick = onConfirm,
                destructive = destructive,
            ) {
                Text(
                    text = confirmLabel,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
        dismissButton = {
            AppleTextActionButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
    )
}
