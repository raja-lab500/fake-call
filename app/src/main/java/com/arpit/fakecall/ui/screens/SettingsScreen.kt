package com.arpit.fakecall.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Quickreply
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arpit.fakecall.model.AnswerGestureMode
import com.arpit.fakecall.model.AppSettings
import com.arpit.fakecall.model.CallerIdAnnouncementMode
import com.arpit.fakecall.model.CallingAccountSim
import com.arpit.fakecall.model.DialerThemeStyle
import com.arpit.fakecall.model.NameDisplayFormat
import com.arpit.fakecall.model.NameSortOrder
import com.arpit.fakecall.ui.theme.LocalDialerPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GooglePhoneSettingsScreen(
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalDialerPalette.current
    var showBlockedDialog by remember { mutableStateOf(false) }
    var showQuickResponseDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        // Authentic Google Phone Settings Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = palette.textPrimary
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Settings",
                color = palette.textPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Normal
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingsSectionLabel("ASSISTIVE")

            SettingsToggleRow(
                icon = Icons.Default.Shield,
                title = "Caller ID & spam",
                subtitle = "See caller & spam ID and flag suspected spam calls",
                checked = settings.callerIdAndSpam,
                onCheckedChange = { onUpdateSettings(settings.copy(callerIdAndSpam = it)) }
            )

            SettingsToggleRow(
                icon = Icons.Default.PhoneAndroid,
                title = "Assisted dialling",
                subtitle = "Automatically predict country code (+91)",
                checked = settings.assistedDialing,
                onCheckedChange = { onUpdateSettings(settings.copy(assistedDialing = it)) }
            )

            SettingsActionRow(
                icon = Icons.Default.Block,
                title = "Blocked numbers",
                subtitle = "${settings.blockedNumbers.size} blocked • Block unknown: ${if (settings.blockUnknownNumbers) "On" else "Off"}",
                onClick = { showBlockedDialog = true }
            )

            HorizontalDivider(color = palette.divider)
            SettingsSectionLabel("GENERAL")

            // Calling Accounts (SIM 1 / SIM 2)
            SettingsChipGroupCard(
                icon = Icons.Default.SimCard,
                title = "Calling accounts",
                subtitle = "Active SIM shown on call screen"
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CallingAccountSim.entries.forEach { sim ->
                        FilterChip(
                            selected = settings.callingAccount == sim,
                            onClick = { onUpdateSettings(settings.copy(callingAccount = sim)) },
                            label = { Text(sim.label, fontSize = 11.sp) }
                        )
                    }
                }
            }

            // Call Recording
            SettingsToggleRow(
                icon = Icons.Default.RadioButtonChecked,
                title = "Call recording (Auto-record unknown)",
                subtitle = "Silent recording without announcement tone",
                checked = settings.autoRecordUnknown,
                onCheckedChange = { onUpdateSettings(settings.copy(autoRecordUnknown = it)) }
            )

            // Display Options (Sort By + Name Format + Theme)
            SettingsChipGroupCard(
                icon = Icons.Default.SortByAlpha,
                title = "Display options",
                subtitle = "Sort by & name format in Contacts"
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NameSortOrder.entries.forEach { order ->
                            FilterChip(
                                selected = settings.nameSortOrder == order,
                                onClick = { onUpdateSettings(settings.copy(nameSortOrder = order)) },
                                label = { Text("Sort: ${order.label}", fontSize = 11.sp) }
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NameDisplayFormat.entries.forEach { fmt ->
                            FilterChip(
                                selected = settings.nameDisplayFormat == fmt,
                                onClick = { onUpdateSettings(settings.copy(nameDisplayFormat = fmt)) },
                                label = { Text(fmt.label, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }

            // Material You Color Palette
            SettingsChipGroupCard(
                icon = Icons.Default.Palette,
                title = "Dialer color palette",
                subtitle = "Natural Material You dark themes"
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DialerThemeStyle.entries.forEach { theme ->
                        FilterChip(
                            selected = settings.themeStyle == theme,
                            onClick = { onUpdateSettings(settings.copy(themeStyle = theme)) },
                            label = { Text(theme.title, fontSize = 11.sp) }
                        )
                    }
                }
            }

            // Incoming Call Gestures (Horizontal Swipe vs Single Tap)
            SettingsChipGroupCard(
                icon = Icons.Default.TouchApp,
                title = "Incoming call gesture",
                subtitle = "Choose how to answer or decline calls"
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnswerGestureMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.answerGestureMode == mode,
                            onClick = { onUpdateSettings(settings.copy(answerGestureMode = mode)) },
                            label = { Text(mode.label, fontSize = 12.sp) }
                        )
                    }
                }
            }

            // Quick Responses
            SettingsActionRow(
                icon = Icons.Default.Quickreply,
                title = "Quick responses",
                subtitle = "Edit SMS decline replies (${settings.quickResponses.size} saved)",
                onClick = { showQuickResponseDialog = true }
            )

            // Sounds & Vibration
            SettingsToggleRow(
                icon = Icons.Default.VolumeUp,
                title = "Sounds and vibration",
                subtitle = "Vibrate for incoming calls & keypad DTMF tones",
                checked = settings.vibrateForCalls,
                onCheckedChange = {
                    onUpdateSettings(settings.copy(vibrateForCalls = it, dialPadTones = it))
                }
            )

            HorizontalDivider(color = palette.divider)
            SettingsSectionLabel("ADVANCED")

            // Caller ID Announcement
            SettingsChipGroupCard(
                icon = Icons.Default.RecordVoiceOver,
                title = "Caller ID announcement",
                subtitle = "Speak caller name aloud while ringing"
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CallerIdAnnouncementMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.callerIdAnnouncement == mode,
                            onClick = { onUpdateSettings(settings.copy(callerIdAnnouncement = mode)) },
                            label = { Text(mode.label, fontSize = 11.sp) }
                        )
                    }
                }
            }

            // Flip to Silence (Accelerometer sensor!)
            SettingsToggleRow(
                icon = Icons.Default.ScreenRotation,
                title = "Flip to Silence",
                subtitle = "Place phone face down on a flat surface to silence incoming ring",
                checked = settings.flipToSilence,
                onCheckedChange = { onUpdateSettings(settings.copy(flipToSilence = it)) }
            )

            // Ear Proximity + Simulated Voice
            SettingsToggleRow(
                icon = Icons.Default.GraphicEq,
                title = "Proximity screen-off & earpiece voice",
                subtitle = "Black out screen near ear & play simulated voice on answer",
                checked = settings.proximityScreenOff && settings.simulateVoiceByDefault,
                onCheckedChange = {
                    onUpdateSettings(
                        settings.copy(proximityScreenOff = it, simulateVoiceByDefault = it)
                    )
                }
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceCard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Stealth Quick Triggers",
                        color = palette.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "• Dial *05#, *15#, *30#, or *60# on Keypad to arm a delayed fake call.\n" +
                            "• Long-press the green Call button to schedule from any number.\n" +
                            "• Use the Quick Call tile in your Android Quick Settings shade.",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showBlockedDialog) {
        BlockedNumbersDialog(
            blockUnknown = settings.blockUnknownNumbers,
            blockedNumbers = settings.blockedNumbers,
            onDismiss = { showBlockedDialog = false },
            onSave = { unknown, list ->
                onUpdateSettings(settings.copy(blockUnknownNumbers = unknown, blockedNumbers = list))
                showBlockedDialog = false
            }
        )
    }

    if (showQuickResponseDialog) {
        QuickResponsesEditorDialog(
            responses = settings.quickResponses,
            onDismiss = { showQuickResponseDialog = false },
            onSave = { updated ->
                onUpdateSettings(settings.copy(quickResponses = updated))
                showQuickResponseDialog = false
            }
        )
    }
}

