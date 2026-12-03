package com.riteldevelopment.carriertestoverride.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.riteldevelopment.carriertestoverride.R
import com.riteldevelopment.carriertestoverride.data.TargetApp
import com.riteldevelopment.carriertestoverride.ui.DialogRequest
import com.riteldevelopment.carriertestoverride.ui.theme.AppleTokens
import com.riteldevelopment.carriertestoverride.ui.theme.LocalApplePalette
import java.util.Locale

/** Shared icon size for picker rows and target-apps panel rows. */
val AppIconSize = 28.dp

@Composable
fun AppIcon(packageName: String, modifier: Modifier = Modifier) {
    val icon = rememberAppIcon(packageName)
    val shape = RoundedCornerShape(AppleTokens.RadiusSm)
    val loaded by animateFloatAsState(
        targetValue = if (icon == null) 0f else 1f,
        animationSpec = AppleMotionFast,
        label = "appIconFade",
    )
    val palette = LocalApplePalette.current
    val placeholder = if (palette.isDark) AppleTokens.SurfaceTile2 else AppleTokens.DividerSoft
    Box(
        modifier = modifier
            .size(AppIconSize)
            .clip(shape)
            .background(placeholder.copy(alpha = placeholder.alpha * (1f - loaded).coerceIn(0f, 1f))),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = null,
                alpha = loaded.coerceIn(0f, 1f),
                modifier = Modifier.size(AppIconSize),
            )
        }
    }
}

@Composable
fun TargetAppPickerDialog(
    request: DialogRequest.ChooseTargetApps,
    showReset: Boolean,
    onToggle: (String) -> Unit,
    onConfirm: (DialogRequest.ChooseTargetApps) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val results = remember(query, request.available) {
        if (query.isBlank()) {
            request.available
        } else {
            val needle = query.trim().lowercase(Locale.ROOT)
            request.available.filter {
                it.label.lowercase(Locale.ROOT).contains(needle) ||
                    it.packageName.lowercase(Locale.ROOT).contains(needle)
            }
        }
    }
    val palette = LocalApplePalette.current
    val shape = RoundedCornerShape(AppleTokens.RadiusLg)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(if (palette.isDark) AppleTokens.SurfaceTile1 else AppleTokens.Canvas)
                .border(1.dp, palette.hairline, shape)
                .padding(top = 20.dp),
        ) {
            Text(
                text = stringResource(R.string.target_app_picker_title),
                modifier = Modifier.padding(horizontal = 20.dp),
                style = MaterialTheme.typography.titleLarge,
                color = palette.ink,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = selectionSummary(request),
                modifier = Modifier.padding(horizontal = 20.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.inkMuted,
            )
            Spacer(Modifier.height(14.dp))

            AppleSearchInput(
                value = query,
                onValueChange = { query = it },
                placeholder = stringResource(R.string.target_app_search),
                enabled = !request.loading,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = palette.hairline)

            if (request.loading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = if (palette.isDark) palette.primaryOnDark else palette.primary,
                    )
                    Text(
                        text = stringResource(R.string.target_app_loading),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkMuted,
                    )
                }
            } else if (results.isEmpty()) {
                Text(
                    text = stringResource(R.string.target_app_no_match),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkMuted,
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .heightIn(max = 380.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                itemsIndexed(results, key = { _, app -> app.packageName }) { index, app ->
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            color = palette.hairline.copy(alpha = 0.6f),
                        )
                    }
                    AppPickerRow(
                        app = app,
                        checked = app.packageName in request.selected,
                        onToggle = { onToggle(app.packageName) },
                    )
                }
            }

            HorizontalDivider(color = palette.hairline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
            ) {
                if (showReset) {
                    AppleTextActionButton(onClick = onReset) {
                        Text(
                            text = stringResource(R.string.action_reset),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                }
                AppleTextActionButton(onClick = onDismiss) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                ApplePrimaryButton(
                    onClick = { onConfirm(request) },
                    enabled = !request.loading,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.action_save),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun selectionSummary(request: DialogRequest.ChooseTargetApps): String = when {
    request.loading -> stringResource(R.string.target_apps_loading_summary)
    request.selected.isEmpty() -> stringResource(R.string.target_apps_empty_summary)
    else -> pluralStringResource(
        R.plurals.target_apps_selected_summary,
        request.selected.size,
        request.selected.size,
    )
}

@Composable
private fun AppPickerRow(
    app: TargetApp,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    val palette = LocalApplePalette.current
    val accent = if (palette.isDark) palette.primaryOnDark else palette.primary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = { onToggle() },
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(app.packageName)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.label,
                style = MaterialTheme.typography.titleMedium,
                color = if (app.installed) palette.ink else palette.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (app.installed) app.packageName else {
                    stringResource(R.string.target_app_not_installed, app.packageName)
                },
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(12.dp))
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            colors = CheckboxDefaults.colors(
                checkedColor = palette.primary,
                uncheckedColor = palette.hairline,
                checkmarkColor = Color.White,
            ),
        )
    }
}
