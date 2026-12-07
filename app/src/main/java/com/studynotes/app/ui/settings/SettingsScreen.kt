package com.studynotes.app.ui.settings

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studynotes.app.BuildFeatures
import com.studynotes.app.R
import com.studynotes.app.StudyNotesApp
import com.studynotes.app.platform.AppIcons
import com.studynotes.app.ui.theme.AccentSwatches
import com.studynotes.app.ui.theme.ColorStyle
import com.studynotes.app.ui.theme.DefaultAccent
import com.studynotes.app.ui.theme.ThemeMode
import com.studynotes.app.ui.theme.styleLabel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val settings = (context.applicationContext as StudyNotesApp).settings
    val scope = rememberCoroutineScope()
    val theme by settings.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
    val colorStyle by settings.colorStyle.collectAsStateWithLifecycle(initialValue = ColorStyle.ORIGINAL)
    val accent by settings.accentColor.collectAsStateWithLifecycle(initialValue = DefaultAccent)
    val dynamicColor by settings.dynamicColor.collectAsStateWithLifecycle(initialValue = false)
    val glassBlur by settings.glassBlur.collectAsStateWithLifecycle(initialValue = true)
    val showTabs by settings.showFileTabs.collectAsStateWithLifecycle(initialValue = true)
    val allowZoomOut by settings.allowZoomOut.collectAsStateWithLifecycle(initialValue = false)
    val showQuick by settings.quickBarVisible.collectAsStateWithLifecycle(initialValue = true)
    val copyFiles by settings.copyFilesOnImport.collectAsStateWithLifecycle(initialValue = true)
    val appIcon by settings.appIcon.collectAsStateWithLifecycle(initialValue = 0)
    val trayVisible by settings.trayVisible.collectAsStateWithLifecycle(initialValue = true)
    val minimapVisible by settings.minimapVisible.collectAsStateWithLifecycle(initialValue = true)
    val app = context.applicationContext as StudyNotesApp

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SectionTitle(stringResource(R.string.settings_appearance))
            ThemeMode.entries.forEach { mode ->
                val label = when (mode) {
                    ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
                    ThemeMode.LIGHT -> stringResource(R.string.theme_light)
                    ThemeMode.DARK -> stringResource(R.string.theme_dark)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = theme == mode,
                            onClick = { scope.launch { settings.setThemeMode(mode) } },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = theme == mode, onClick = null)
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }

            SectionTitle(stringResource(R.string.settings_app_icon))
            Text(
                text = stringResource(R.string.settings_app_icon_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppIconChoices.forEachIndexed { index, res ->
                    IconChoice(
                        selected = appIcon == index,
                        res = res,
                        label = stringResource(AppIconLabels[index]),
                        onClick = {
                            AppIcons.apply(context, index)
                            scope.launch { settings.setAppIcon(index) }
                        }
                    )
                }
            }

            SectionTitle(stringResource(R.string.settings_colors))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                SwitchRow(
                    title = stringResource(R.string.settings_dynamic_color),
                    description = stringResource(R.string.settings_dynamic_color_desc),
                    checked = dynamicColor,
                    onCheckedChange = { scope.launch { settings.setDynamicColor(it) } }
                )
            }
            Text(
                text = stringResource(R.string.settings_color_style),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ColorStyle.entries.forEach { style ->
                    FilterChip(
                        selected = colorStyle == style,
                        onClick = { scope.launch { settings.setColorStyle(style) } },
                        label = { Text(stringResource(styleLabel(style)), maxLines = 1) }
                    )
                }
            }
            Text(
                text = stringResource(R.string.settings_accent),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AccentSwatches.forEach { swatch ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(swatch))
                            .then(
                                if (swatch == accent) {
                                    Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { scope.launch { settings.setAccentColor(swatch) } }
                    )
                }
            }
            SwitchRow(
                title = stringResource(R.string.settings_glass_blur),
                description = stringResource(R.string.settings_glass_blur_desc),
                checked = glassBlur,
                onCheckedChange = { scope.launch { settings.setGlassBlur(it) } }
            )

            SectionTitle(stringResource(R.string.settings_reader))
            SwitchRow(
                title = stringResource(R.string.settings_file_tabs),
                description = stringResource(R.string.settings_file_tabs_desc),
                checked = showTabs,
                onCheckedChange = { scope.launch { settings.setShowFileTabs(it) } }
            )
            SwitchRow(
                title = stringResource(R.string.quick_tools),
                description = stringResource(R.string.settings_quick_tools_desc),
                checked = showQuick,
                onCheckedChange = { scope.launch { settings.setQuickBarVisible(it) } }
            )

            SwitchRow(
                title = stringResource(R.string.settings_minimap),
                description = stringResource(R.string.settings_minimap_desc),
                checked = minimapVisible,
                onCheckedChange = { scope.launch { settings.setMinimapVisible(it) } }
            )

            SwitchRow(
                title = stringResource(R.string.settings_tray),
                description = stringResource(R.string.settings_tray_desc),
                checked = trayVisible,
                onCheckedChange = { scope.launch { settings.setTrayVisible(it) } }
            )

            SwitchRow(
                title = stringResource(R.string.settings_zoom_out),
                description = stringResource(R.string.settings_zoom_out_desc),
                checked = allowZoomOut,
                onCheckedChange = { scope.launch { settings.setAllowZoomOut(it) } }
            )

            SectionTitle(stringResource(R.string.settings_files))
            StorageOptionRow(
                title = stringResource(R.string.storage_mode_copy_title),
                description = stringResource(R.string.storage_mode_copy_desc),
                selected = copyFiles,
                onClick = { scope.launch { settings.setCopyFilesOnImport(true) } }
            )
            StorageOptionRow(
                title = stringResource(R.string.storage_mode_reference_title),
                description = stringResource(R.string.storage_mode_reference_desc),
                selected = !copyFiles,
                onClick = { scope.launch { settings.setCopyFilesOnImport(false) } }
            )
            Text(
                text = stringResource(R.string.storage_mode_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            // Updater: installed version, "check for update", download and install. Off in the visual
            // copy, which is never published, so it must not offer the older app as an update.
            if (BuildFeatures.UPDATER) UpdateSection()
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
    )
}

@Composable
private fun StorageOptionRow(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(Modifier.padding(start = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

/** The launcher icon choices, in the same order as the aliases in the manifest (AppIcons.kt). */
private val AppIconChoices = listOf(
    R.mipmap.ic_launcher,
    R.mipmap.ic_icon_1,
    R.mipmap.ic_icon_2,
    R.mipmap.ic_icon_3,
    R.mipmap.ic_icon_4,
    R.mipmap.ic_icon_5,
    R.mipmap.ic_icon_6,
    R.mipmap.ic_icon_7
)

private val AppIconLabels = listOf(
    R.string.icon_classic,
    R.string.icon_teal,
    R.string.icon_plum,
    R.string.icon_forest,
    R.string.icon_clay,
    R.string.icon_ochre,
    R.string.icon_graphite,
    R.string.icon_rose
)

@Composable
private fun IconChoice(selected: Boolean, res: Int, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(res),
            contentDescription = label,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .then(
                    if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    else Modifier
                )
                .clickable(onClick = onClick)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
