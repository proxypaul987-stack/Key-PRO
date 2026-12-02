package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.KeyProViewModel
import com.example.ui.screens.ClipboardVaultScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PhoneticAndStickersScreen
import com.example.ui.screens.ThemesScreen
import com.example.ui.theme.KeyProAppTheme

private enum class AppTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    THEMES(R.string.nav_themes, Icons.Filled.Palette, Icons.Outlined.Palette, "nav_themes"),
    PHONETIC(R.string.nav_phonetic, Icons.Filled.Translate, Icons.Outlined.Translate, "nav_phonetic"),
    CLIPBOARD(R.string.nav_clipboard, Icons.Filled.ContentPaste, Icons.Outlined.ContentPaste, "nav_clipboard")
}

class MainActivity : ComponentActivity() {

    private val viewModel: KeyProViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KeyProAppTheme {
                KeyProAppContent(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSetupStatus()
        viewModel.clipboardManager.pruneExpiredNow()
        viewModel.clipboardManager.captureFromSystemClipboard()
    }
}

@Composable
private fun KeyProAppContent(viewModel: KeyProViewModel) {
    var activeTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    val setupStatus by viewModel.setupStatus.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val clipboardEntries by viewModel.clipboardEntries.collectAsStateWithLifecycle()
    val receivedMedia by viewModel.receivedMedia.collectAsStateWithLifecycle()

    if (activeTab != AppTab.HOME) {
        BackHandler { activeTab = AppTab.HOME }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 640.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        AppTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        AppTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                when (activeTab) {
                    AppTab.HOME -> HomeScreen(
                        viewModel = viewModel,
                        setupStatus = setupStatus,
                        settings = settings,
                        receivedMedia = receivedMedia,
                        onNavigateThemes = { activeTab = AppTab.THEMES },
                        modifier = Modifier.weight(1f)
                    )
                    AppTab.THEMES -> ThemesScreen(
                        viewModel = viewModel,
                        settings = settings,
                        modifier = Modifier.weight(1f)
                    )
                    AppTab.PHONETIC -> PhoneticAndStickersScreen(
                        viewModel = viewModel,
                        settings = settings,
                        modifier = Modifier.weight(1f)
                    )
                    AppTab.CLIPBOARD -> ClipboardVaultScreen(
                        clipboardManager = viewModel.clipboardManager,
                        entries = clipboardEntries,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
