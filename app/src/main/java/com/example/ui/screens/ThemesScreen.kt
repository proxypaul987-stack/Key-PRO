package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.prefs.KeyHeightPreset
import com.example.data.prefs.KeyProSettings
import com.example.data.theme.KeyboardTheme
import com.example.data.theme.KeyboardThemes
import com.example.ui.KeyProViewModel

@Composable
fun ThemesScreen(
    viewModel: KeyProViewModel,
    settings: KeyProSettings,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Keyboard Themes (${KeyboardThemes.all.size} Default)",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Tap any theme to apply instantaneously to Key PRO.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        val chunked = KeyboardThemes.all.chunked(2)
        items(chunked.size) { rowIndex ->
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                chunked[rowIndex].forEach { theme ->
                    ThemePreviewCard(
                        preset = theme,
                        selected = settings.themeId == theme.id,
                        onSelect = { viewModel.setTheme(theme.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (chunked[rowIndex].size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            Card(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Feel & Performance",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    SettingToggleRow(
                        title = "Show Key Borders",
                        subtitle = "Crisp keycap outlines",
                        checked = settings.showKeyBorders,
                        onCheckedChange = viewModel::setShowKeyBorders
                    )
                    SettingToggleRow(
                        title = "Number Row",
                        subtitle = "Always show 1–0 row above letters",
                        checked = settings.showNumberRow,
                        onCheckedChange = viewModel::setShowNumberRow
                    )
                    SettingToggleRow(
                        title = "Phonetic Hints on Keys",
                        subtitle = "Show subtle বাংলা hints on English keys",
                        checked = settings.showPhoneticHints,
                        onCheckedChange = viewModel::setShowPhoneticHints
                    )
                    SettingToggleRow(
                        title = "Haptic Vibration",
                        subtitle = "Ultra-crisp tap vibration",
                        checked = settings.hapticFeedback,
                        onCheckedChange = viewModel::setHapticFeedback
                    )
                    SettingToggleRow(
                        title = "Key Click Sound",
                        subtitle = "System audio feedback on tap",
                        checked = settings.soundFeedback,
                        onCheckedChange = viewModel::setSoundFeedback
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Keyboard Height", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KeyHeightPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = settings.keyHeightPreset == preset,
                                onClick = { viewModel.setKeyHeightPreset(preset) },
                                label = { Text(preset.label) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(
    preset: KeyboardTheme,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .testTag("theme_card_${preset.id}")
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(preset.backgroundColor, preset.backgroundSecondaryColor)
                )
            )
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) preset.accentKeyColor else preset.borderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onSelect)
            .padding(12.dp)
    ) {
        // Mini keyboard key row visual
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("ক", "খ", "A", "B").forEach { glyph ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(26.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(preset.keyColor)
                        .border(0.6.dp, preset.borderColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = glyph, color = preset.keyTextColor, fontSize = 11.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(0.8f)
                    .height(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(preset.specialKeyColor)
            )
            Box(
                modifier = Modifier
                    .weight(2.2f)
                    .height(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(preset.keyColor)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(preset.accentKeyColor)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = preset.name,
                    color = preset.keyTextColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = preset.tagline,
                    color = preset.secondaryLabelColor,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(preset.accentKeyColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = preset.accentKeyTextColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