@Composable
private fun SettingsSectionLabel(title: String) {
    val palette = LocalDialerPalette.current
    Text(
        text = title,
        color = palette.accent,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp, start = 4.dp)
    )
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalDialerPalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceCard,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = palette.textPrimary, fontSize = 15.sp)
                Text(subtitle, color = palette.textSecondary, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val palette = LocalDialerPalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceCard,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = palette.textPrimary, fontSize = 15.sp)
                Text(subtitle, color = palette.textSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SettingsChipGroupCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    val palette = LocalDialerPalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceCard,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(title, color = palette.textPrimary, fontSize = 15.sp)
                    Text(subtitle, color = palette.textSecondary, fontSize = 12.sp)
                }
            }
            content()
        }
    }
}

@Composable
private fun BlockedNumbersDialog(
    blockUnknown: Boolean,
    blockedNumbers: List<String>,
    onDismiss: () -> Unit,
    onSave: (Boolean, List<String>) -> Unit
) {
    val palette = LocalDialerPalette.current
    var unknown by remember { mutableStateOf(blockUnknown) }
    var numbers by remember { mutableStateOf(blockedNumbers) }
    var newNumber by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceCard,
        title = { Text("Blocked numbers", color = palette.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Block unknown callers", color = palette.textPrimary, modifier = Modifier.weight(1f))
                    Switch(checked = unknown, onCheckedChange = { unknown = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newNumber,
                        onValueChange = { newNumber = it },
                        label = { Text("Add number") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (newNumber.isNotBlank()) {
                                numbers = numbers + newNumber.trim()
                                newNumber = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.activePill)
                    ) { Text("Add", color = palette.activePillText) }
                }
                numbers.forEach { num ->
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(num, color = palette.textSecondary, modifier = Modifier.weight(1f))
                        IconButton(onClick = { numbers = numbers - num }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color(0xFFF28B82), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(unknown, numbers) },
                colors = ButtonDefaults.buttonColors(containerColor = palette.activePill)
            ) { Text("Save", color = palette.activePillText) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = palette.textSecondary) }
        }
    )
}

@Composable
private fun QuickResponsesEditorDialog(
    responses: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val palette = LocalDialerPalette.current
    var r0 by remember { mutableStateOf(responses.getOrElse(0) { "Can't talk now. What's up?" }) }
    var r1 by remember { mutableStateOf(responses.getOrElse(1) { "I'll call you right back." }) }
    var r2 by remember { mutableStateOf(responses.getOrElse(2) { "I'm in a meeting, call you later." }) }
    var r3 by remember { mutableStateOf(responses.getOrElse(3) { "Can't talk now. Call me later?" }) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceCard,
        title = { Text("Quick responses", color = palette.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = r0, onValueChange = { r0 = it }, label = { Text("Reply 1") }, singleLine = true)
                OutlinedTextField(value = r1, onValueChange = { r1 = it }, label = { Text("Reply 2") }, singleLine = true)
                OutlinedTextField(value = r2, onValueChange = { r2 = it }, label = { Text("Reply 3") }, singleLine = true)
                OutlinedTextField(value = r3, onValueChange = { r3 = it }, label = { Text("Reply 4") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(listOf(r0, r1, r2, r3).map { it.trim() }.filter { it.isNotBlank() }) },
                colors = ButtonDefaults.buttonColors(containerColor = palette.activePill)
            ) { Text("Save", color = palette.activePillText) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = palette.textSecondary) }
        }
    )
}
