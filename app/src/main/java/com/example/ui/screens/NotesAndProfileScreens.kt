package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.db.BackupSnapshotEntity
import com.example.data.db.LittleNoteEntity
import com.example.data.db.ProfileEntity
import com.example.data.model.CreatureMood
import com.example.data.model.UniverseCatalog
import com.example.data.prefs.AudioVisualSettings
import com.example.ui.components.ClayCard
import com.example.ui.components.PastelSkyBackground
import com.example.ui.creatures.CreatureAvatar
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.ProfilePalettes
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val NotePastels = listOf(
    Color(0xFFFFEDF4),
    Color(0xFFF3ECFF),
    Color(0xFFECFBF2),
    Color(0xFFEDF6FF),
    Color(0xFFFFF4E6),
    Color(0xFFFFF9DC)
)

@Composable
fun LittleNotesScreen(
    notes: List<LittleNoteEntity>,
    quietMode: Boolean,
    reducedMotion: Boolean,
    onAddNote: (String, Int) -> Unit,
    onToggleFavorite: (Long, Boolean) -> Unit,
    onDeleteNote: (Long) -> Unit
) {
    var composerOpen by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    var selectedColorIdx by remember { mutableIntStateOf(0) }

    PastelSkyBackground(quietMode = quietMode, reducedMotion = reducedMotion) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ClayCard {
                    Column {
                        Image(
                            painter = painterResource(id = R.drawable.img_notes_header),
                            contentDescription = "Pastel envelope with lavender sprigs",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Little Notes", style = MaterialTheme.typography.headlineMedium)
                                Text(
                                    "Gentle reminders & personal love notes.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { composerOpen = !composerOpen },
                                modifier = Modifier.testTag("notes_add_toggle")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Write")
                            }
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(visible = composerOpen) {
                    ClayCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = draft,
                                onValueChange = { draft = it.take(260) },
                                label = { Text("Write a sweet message to keep...") },
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("notes_input")
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NotePastels.forEachIndexed { idx, col ->
                                    Surface(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .clickable { selectedColorIdx = idx },
                                        shape = CircleShape,
                                        color = col,
                                        border = BorderStroke(
                                            if (selectedColorIdx == idx) 2.5.dp else 1.dp,
                                            if (selectedColorIdx == idx) MaterialTheme.colorScheme.primary else Color.White
                                        )
                                    ) {}
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { composerOpen = false }) { Text("Cancel") }
                                Button(
                                    onClick = {
                                        if (draft.isNotBlank()) {
                                            onAddNote(draft, selectedColorIdx)
                                            draft = ""
                                            composerOpen = false
                                        }
                                    },
                                    modifier = Modifier.testTag("notes_save_button")
                                ) {
                                    Text("Keep Note")
                                }
                            }
                        }
                    }
                }
            }

            items(notes, key = { it.noteId }) { note ->
                val bg = if (quietMode) MaterialTheme.colorScheme.surfaceVariant else NotePastels[note.colorIndex.mod(NotePastels.size)]
                ClayCard(containerColor = bg) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "“${note.message}”",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = note.authorLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row {
                                IconButton(onClick = { onToggleFavorite(note.noteId, note.isFavorite) }) {
                                    Icon(
                                        if (note.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Favorite note",
                                        tint = if (note.isFavorite) Color(0xFFE582AC) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (note.isCustom) {
                                    IconButton(onClick = { onDeleteNote(note.noteId) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete note", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerProfileScreen(
    profile: ProfileEntity?,
    quietMode: Boolean,
    reducedMotion: Boolean,
    onBack: () -> Unit,
    onSaveProfile: (name: String, welcome: String, themeId: String, mascotId: String) -> Unit,
    onOpenSwitchProfile: () -> Unit,
    onOpenBackups: () -> Unit
) {
    var name by remember(profile?.profileId) { mutableStateOf(profile?.displayName ?: "") }
    var welcome by remember(profile?.profileId) { mutableStateOf(profile?.welcomeMessage ?: "") }
    var themeId by remember(profile?.profileId) { mutableStateOf(profile?.themeId ?: "cotton_candy") }
    var mascotId by remember(profile?.profileId) { mutableStateOf(profile?.mascotId ?: "c_mochi_cloud") }
    val selectedMascot = UniverseCatalog.creatureById(mascotId) ?: UniverseCatalog.creatures.first()
    val playtimeMin = ((profile?.totalPlaytimeSeconds ?: 0L) / 60L)

    PastelSkyBackground(quietMode = quietMode, reducedMotion = reducedMotion) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Text("Player Profile", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                    TextButton(onClick = onOpenSwitchProfile) { Text("Switch") }
                }
            }
            item {
                ClayCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CreatureAvatar(creature = selectedMascot, size = 104.dp, mood = CreatureMood.HAPPY)
                        Text(name.ifBlank { "Your Universe" }, style = MaterialTheme.typography.headlineMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("Stars: ${profile?.totalStars ?: 0}", style = MaterialTheme.typography.labelLarge)
                            Text("Visits: ${profile?.visitsCount ?: 1}", style = MaterialTheme.typography.labelLarge)
                            Text("Calm Time: ${playtimeMin}m", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
            item {
                ClayCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it.take(36) },
                            label = { Text("Profile Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = welcome,
                            onValueChange = { welcome = it.take(160) },
                            label = { Text("Welcome Message") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("Pastel Theme", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ProfilePalettes) { p ->
                                FilterChip(
                                    selected = themeId == p.id,
                                    onClick = { themeId = p.id },
                                    label = { Text(p.label) }
                                )
                            }
                        }
                        Text("Hub Companion", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(UniverseCatalog.creatures.take(8)) { c ->
                                FilterChip(
                                    selected = mascotId == c.id,
                                    onClick = { mascotId = c.id },
                                    label = { Text(c.name) }
                                )
                            }
                        }
                        Button(
                            onClick = { onSaveProfile(name, welcome, themeId, mascotId) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Save Profile Changes")
                        }
                        OutlinedButton(
                            onClick = onOpenBackups,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Manage Saves & Backups")
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun SettingsScreen(
    settings: AudioVisualSettings,
    onBack: () -> Unit,
    onMasterVolume: (Float) -> Unit,
    onMusicVolume: (Float) -> Unit,
    onSfxVolume: (Float) -> Unit,
    onMuteChange: (Boolean) -> Unit,
    onQuietModeChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onTestSound: () -> Unit
) {
    PastelSkyBackground(quietMode = settings.quietMode, reducedMotion = settings.reducedMotion) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Text("Audio & Comfort", style = MaterialTheme.typography.headlineMedium)
                }
            }
            item {
                ClayCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Sound Levels", style = MaterialTheme.typography.titleMedium)
                        VolumeSliderRow("Master Volume", settings.masterVolume, onMasterVolume)
                        VolumeSliderRow("Ambient Music Box", settings.musicVolume, onMusicVolume)
                        VolumeSliderRow("Soft Sound Effects", settings.sfxVolume, onSfxVolume)
                        OutlinedButton(onClick = onTestSound, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Play Gentle Chime")
                        }
                    }
                }
            }
            item {
                ClayCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Atmosphere", style = MaterialTheme.typography.titleMedium)
                        ToggleSettingRow("Global Mute", "Silence all music and effects", settings.isMuted, onMuteChange)
                        ToggleSettingRow("Quiet Mode", "Soft dusk colors & hushed tones", settings.quietMode, onQuietModeChange)
                        ToggleSettingRow("Gentle Vibration", "Light haptic tap feedback", settings.hapticsEnabled, onHapticsChange)
                        ToggleSettingRow("Reduced Motion", "Calmer, still floating backgrounds", settings.reducedMotion, onReducedMotionChange)
                    }
                }
            }
        }
    }
}

@Composable
private fun VolumeSliderRow(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = 0f..1f)
    }
}

@Composable
private fun ToggleSettingRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun SaveBackupScreen(
    activeProfileName: String,
    lastAutoSaveAt: Long,
    snapshots: List<BackupSnapshotEntity>,
    quietMode: Boolean,
    reducedMotion: Boolean,
    onBack: () -> Unit,
    onCreateSnapshot: (String) -> Unit,
    onRestoreSnapshot: (Long) -> Unit,
    onDeleteSnapshot: (Long) -> Unit,
    onExportJson: suspend () -> String,
    onImportJson: (String) -> Unit,
    onResetActiveProfile: () -> Unit,
    onResetAll: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val formatter = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
    var snapLabel by remember { mutableStateOf("") }
    var confirmResetProfile by remember { mutableStateOf(false) }
    var confirmResetAll by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = onExportJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                    statusBanner = "Exported save JSON successfully!"
                } catch (e: Exception) {
                    statusBanner = "Export failed: ${e.message}"
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    if (!text.isNullOrBlank()) {
                        onImportJson(text)
                        statusBanner = "Import attempted — check confirmation."
                    }
                } catch (e: Exception) {
                    statusBanner = "Import failed: ${e.message}"
                }
            }
        }
    }

    PastelSkyBackground(quietMode = quietMode, reducedMotion = reducedMotion) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text("Save & Backups", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            if (lastAutoSaveAt > 0) "Auto-saved ${formatter.format(Date(lastAutoSaveAt))}" else "Automatic saving active (Room + DataStore)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (statusBanner != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(statusBanner ?: "", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            item {
                ClayCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Export & Import JSON", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Save a portable copy of all 3 profiles on your device with schema validation.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { exportLauncher.launch("the_little_universe_backup.json") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export")
                            }
                            OutlinedButton(
                                onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Import")
                            }
                        }
                    }
                }
            }

            item {
                ClayCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Local Snapshots", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = snapLabel,
                                onValueChange = { snapLabel = it.take(30) },
                                label = { Text("Snapshot label") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    onCreateSnapshot(snapLabel.ifBlank { "Cozy Backup ${formatter.format(Date())}" })
                                    snapLabel = ""
                                }
                            ) {
                                Text("Save")
                            }
                        }
                        if (snapshots.isEmpty()) {
                            Text("No manual snapshots yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            snapshots.forEach { snap ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(snap.label, style = MaterialTheme.typography.titleSmall)
                                            Text(formatter.format(Date(snap.createdAt)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        IconButton(onClick = { onRestoreSnapshot(snap.snapshotId) }) {
                                            Icon(Icons.Rounded.Restore, contentDescription = "Restore backup")
                                        }
                                        IconButton(onClick = { onDeleteSnapshot(snap.snapshotId) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete backup")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                ClayCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Gentle Reset Options", style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(
                            onClick = { confirmResetProfile = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset $activeProfileName")
                        }
                        OutlinedButton(
                            onClick = { confirmResetAll = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD65E79)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Reset All Universe Data")
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (confirmResetProfile) {
        AlertDialog(
            onDismissRequest = { confirmResetProfile = false },
            title = { Text("Reset this profile?") },
            text = { Text("Only $activeProfileName will start fresh. The other two profiles stay untouched.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmResetProfile = false
                    onResetActiveProfile()
                }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { confirmResetProfile = false }) { Text("Keep") }
            }
        )
    }

    if (confirmResetAll) {
        AlertDialog(
            onDismissRequest = { confirmResetAll = false },
            title = { Text("Reset all 3 profiles?") },
            text = { Text("This refreshes stars, creatures, notes, and progress for every profile. Consider exporting a backup first.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmResetAll = false
                    onResetAll()
                }) { Text("Reset All") }
            },
            dismissButton = {
                TextButton(onClick = { confirmResetAll = false }) { Text("Cancel") }
            }
        )
    }
}
