package com.arpit.fakecall.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhoneCallback
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arpit.fakecall.model.CallingCardBackdrop
import com.arpit.fakecall.model.CallingCardFontStyle
import com.arpit.fakecall.model.DefaultPresets
import com.arpit.fakecall.model.FakeContact
import com.arpit.fakecall.model.VoiceScriptPreset
import com.arpit.fakecall.ui.theme.LocalDialerPalette

fun fontFamilyFor(style: CallingCardFontStyle): FontFamily = when (style) {
    CallingCardFontStyle.SANS_MODERN -> FontFamily.SansSerif
    CallingCardFontStyle.SERIF_CLASSIC -> FontFamily.Serif
    CallingCardFontStyle.CONDENSED_BOLD -> FontFamily.SansSerif
    CallingCardFontStyle.MONO_CLEAN -> FontFamily.Monospace
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContactActionDialog(
    contact: FakeContact,
    onDismiss: () -> Unit,
    onIncomingNow: (FakeContact) -> Unit,
    onScheduleIncoming: (FakeContact, Int) -> Unit,
    onFakeOutgoing: (FakeContact) -> Unit,
    onEditCallingCard: (FakeContact) -> Unit,
    onToggleFavourite: (FakeContact) -> Unit,
    onDeleteContact: (FakeContact) -> Unit
) {
    val palette = LocalDialerPalette.current
    val delays = listOf(5 to "5s", 15 to "15s", 30 to "30s", 60 to "1m", 300 to "5m")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceCard,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(contact.avatarColorHex)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(contact.name.firstOrNull()?.uppercase() ?: "?", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(contact.name, color = palette.textPrimary, fontSize = 18.sp)
                    Text(contact.phoneNumber, color = palette.textSecondary, fontSize = 13.sp)
                }
                IconButton(onClick = { onToggleFavourite(contact) }) {
                    Icon(
                        imageVector = if (contact.isFavourite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = "Favourite",
                        tint = palette.accent
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Card: ${if (contact.callingCardPhotoUri != null) "Custom Photo" else contact.callingCardBackdrop.title} • Audio: ${if (contact.customAudioUri != null) "Custom MP3" else contact.voicePreset.title}",
                    color = palette.textSecondary,
                    fontSize = 12.sp
                )

                Button(
                    onClick = { onIncomingNow(contact) },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.callGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PhoneCallback, contentDescription = null, tint = Color(0xFF0A1F10))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Incoming Call Now", color = Color(0xFF0A1F10), fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(onClick = { onFakeOutgoing(contact) }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Call, contentDescription = null, tint = palette.accent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Fake Outgoing Call", color = palette.textPrimary)
                }

                OutlinedButton(onClick = { onEditCallingCard(contact) }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = palette.accent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Edit Calling Card & Voice", color = palette.textPrimary)
                }

                Text("Schedule Incoming Call", color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.Medium)

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    delays.forEach { (sec, label) ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.activePill,
                            modifier = Modifier.clickable { onScheduleIncoming(contact, sec) }
                        ) {
                            Text(label, color = palette.activePillText, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = palette.accent) }
        },
        dismissButton = {
            TextButton(onClick = { onDeleteContact(contact) }) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFF28B82), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Delete", color = Color(0xFFF28B82))
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContactEditorDialog(
    initialContact: FakeContact?,
    pickedPhotoUri: String?,
    pickedAudioUri: String?,
    onPickPhoto: () -> Unit,
    onPickAudio: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (FakeContact) -> Unit
) {
    val palette = LocalDialerPalette.current
    var name by remember { mutableStateOf(initialContact?.name ?: "") }
    var number by remember { mutableStateOf(initialContact?.phoneNumber ?: "+91 ") }
    var label by remember { mutableStateOf(initialContact?.label ?: "Mobile") }
    var isSpam by remember { mutableStateOf(initialContact?.isSpam ?: false) }
    var selectedColor by remember { mutableStateOf(initialContact?.avatarColorHex ?: DefaultPresets.avatarColors.first()) }
    var selectedBackdrop by remember { mutableStateOf(initialContact?.callingCardBackdrop ?: CallingCardBackdrop.STUDIO_SLATE) }
    var selectedFont by remember { mutableStateOf(initialContact?.callingCardFont ?: CallingCardFontStyle.SANS_MODERN) }
    var selectedNameColor by remember { mutableStateOf(initialContact?.callingCardNameColorHex ?: 0xFFFFFFFF) }
    var selectedPreset by remember { mutableStateOf(initialContact?.voicePreset ?: VoiceScriptPreset.URGENT_WORK) }

    val effectivePhoto = pickedPhotoUri ?: initialContact?.callingCardPhotoUri
    val effectiveAudio = pickedAudioUri ?: initialContact?.customAudioUri
    val previewBitmap = rememberUriImageBitmap(effectivePhoto, maxDim = 480)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceCard,
        title = {
            Text(
                text = if (initialContact == null) "Create Contact & Calling Card" else "Edit Calling Card",
                color = palette.textPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(selectedBackdrop.topColor), Color(selectedBackdrop.midColor), Color(selectedBackdrop.bottomColor))
                            )
                        ),
                    contentAlignment = Alignment.TopCenter
                ) {
                    if (previewBitmap != null) {
                        Image(bitmap = previewBitmap, contentDescription = "Preview", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        Box(
                            modifier = Modifier.fillMaxSize().background(
                                Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent, Color.Black.copy(alpha = 0.4f)))
                            )
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 16.dp)) {
                        Text(
                            text = name.ifBlank { "Caller Name" },
                            color = Color(selectedNameColor),
                            fontSize = 24.sp,
                            fontFamily = fontFamilyFor(selectedFont),
                            fontWeight = if (selectedFont == CallingCardFontStyle.CONDENSED_BOLD) FontWeight.Bold else FontWeight.Medium
                        )
                        Text(
                            text = if (isSpam) "Suspected spam • ${number.ifBlank { "+91 14080 55412" }}" else "$label • ${number.ifBlank { "+91 98110 44582" }}",
                            color = if (isSpam) Color(0xFFF28B82) else Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onPickPhoto, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (effectivePhoto != null) "Change Photo" else "Card Photo", fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = onPickAudio, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.AudioFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (effectiveAudio != null) "Audio Set" else "Voice MP3", fontSize = 12.sp)
                    }
                }

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Caller Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = number, onValueChange = { number = it }, label = { Text("Phone Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label (Mobile / Work / Jio 5G)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Mark as Suspected Spam caller", color = palette.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Switch(checked = isSpam, onCheckedChange = { isSpam = it })
                }

                Text("Calling Card Backdrop", color = palette.accent, fontSize = 12.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CallingCardBackdrop.entries.forEach { bg ->
                        FilterChip(selected = selectedBackdrop == bg, onClick = { selectedBackdrop = bg }, label = { Text(bg.title, fontSize = 11.sp) })
                    }
                }

                Text("Calling Card Font", color = palette.accent, fontSize = 12.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CallingCardFontStyle.entries.forEach { f ->
                        FilterChip(selected = selectedFont == f, onClick = { selectedFont = f }, label = { Text(f.title, fontSize = 11.sp) })
                    }
                }

                Text("Name Color", color = palette.accent, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DefaultPresets.nameColors.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(width = if (selectedNameColor == hex) 2.5.dp else 1.dp, color = if (selectedNameColor == hex) palette.accent else Color.Gray, shape = CircleShape)
                                .clickable { selectedNameColor = hex }
                        )
                    }
                }

                Text("Voice Script (if no custom MP3)", color = palette.accent, fontSize = 12.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VoiceScriptPreset.entries.forEach { preset ->
                        FilterChip(selected = selectedPreset == preset, onClick = { selectedPreset = preset }, label = { Text(preset.title, fontSize = 11.sp) })
                    }
                }

                Text("Avatar Color", color = palette.accent, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DefaultPresets.avatarColors.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(if (selectedColor == hex) 30.dp else 24.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .clickable { selectedColor = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val base = initialContact ?: FakeContact(name = "", phoneNumber = "")
                    onSave(
                        base.copy(
                            name = name.trim().ifBlank { "Unknown Caller" },
                            phoneNumber = number.trim().ifBlank { "+91 98110 44582" },
                            label = label.trim().ifBlank { "Mobile" },
                            isSpam = isSpam,
                            avatarColorHex = selectedColor,
                            voicePreset = selectedPreset,
                            callingCardPhotoUri = effectivePhoto,
                            callingCardBackdrop = selectedBackdrop,
                            callingCardFont = selectedFont,
                            callingCardNameColorHex = selectedNameColor,
                            customAudioUri = effectiveAudio
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.activePill)
            ) { Text("Save", color = palette.activePillText) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = palette.textSecondary) }
        }
    )
}
