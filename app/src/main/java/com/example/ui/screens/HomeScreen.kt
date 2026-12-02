package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.OnReceiveContentListener
import androidx.core.view.ViewCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.prefs.InputMode
import com.example.data.prefs.KeyProSettings
import com.example.ui.KeyProViewModel
import com.example.ui.ReceivedRichMedia
import com.example.ui.SetupStatus

@Composable
fun HomeScreen(
    viewModel: KeyProViewModel,
    setupStatus: SetupStatus,
    settings: KeyProSettings,
    receivedMedia: List<ReceivedRichMedia>,
    onNavigateThemes: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshSetupStatus()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Box(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF0B172D),
                                Color(0xFF0E3A4A),
                                Color(0xFF064E3B)
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF06B6D4).copy(alpha = 0.22f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = Color(0xFF22D3EE),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "ULTRA-FAST & LIGHT",
                                    color = Color(0xFF22D3EE),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = settings.theme.name,
                            color = Color(0xFFA7F3D0),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.1f))
                                .clickable { onNavigateThemes() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.keypro_brand_logo),
                            contentDescription = "Key PRO Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, Color(0xFF22D3EE).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Key PRO",
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "বাংলা ফোনেটিক • English • Voice • Emoji Kitchen • GIPHY • 6h Clipboard",
                                color = Color.White.copy(alpha = 0.82f),
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        InputMode.entries.forEach { mode ->
                            val selected = settings.inputMode == mode
                            Text(
                                text = mode.displayName,
                                color = if (selected) Color(0xFF04131A) else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selected) Color(0xFF22D3EE)
                                        else Color.White.copy(alpha = 0.14f)
                                    )
                                    .clickable { viewModel.setInputMode(mode) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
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
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = stringResource(R.string.setup_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    SetupStepRow(
                        title = stringResource(R.string.step_enable_title),
                        subtitle = stringResource(R.string.step_enable_desc),
                        done = setupStatus.isImeEnabled,
                        icon = Icons.Default.Tune,
                        actionLabel = if (setupStatus.isImeEnabled) "Enabled" else "Enable",
                        testTag = "enable_ime_button",
                        onClick = {
                            context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SetupStepRow(
                        title = stringResource(R.string.step_select_title),
                        subtitle = stringResource(R.string.step_select_desc),
                        done = setupStatus.isImeSelected,
                        icon = Icons.Default.Keyboard,
                        actionLabel = if (setupStatus.isImeSelected) "Active" else "Select",
                        testTag = "select_ime_button",
                        onClick = {
                            val imm = context.getSystemService(InputMethodManager::class.java)
                            imm?.showInputMethodPicker()
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SetupStepRow(
                        title = stringResource(R.string.step_mic_title),
                        subtitle = stringResource(R.string.step_mic_desc),
                        done = setupStatus.hasMicPermission,
                        icon = Icons.Default.Mic,
                        actionLabel = if (setupStatus.hasMicPermission) "Ready" else "Allow",
                        testTag = "mic_permission_button",
                        onClick = {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    )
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
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.test_pad_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        OutlinedButton(
                            onClick = onNavigateThemes,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Themes", fontSize = 12.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    val textArgb = MaterialTheme.colorScheme.onSurface.toArgb()
                    val hintArgb = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
                    val hintText = stringResource(R.string.test_pad_hint)

                    AndroidView(
                        factory = { ctx ->
                            EditText(ctx).apply {
                                hint = hintText
                                setTextColor(textArgb)
                                setHintTextColor(hintArgb)
                                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                                setBackgroundColor(AndroidColor.TRANSPARENT)
                                gravity = Gravity.TOP or Gravity.START
                                minLines = 3
                                maxLines = 6
                                imeOptions = EditorInfo.IME_FLAG_NO_EXTRACT_UI
                                ViewCompat.setOnReceiveContentListener(
                                    this,
                                    arrayOf("image/*"),
                                    OnReceiveContentListener { _, payload ->
                                        val split = payload.partition { item -> item.uri != null }
                                        val uriContent = split.first
                                        val remaining = split.second
                                        if (uriContent != null) {
                                            val clip: ClipData = uriContent.clip
                                            for (i in 0 until clip.itemCount) {
                                                val uri = clip.getItemAt(i).uri ?: continue
                                                val mime = clip.description.getMimeType(0) ?: "image/png"
                                                viewModel.onRichMediaReceived(uri, mime)
                                            }
                                        }
                                        remaining
                                    }
                                )
                            }
                        },
                        update = { edit ->
                            edit.setTextColor(textArgb)
                            edit.setHintTextColor(hintArgb)
                        },
                        modifier = Modifier
                            .testTag("live_test_pad")
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                RoundedCornerShape(14.dp)
                            )
                            .padding(12.dp)
                    )

                    if (receivedMedia.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Received Stickers / GIFs (${receivedMedia.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            TextButton(onClick = { viewModel.clearReceivedMedia() }) {
                                Text("Clear", fontSize = 11.sp)
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            receivedMedia.forEach { item ->
                                AsyncImage(
                                    model = item.uri,
                                    contentDescription = "Received ${item.mimeType}",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(4.dp)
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
private fun SetupStepRow(
    title: String,
    subtitle: String,
    done: Boolean,
    icon: ImageVector,
    actionLabel: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    if (done) MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (done) Icons.Default.CheckCircle else icon,
                contentDescription = null,
                tint = if (done) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Button(
            onClick = onClick,
            modifier = Modifier.testTag(testTag),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (done) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
            if (!done) {
                Icon(Icons.Default.RadioButtonUnchecked, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(text = actionLabel, fontSize = 12.sp)
        }
    }
}
