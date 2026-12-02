package com.example.ime.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.clipboard.ClipboardEntry
import com.example.data.clipboard.ClipboardHistoryManager
import com.example.data.emoji.EmojiCatalog
import com.example.data.emoji.EmojiCategory
import com.example.data.giphy.GiphyLoadState
import com.example.data.prefs.KeyProPreferences
import com.example.data.prefs.KeyProSettings
import com.example.data.sticker.StickerCatalog
import com.example.data.theme.KeyboardTheme
import com.example.data.theme.KeyboardThemes
import com.example.engine.KeyActionType
import com.example.engine.KeySpec
import com.example.ime.KeyProImeService
import com.example.ime.KeyboardPanel
import java.io.File

@Composable
fun RichPanelHost(
    service: KeyProImeService,
    theme: KeyboardTheme,
    settings: KeyProSettings,
    clipboardEntries: List<ClipboardEntry>,
    preferences: KeyProPreferences,
    clipboardManager: ClipboardHistoryManager
) {
    val panelHeight = if (service.searchActive) 176.dp else 260.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(panelHeight)
    ) {
        when (service.activePanel) {
            KeyboardPanel.EMOJI -> EmojiPanel(
                service = service,
                theme = theme,
                recentEmojis = settings.recentEmojis
            )
            KeyboardPanel.KITCHEN -> EmojiKitchenPanel(
                service = service,
                theme = theme
            )
            KeyboardPanel.STICKERS -> StickersPanel(
                service = service,
                theme = theme,
                customStickerPaths = settings.customStickerPaths
            )
            KeyboardPanel.GIPHY -> GiphyPanel(
                service = service,
                theme = theme
            )
            KeyboardPanel.CLIPBOARD -> ClipboardPanel(
                service = service,
                theme = theme,
                entries = clipboardEntries,
                clipboardManager = clipboardManager
            )
            KeyboardPanel.THEMES -> QuickThemePanel(
                service = service,
                theme = theme,
                selectedThemeId = settings.themeId,
                preferences = preferences
            )
            KeyboardPanel.TYPING -> {}
        }
    }
}

@Composable
private fun PanelHeaderSearch(
    title: String,
    placeholder: String,
    searchActive: Boolean,
    searchQuery: String,
    theme: KeyboardTheme,
    onBack: () -> Unit,
    onActivateSearch: () -> Unit,
    onClearSearch: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(theme.keyColor)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back to keyboard",
                tint = theme.keyTextColor,
                modifier = Modifier.size(18.dp)
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .height(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(theme.keyColor)
                .then(
                    if (searchActive) Modifier.border(1.dp, theme.accentKeyColor, RoundedCornerShape(10.dp))
                    else Modifier
                )
                .clickable { onActivateSearch() }
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = theme.accentKeyColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = when {
                    searchQuery.isNotEmpty() -> "$searchQuery|"
                    searchActive -> placeholder
                    else -> "$title — $placeholder"
                },
                color = if (searchQuery.isNotEmpty()) theme.keyTextColor else theme.secondaryLabelColor,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (searchQuery.isNotEmpty() || searchActive) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = "Clear search",
                    tint = theme.secondaryLabelColor,
                    modifier = Modifier
                        .size(16.dp)
                        .clickable(onClick = onClearSearch)
                )
            }
        }

        trailing?.invoke()
    }
}

