package com.riteldevelopment.carriertestoverride.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.riteldevelopment.carriertestoverride.R
import com.riteldevelopment.carriertestoverride.ui.RegionPreset
import com.riteldevelopment.carriertestoverride.ui.RegionPresets
import com.riteldevelopment.carriertestoverride.ui.theme.AppleTokens
import com.riteldevelopment.carriertestoverride.ui.theme.LocalApplePalette
import com.riteldevelopment.carriertestoverride.ui.theme.TabularFigures
import java.util.Locale

/**
 * Current region preset trigger styled as an Apple `store-utility-card` (18dp radius, 1dp hairline).
 */
@Composable
fun PresetField(
    preset: RegionPreset?,
    enabled: Boolean,
    onSelect: (RegionPreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    var picking by remember { mutableStateOf(false) }
    val palette = LocalApplePalette.current
    val locale = LocalConfiguration.current.locales[0]
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(AppleTokens.RadiusLg)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .applePressScale(interaction, enabled, pressedScale = 0.98f)
            .clip(shape)
            .background(palette.cardBackground)
            .border(1.dp, palette.hairline, shape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interaction,
                indication = null,
                onClick = { picking = true },
            )
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = preset?.let { "${it.flag} ${it.displayCountry(locale)} · ${it.carrier}" }
                    ?: stringResource(R.string.preset_custom),
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) palette.ink else palette.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = preset?.let {
                    "${it.countryIso.uppercase(Locale.ROOT)} · ${it.mccMnc}"
                } ?: stringResource(R.string.preset_edited_by_hand),
                style = MaterialTheme.typography.bodyMedium.merge(TabularFigures),
                color = palette.inkMuted,
                maxLines = 1,
            )
        }
        Spacer(Modifier.width(12.dp))
        Icon(
            imageVector = Icons.Filled.KeyboardArrowDown,
            contentDescription = stringResource(R.string.preset_choose_region),
            tint = if (palette.isDark) palette.primaryOnDark else palette.primary,
            modifier = Modifier.size(22.dp),
        )
    }

    if (picking) {
        PresetPickerDialog(
            selectedId = preset?.id,
            onDismiss = { picking = false },
            onPick = {
                picking = false
                onSelect(it)
            },
        )
    }
}

@Composable
private fun PresetPickerDialog(
    selectedId: String?,
    onDismiss: () -> Unit,
    onPick: (RegionPreset) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val locale = LocalConfiguration.current.locales[0]
    val results = remember(query, locale) { RegionPresets.search(query, locale) }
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
                text = stringResource(R.string.preset_choose_region),
                style = MaterialTheme.typography.titleLarge,
                color = palette.ink,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(14.dp))
            AppleSearchInput(
                value = query,
                onValueChange = { query = it },
                placeholder = stringResource(R.string.preset_search_label),
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = palette.hairline)

            if (results.isEmpty()) {
                Text(
                    text = stringResource(R.string.preset_no_match),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkMuted,
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .heightIn(max = 420.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                itemsIndexed(results, key = { _, item -> item.id }) { index, preset ->
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            color = palette.hairline.copy(alpha = 0.6f),
                        )
                    }
                    PresetRow(
                        preset = preset,
                        locale = locale,
                        selected = preset.id == selectedId,
                        onClick = { onPick(preset) },
                    )
                }
            }

            HorizontalDivider(color = palette.hairline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                AppleTextActionButton(onClick = onDismiss) {
                    Text(
                        text = stringResource(R.string.action_close),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetRow(
    preset: RegionPreset,
    locale: Locale,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalApplePalette.current
    val accent = if (palette.isDark) palette.primaryOnDark else palette.primary
    val rowBg = if (selected) accent.copy(alpha = 0.08f) else palette.cardBackground.copy(alpha = 0f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = preset.flag,
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = preset.carrier,
                style = MaterialTheme.typography.titleMedium,
                color = palette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = preset.displayCountry(locale),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = preset.mccMnc,
                style = MaterialTheme.typography.bodyMedium.merge(TabularFigures),
                color = palette.ink,
            )
            Text(
                text = preset.countryIso.uppercase(Locale.ROOT),
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkMuted,
            )
        }
        if (selected) {
            Spacer(Modifier.width(10.dp))
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
