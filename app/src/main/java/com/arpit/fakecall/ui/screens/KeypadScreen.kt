package com.arpit.fakecall.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Voicemail
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arpit.fakecall.model.FakeContact
import com.arpit.fakecall.ui.theme.LocalDialerPalette

private data class KeypadKey(val digit: String, val letters: String, val tone: Int)

private fun toT9Digits(text: String): String = buildString {
    text.uppercase().forEach { ch ->
        append(
            when (ch) {
                'A', 'B', 'C' -> '2'
                'D', 'E', 'F' -> '3'
                'G', 'H', 'I' -> '4'
                'J', 'K', 'L' -> '5'
                'M', 'N', 'O' -> '6'
                'P', 'Q', 'R', 'S' -> '7'
                'T', 'U', 'V' -> '8'
                'W', 'X', 'Y', 'Z' -> '9'
                in '0'..'9' -> ch
                else -> ""
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KeypadScreen(
    contacts: List<FakeContact>,
    dialPadTonesEnabled: Boolean,
    onFakeOutgoingCall: (String) -> Unit,
    onSelectMatchedContact: (FakeContact) -> Unit,
    onScheduleFakeIncoming: (String, Int) -> Unit,
    onOpenScheduleForNumber: (String) -> Unit
) {
    val palette = LocalDialerPalette.current
    var dialedNumber by remember { mutableStateOf("") }
    val haptic = LocalHapticFeedback.current

    val toneGenerator = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_DTMF, 65) }.getOrNull()
    }
    DisposableEffect(Unit) {
        onDispose { runCatching { toneGenerator?.release() } }
    }

    val t9Matches = remember(dialedNumber, contacts) {
        val clean = dialedNumber.filter { it.isDigit() }
        if (clean.isEmpty()) emptyList()
        else contacts.filter { c ->
            c.phoneNumber.filter { it.isDigit() }.contains(clean) ||
                toT9Digits(c.name).contains(clean)
        }.take(3)
    }

    val rows = remember {
        listOf(
            listOf(KeypadKey("1", "VM", ToneGenerator.TONE_DTMF_1), KeypadKey("2", "ABC", ToneGenerator.TONE_DTMF_2), KeypadKey("3", "DEF", ToneGenerator.TONE_DTMF_3)),
            listOf(KeypadKey("4", "GHI", ToneGenerator.TONE_DTMF_4), KeypadKey("5", "JKL", ToneGenerator.TONE_DTMF_5), KeypadKey("6", "MNO", ToneGenerator.TONE_DTMF_6)),
            listOf(KeypadKey("7", "PQRS", ToneGenerator.TONE_DTMF_7), KeypadKey("8", "TUV", ToneGenerator.TONE_DTMF_8), KeypadKey("9", "WXYZ", ToneGenerator.TONE_DTMF_9)),
            listOf(KeypadKey("*", "", ToneGenerator.TONE_DTMF_S), KeypadKey("0", "+", ToneGenerator.TONE_DTMF_0), KeypadKey("#", "", ToneGenerator.TONE_DTMF_P))
        )
    }

    fun handleKeyTap(key: KeypadKey) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (dialPadTonesEnabled) runCatching { toneGenerator?.startTone(key.tone, 85) }
        dialedNumber += key.digit

        when (dialedNumber) {
            "*05#" -> { dialedNumber = ""; onScheduleFakeIncoming("", 5) }
            "*15#" -> { dialedNumber = ""; onScheduleFakeIncoming("", 15) }
            "*30#" -> { dialedNumber = ""; onScheduleFakeIncoming("", 30) }
            "*60#" -> { dialedNumber = ""; onScheduleFakeIncoming("", 60) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
        verticalArrangement = Arrangement.Bottom
    ) {
        if (t9Matches.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(t9Matches, key = { it.id }) { contact ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surfaceCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectMatchedContact(contact) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(contact.avatarColorHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(contact.name.firstOrNull()?.uppercase() ?: "?", color = Color.White, fontWeight = FontWeight.Medium)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(contact.name, color = palette.textPrimary, fontSize = 15.sp)
                                Text(contact.phoneNumber, color = palette.textSecondary, fontSize = 12.sp)
                            }
                            Icon(Icons.Default.Phone, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = palette.keypadSheet,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(42.dp))
                    Text(
                        text = dialedNumber,
                        color = palette.textPrimary,
                        fontSize = 30.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { if (dialedNumber.isNotEmpty()) dialedNumber = dialedNumber.dropLast(1) },
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Backspace, contentDescription = "Backspace", tint = palette.textSecondary, modifier = Modifier.size(22.dp))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(11.dp), modifier = Modifier.fillMaxWidth()) {
                    rows.forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                            row.forEach { key ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(66.dp)
                                        .clip(RoundedCornerShape(33.dp))
                                        .background(palette.keypadButton)
                                        .combinedClickable(
                                            onClick = { handleKeyTap(key) },
                                            onLongClick = { if (key.digit == "0") dialedNumber += "+" }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(key.digit, color = palette.textPrimary, fontSize = if (key.digit == "*") 32.sp else 28.sp, lineHeight = 30.sp)
                                        if (key.letters == "VM") {
                                            Icon(Icons.Default.Voicemail, contentDescription = "Voicemail", tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                                        } else if (key.letters.isNotEmpty()) {
                                            Text(key.letters, color = palette.textSecondary, fontSize = 11.sp, letterSpacing = 1.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .width(126.dp)
                            .height(54.dp)
                            .clip(RoundedCornerShape(27.dp))
                            .background(palette.callGreen)
                            .combinedClickable(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onFakeOutgoingCall(dialedNumber.ifBlank { "+91 98110 44582" })
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onOpenScheduleForNumber(dialedNumber)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Phone, contentDescription = "Call", tint = Color(0xFF0A1F10), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Call", color = Color(0xFF0A1F10), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (dialedNumber.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(12.dp))
                        IconButton(
                            onClick = { onOpenScheduleForNumber(dialedNumber) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(palette.keypadButton)
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = "Schedule Fake Call", tint = palette.accent, modifier = Modifier.size(22.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}