@Composable
private fun EmojiPanel(
    service: KeyProImeService,
    theme: KeyboardTheme,
    recentEmojis: List<String>
) {
    var selectedCategory by remember { mutableStateOf(EmojiCategory.SMILEYS) }
    val emojis = remember(service.searchQuery, selectedCategory, recentEmojis) {
        if (service.searchQuery.isNotBlank()) {
            EmojiCatalog.search(service.searchQuery).map { it.unicode }
        } else if (selectedCategory == EmojiCategory.RECENT) {
            recentEmojis
        } else {
            EmojiCatalog.all.filter { it.category == selectedCategory }.map { it.unicode }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PanelHeaderSearch(
            title = "Emoji",
            placeholder = "Search (love, হাসি, fire...)",
            searchActive = service.searchActive,
            searchQuery = service.searchQuery,
            theme = theme,
            onBack = { service.openPanel(KeyboardPanel.TYPING) },
            onActivateSearch = { service.toggleSearchInPanel(true) },
            onClearSearch = {
                if (service.searchQuery.isNotEmpty()) service.clearSearchQuery()
                else service.toggleSearchInPanel(false)
            },
            trailing = {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(theme.specialKeyColor)
                        .clickable { service.onKeyPressed(KeySpec("⌫", action = KeyActionType.BACKSPACE)) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = "Backspace",
                        tint = theme.keyTextColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        )

        if (service.searchQuery.isBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EmojiCategory.entries.forEach { cat ->
                    val selected = cat == selectedCategory
                    Text(
                        text = "${cat.icon} ${cat.label}",
                        color = if (selected) theme.accentKeyTextColor else theme.keyTextColor,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) theme.accentKeyColor else theme.keyColor)
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (emojis.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No matching emojis found",
                    color = theme.secondaryLabelColor,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 42.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(emojis) { emoji ->
                    Box(
                        modifier = Modifier
                            .height(42.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { service.commitEmoji(emoji) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 24.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmojiKitchenPanel(
    service: KeyProImeService,
    theme: KeyboardTheme
) {
    var leftEmoji by remember { mutableStateOf("😍") }
    var rightEmoji by remember { mutableStateOf("🔥") }
    val previewUrls = remember(leftEmoji, rightEmoji) {
        EmojiCatalog.buildCandidateKitchenUrls(leftEmoji, rightEmoji)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(theme.keyColor)
                    .clickable { service.openPanel(KeyboardPanel.TYPING) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ArrowBack, "Back", tint = theme.keyTextColor, modifier = Modifier.size(18.dp))
            }
            Text(
                text = "Emoji Kitchen",
                color = theme.keyTextColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            // Live Mixer Preview Pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(theme.accentKeyColor.copy(alpha = 0.2f))
                    .border(1.dp, theme.accentKeyColor, RoundedCornerShape(12.dp))
                    .clickable { service.sendKitchenMashup(leftEmoji, rightEmoji) }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = "$leftEmoji + $rightEmoji", fontSize = 15.sp)
                AsyncImage(
                    model = previewUrls.firstOrNull(),
                    contentDescription = "Kitchen Preview",
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    text = "Send",
                    color = theme.accentKeyColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Two horizontal ingredient rows (Left + Right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            EmojiCatalog.kitchenBases.forEach { (emoji, _) ->
                val selected = emoji == leftEmoji
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) theme.accentKeyColor else theme.keyColor)
                        .clickable { leftEmoji = emoji },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 18.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            EmojiCatalog.kitchenBases.reversed().forEach { (emoji, _) ->
                val selected = emoji == rightEmoji
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) theme.accentKeyColor else theme.keyColor)
                        .clickable { rightEmoji = emoji },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 18.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Popular Mashups (Tap to Send)",
            color = theme.secondaryLabelColor,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 10.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(EmojiCatalog.featuredKitchenRecipes) { recipe ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(theme.keyColor)
                        .clickable { service.sendKitchenRecipe(recipe) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AsyncImage(
                        model = recipe.gstaticUrl,
                        contentDescription = recipe.title,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "${recipe.left}+${recipe.right}",
                        fontSize = 10.sp,
                        color = theme.secondaryLabelColor
                    )
                }
            }
        }
    }
}

@Composable
private fun StickersPanel(
    service: KeyProImeService,
    theme: KeyboardTheme,
    customStickerPaths: List<String>
) {
    val stickers = remember(service.searchQuery) {
        StickerCatalog.search(service.searchQuery)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PanelHeaderSearch(
            title = "Stickers",
            placeholder = "Search Bangla & Reaction stickers",
            searchActive = service.searchActive,
            searchQuery = service.searchQuery,
            theme = theme,
            onBack = { service.openPanel(KeyboardPanel.TYPING) },
            onActivateSearch = { service.toggleSearchInPanel(true) },
            onClearSearch = {
                if (service.searchQuery.isNotEmpty()) service.clearSearchQuery()
                else service.toggleSearchInPanel(false)
            }
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (service.searchQuery.isBlank()) {
                items(customStickerPaths) { path ->
                    Box(
                        modifier = Modifier
                            .height(74.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(theme.keyColor)
                            .clickable { service.sendCustomSticker(path) },
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = File(path),
                            contentDescription = "Custom Sticker",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            items(stickers, key = { it.id }) { sticker ->
                Column(
                    modifier = Modifier
                        .height(74.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(sticker.bgStartHex), Color(sticker.bgEndHex))
                            )
                        )
                        .clickable { service.sendBuiltInSticker(sticker) }
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = sticker.emoji, fontSize = 24.sp)
                    Text(
                        text = sticker.text,
                        color = Color(sticker.textColorHex),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun GiphyPanel(
    service: KeyProImeService,
    theme: KeyboardTheme
) {
    Column(modifier = Modifier.fillMaxSize()) {
        PanelHeaderSearch(
            title = "GIPHY",
            placeholder = "Search GIFs (funny, cat, party...)",
            searchActive = service.searchActive,
            searchQuery = service.searchQuery,
            theme = theme,
            onBack = { service.openPanel(KeyboardPanel.TYPING) },
            onActivateSearch = { service.toggleSearchInPanel(true) },
            onClearSearch = {
                if (service.searchQuery.isNotEmpty()) service.clearSearchQuery()
                else service.toggleSearchInPanel(false)
            }
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (val state = service.giphyState) {
                GiphyLoadState.Idle, GiphyLoadState.Loading -> {
                    CircularProgressIndicator(
                        color = theme.accentKeyColor,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                GiphyLoadState.MissingApiKey -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "GIPHY API Key Required",
                            color = theme.keyTextColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Add GIPHY_API_KEY in the AI Studio Secrets panel to browse & send live GIPHY GIFs.",
                            color = theme.secondaryLabelColor,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                is GiphyLoadState.Error -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.message,
                            color = theme.secondaryLabelColor,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Retry",
                            color = theme.accentKeyColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { service.loadGiphy(service.searchQuery) }
                        )
                    }
                }
                is GiphyLoadState.Success -> {
                    if (state.items.isEmpty()) {
                        Text(
                            text = "No GIFs found for \"${service.searchQuery}\"",
                            color = theme.secondaryLabelColor,
                            fontSize = 13.sp,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.items, key = { it.id }) { gif ->
                                AsyncImage(
                                    model = gif.previewUrl,
                                    contentDescription = gif.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .height(78.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(theme.keyColor)
                                        .clickable { service.sendGiphyGif(gif) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClipboardPanel(
    service: KeyProImeService,
    theme: KeyboardTheme,
    entries: List<ClipboardEntry>,
    clipboardManager: ClipboardHistoryManager
) {
    val now = System.currentTimeMillis()
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(theme.keyColor)
                    .clickable { service.openPanel(KeyboardPanel.TYPING) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ArrowBack, "Back", tint = theme.keyTextColor, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Clipboard (6h History)",
                    color = theme.keyTextColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Pinned items stay forever",
                    color = theme.secondaryLabelColor,
                    fontSize = 10.sp
                )
            }
            if (entries.any { !it.isPinned }) {
                Text(
                    text = "Clear Unpinned",
                    color = theme.accentKeyColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { clipboardManager.clearUnpinned() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        if (entries.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Copied texts appear here for 6 hours.\nTap pin to keep favorites forever.",
                    color = theme.secondaryLabelColor,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(entries, key = { it.id }) { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(theme.keyColor)
                            .clickable { service.pasteClipboardItem(entry.text) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.text,
                                color = theme.keyTextColor,
                                fontSize = 13.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = entry.expiryBadge(now),
                                color = if (entry.isPinned) theme.accentKeyColor else theme.secondaryLabelColor,
                                fontSize = 10.sp,
                                fontWeight = if (entry.isPinned) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                        Icon(
                            imageVector = if (entry.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (entry.isPinned) "Unpin" else "Pin",
                            tint = if (entry.isPinned) theme.accentKeyColor else theme.secondaryLabelColor,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .clickable { clipboardManager.togglePin(entry.id) }
                                .padding(6.dp)
                        )
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete clip",
                            tint = theme.secondaryLabelColor,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .clickable { clipboardManager.deleteEntry(entry.id) }
                                .padding(6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickThemePanel(
    service: KeyProImeService,
    theme: KeyboardTheme,
    selectedThemeId: String,
    preferences: KeyProPreferences
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(theme.keyColor)
                    .clickable { service.openPanel(KeyboardPanel.TYPING) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ArrowBack, "Back", tint = theme.keyTextColor, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Quick Themes (${KeyboardThemes.all.size})",
                color = theme.keyTextColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(KeyboardThemes.all, key = { it.id }) { preset ->
                val isSelected = preset.id == selectedThemeId
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(preset.backgroundColor)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) preset.accentKeyColor else preset.borderColor,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { preferences.setTheme(preset.id) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(preset.accentKeyColor),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = preset.accentKeyTextColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = preset.name,
                            color = preset.keyTextColor,
                            fontSize = 12.sp,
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
                }
            }
        }
    }
}
