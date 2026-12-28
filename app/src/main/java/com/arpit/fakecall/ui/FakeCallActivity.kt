package com.arpit.fakecall.ui

import android.app.KeyguardManager
import android.app.NotificationManager
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddIcCall
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Report
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arpit.fakecall.audio.FakeCallAudioManager
import com.arpit.fakecall.data.FakeCallStore
import com.arpit.fakecall.model.AnswerGestureMode
import com.arpit.fakecall.model.CallDirection
import com.arpit.fakecall.model.CallLogEntry
import com.arpit.fakecall.model.CallingCardBackdrop
import com.arpit.fakecall.model.CallingCardFontStyle
import com.arpit.fakecall.model.VoiceScriptPreset
import com.arpit.fakecall.scheduler.FakeCallReceiver
import com.arpit.fakecall.scheduler.FakeCallScheduler
import com.arpit.fakecall.ui.components.fontFamilyFor
import com.arpit.fakecall.ui.components.rememberUriImageBitmap
import com.arpit.fakecall.ui.theme.FakeCallDialerTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

enum class CallStage {
    INCOMING,
    OUTGOING_DIALING,
    ACTIVE
}

class FakeCallActivity : ComponentActivity(), SensorEventListener {

    private lateinit var audioManager: FakeCallAudioManager
    private lateinit var store: FakeCallStore
    private var sensorManager: SensorManager? = null
    private var proximitySensor: Sensor? = null
    private var accelerometer: Sensor? = null

    private var nearEarState = mutableStateOf(false)
    private var callStageState = mutableStateOf(CallStage.INCOMING)
    private var silencedByFlipState = mutableStateOf(false)
    private var elapsedSeconds = 0
    private var callLogged = false
    private var flipToSilenceEnabled = true

    private var callerName = "Office"
    private var callerNumber = "+91 98110 44582"
    private var callerLabel = "Mobile"
    private var avatarColor = 0xFF1A73E8
    private var isSpam = false
    private var cardPhotoUri: String? = null
    private var cardBackdrop = CallingCardBackdrop.STUDIO_SLATE
    private var cardFont = CallingCardFontStyle.SANS_MODERN
    private var cardNameColor = 0xFFFFFFFF
    private var customAudioUri: String? = null
    private var isOutgoing = false
    private var voicePreset = VoiceScriptPreset.URGENT_WORK

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            km.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(FakeCallReceiver.NOTIFICATION_ID)

        store = FakeCallStore(this)
        audioManager = FakeCallAudioManager(this)
        val settings = store.getSettings()
        flipToSilenceEnabled = settings.flipToSilence

        callerName = intent.getStringExtra(FakeCallScheduler.EXTRA_CALLER_NAME) ?: settings.defaultCallerName
        callerNumber = intent.getStringExtra(FakeCallScheduler.EXTRA_CALLER_NUMBER) ?: settings.defaultCallerNumber
        callerLabel = intent.getStringExtra(FakeCallScheduler.EXTRA_CALLER_LABEL) ?: "Mobile"
        avatarColor = intent.getLongExtra(FakeCallScheduler.EXTRA_AVATAR_COLOR, 0xFF1A73E8)
        isSpam = intent.getBooleanExtra(FakeCallScheduler.EXTRA_IS_SPAM, false)
        cardPhotoUri = intent.getStringExtra(FakeCallScheduler.EXTRA_CARD_PHOTO_URI)?.ifBlank { null }
        cardBackdrop = runCatching {
            CallingCardBackdrop.valueOf(
                intent.getStringExtra(FakeCallScheduler.EXTRA_CARD_BACKDROP) ?: CallingCardBackdrop.STUDIO_SLATE.name
            )
        }.getOrDefault(CallingCardBackdrop.STUDIO_SLATE)
        cardFont = runCatching {
            CallingCardFontStyle.valueOf(
                intent.getStringExtra(FakeCallScheduler.EXTRA_CARD_FONT) ?: CallingCardFontStyle.SANS_MODERN.name
            )
        }.getOrDefault(CallingCardFontStyle.SANS_MODERN)
        cardNameColor = intent.getLongExtra(FakeCallScheduler.EXTRA_CARD_NAME_COLOR, 0xFFFFFFFF)
        customAudioUri = intent.getStringExtra(FakeCallScheduler.EXTRA_CUSTOM_AUDIO_URI)?.ifBlank { null }
        isOutgoing = intent.getBooleanExtra(FakeCallScheduler.EXTRA_IS_OUTGOING, false)
        voicePreset = runCatching {
            VoiceScriptPreset.valueOf(
                intent.getStringExtra(FakeCallScheduler.EXTRA_VOICE_PRESET) ?: settings.defaultVoicePreset.name
            )
        }.getOrDefault(settings.defaultVoicePreset)

        callStageState.value = if (isOutgoing) CallStage.OUTGOING_DIALING else CallStage.INCOMING
        if (isOutgoing) {
            if (settings.outgoingRingbackTone) audioManager.startOutgoingRingback()
        } else {
            audioManager.startRinging(
                vibrateEnabled = settings.vibrateForCalls,
                callerName = callerName,
                announcementMode = settings.callerIdAnnouncement
            )
        }

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        if (settings.proximityScreenOff) {
            proximitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        }
        if (settings.flipToSilence) {
            accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        }

        setContent {
            FakeCallDialerTheme(style = settings.themeStyle) {
                GoogleDialerExpressiveCallScreen(
                    callerName = callerName,
                    callerNumber = callerNumber,
                    callerLabel = callerLabel,
                    simLabel = settings.callingAccount.label,
                    avatarColorHex = avatarColor,
                    isSpamAlert = isSpam && settings.callerIdAndSpam,
                    cardPhotoUri = cardPhotoUri,
                    cardBackdrop = cardBackdrop,
                    cardFont = cardFont,
                    cardNameColorHex = cardNameColor,
                    gestureMode = settings.answerGestureMode,
                    quickResponses = settings.quickResponses,
                    autoRecord = settings.autoRecordUnknown,
                    stage = callStageState.value,
                    isNearEar = nearEarState.value && callStageState.value != CallStage.INCOMING,
                    silencedByFlip = silencedByFlipState.value,
                    onAnswer = {
                        audioManager.stopRinging()
                        callStageState.value = CallStage.ACTIVE
                        if (settings.simulateVoiceByDefault || !customAudioUri.isNullOrBlank()) {
                            audioManager.startVoicePlayback(customAudioUri, voicePreset, speakerOn = false)
                        } else {
                            audioManager.configureCallAudio(speakerOn = false)
                        }
                    },
                    onOutgoingConnected = {
                        audioManager.stopOutgoingRingback()
                        callStageState.value = CallStage.ACTIVE
                        if (settings.simulateVoiceByDefault || !customAudioUri.isNullOrBlank()) {
                            audioManager.startVoicePlayback(customAudioUri, voicePreset, speakerOn = false)
                        } else {
                            audioManager.configureCallAudio(speakerOn = false)
                        }
                    },
                    onSpeakerToggle = { speakerOn -> audioManager.configureCallAudio(speakerOn) },
                    onHoldToggle = { onHold -> audioManager.pauseVoice(onHold) },
                    onQuickReplyDecline = { msg ->
                        Toast.makeText(this, "Sent: \"$msg\"", Toast.LENGTH_SHORT).show()
                        finishAndLog(answered = false)
                    },
                    onTick = { seconds -> elapsedSeconds = seconds },
                    onDeclineOrEnd = { answered -> finishAndLog(answered) }
                )
            }
        }
    }

    private fun finishAndLog(answered: Boolean) {
        if (!callLogged) {
            callLogged = true
            val direction = when {
                isOutgoing -> CallDirection.OUTGOING
                answered -> CallDirection.INCOMING
                else -> CallDirection.MISSED
            }
            store.addCallLog(
                CallLogEntry(
                    callerName = callerName,
                    phoneNumber = callerNumber,
                    label = callerLabel,
                    direction = direction,
                    timestampMillis = System.currentTimeMillis(),
                    durationSeconds = if (answered) elapsedSeconds else 0,
                    isHd = true,
                    isSpam = isSpam,
                    avatarColorHex = avatarColor,
                    callingCardPhotoUri = cardPhotoUri,
                    callingCardBackdrop = cardBackdrop
                )
            )
        }
        audioManager.release()
        finish()
    }

    override fun onResume() {
        super.onResume()
        proximitySensor?.let { sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
        accelerometer?.let { sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
    }

    override fun onPause() {
        super.onPause()
        sensorManager?.unregisterListener(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        audioManager.release()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        when (event?.sensor?.type) {
            Sensor.TYPE_PROXIMITY -> {
                val maxRange = proximitySensor?.maximumRange ?: 5f
                nearEarState.value = event.values[0] < maxRange && event.values[0] < 3f
            }
            Sensor.TYPE_ACCELEROMETER -> {
                // Flip to Silence: when phone is flipped face-down (z < -7.5 m/s^2) while ringing
                if (flipToSilenceEnabled && callStageState.value == CallStage.INCOMING && !silencedByFlipState.value) {
                    val z = event.values[2]
                    if (z < -7.5f) {
                        silencedByFlipState.value = true
                        audioManager.stopRinging()
                    }
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}

@Composable
private fun GoogleDialerExpressiveCallScreen(
    callerName: String,
    callerNumber: String,
    callerLabel: String,
    simLabel: String,
    avatarColorHex: Long,
    isSpamAlert: Boolean,
    cardPhotoUri: String?,
    cardBackdrop: CallingCardBackdrop,
    cardFont: CallingCardFontStyle,
    cardNameColorHex: Long,
    gestureMode: AnswerGestureMode,
    quickResponses: List<String>,
    autoRecord: Boolean,
    stage: CallStage,
    isNearEar: Boolean,
    silencedByFlip: Boolean,
    onAnswer: () -> Unit,
    onOutgoingConnected: () -> Unit,
    onSpeakerToggle: (Boolean) -> Unit,
    onHoldToggle: (Boolean) -> Unit,
    onQuickReplyDecline: (String) -> Unit,
    onTick: (Int) -> Unit,
    onDeclineOrEnd: (Boolean) -> Unit
) {
    var seconds by remember { mutableIntStateOf(0) }
    var isMuted by remember { mutableStateOf(false) }
    var isSpeaker by remember { mutableStateOf(false) }
    var isHold by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(autoRecord) }
    var isBluetooth by remember { mutableStateOf(false) }
    var showInCallKeypad by remember { mutableStateOf(false) }
    var showMoreDialog by remember { mutableStateOf(false) }
    var inCallDigits by remember { mutableStateOf("") }
    var showQuickReplyDialog by remember { mutableStateOf(false) }

    val cardBitmap = rememberUriImageBitmap(cardPhotoUri, maxDim = 1280)

    LaunchedEffect(stage) {
        if (stage == CallStage.OUTGOING_DIALING) {
            delay(2700)
            onOutgoingConnected()
        } else if (stage == CallStage.ACTIVE) {
            while (true) {
                delay(1000)
                if (!isHold) {
                    seconds += 1
                    onTick(seconds)
                }
            }
        }
    }

    if (isNearEar) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black))
        return
    }

    val backdropBrush = if (isSpamAlert) {
        Brush.verticalGradient(listOf(Color(0xFF6B1111), Color(0xFF3A0B0B), Color(0xFF140707)))
    } else {
        Brush.verticalGradient(
            listOf(Color(cardBackdrop.topColor), Color(cardBackdrop.midColor), Color(cardBackdrop.bottomColor))
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(backdropBrush)) {
        if (cardBitmap != null && !isSpamAlert) {
            Image(bitmap = cardBitmap, contentDescription = callerName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.44f), Color.Transparent, Color.Black.copy(alpha = 0.56f)))
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val statusText = when (stage) {
                CallStage.INCOMING -> if (silencedByFlip) "Silenced • $simLabel" else "Incoming call • $simLabel"
                CallStage.OUTGOING_DIALING -> "Calling..."
                CallStage.ACTIVE -> {
                    val m = seconds / 60
                    val s = seconds % 60
                    val rec = if (isRecording) " • REC" else ""
                    if (isHold) "On hold • %02d:%02d".format(m, s) else "HD • %02d:%02d$rec".format(m, s)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (stage == CallStage.ACTIVE && isRecording) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEA4335))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = statusText,
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (isSpamAlert) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFFD93025)) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Report, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Suspected spam", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = callerName,
                color = Color(cardNameColorHex),
                fontSize = 38.sp,
                fontFamily = fontFamilyFor(cardFont),
                fontWeight = if (cardFont == CallingCardFontStyle.CONDENSED_BOLD) FontWeight.Bold else FontWeight.Medium,
                textAlign = TextAlign.Center,
                lineHeight = 42.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "$callerLabel • $callerNumber",
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 15.sp
            )

            if (cardBitmap == null || isSpamAlert) {
                Spacer(modifier = Modifier.height(34.dp))
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .background(if (isSpamAlert) Color(0xFFC5221F) else Color(avatarColorHex)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSpamAlert) {
                        Icon(Icons.Default.Report, contentDescription = null, tint = Color.White, modifier = Modifier.size(46.dp))
                    } else {
                        Text(callerName.firstOrNull()?.uppercase() ?: "?", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (stage == CallStage.INCOMING) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFFE9EEFF).copy(alpha = 0.92f),
                    modifier = Modifier.clickable { showQuickReplyDialog = true }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Message, contentDescription = null, tint = Color(0xFF1F2430), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Message", color = Color(0xFF1F2430), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                if (gestureMode == AnswerGestureMode.HORIZONTAL_SWIPE) {
                    HorizontalSwipeAnswerBar(onDecline = { onDeclineOrEnd(false) }, onAnswer = onAnswer)
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .height(64.dp)
                                .clip(RoundedCornerShape(32.dp))
                                .background(Color(0xFFD93025))
                                .clickable { onDeclineOrEnd(false) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CallEnd, contentDescription = "Decline", tint = Color.White, modifier = Modifier.size(28.dp))
                        }

                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .height(64.dp)
                                .clip(RoundedCornerShape(32.dp))
                                .background(Color(0xFF1E8E3E))
                                .clickable { onAnswer() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "Answer", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            } else {
                // Authentic Google Phone Material 3 Expressive In-Call Bar (matches video 01:06-01:13):
                // 4 buttons in one row (Keypad, Mute, Speaker, More) + wide red End Call pill below!
                if (showInCallKeypad) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color(0xFF181B22).copy(alpha = 0.95f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        InCallDtmfKeypad(
                            digits = inCallDigits,
                            onDigit = { inCallDigits += it },
                            onHide = { showInCallKeypad = false },
                            onEndCall = { onDeclineOrEnd(stage == CallStage.ACTIVE) }
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ExpressiveInCallTile(
                                icon = Icons.Default.Dialpad,
                                label = "Keypad",
                                active = false,
                                onClick = { showInCallKeypad = true }
                            )
                            ExpressiveInCallTile(
                                icon = Icons.Default.MicOff,
                                label = "Mute",
                                active = isMuted,
                                onClick = { isMuted = !isMuted }
                            )
                            ExpressiveInCallTile(
                                icon = Icons.AutoMirrored.Filled.VolumeUp,
                                label = "Speaker",
                                active = isSpeaker,
                                onClick = {
                                    isSpeaker = !isSpeaker
                                    onSpeakerToggle(isSpeaker)
                                }
                            )
                            ExpressiveInCallTile(
                                icon = Icons.Default.MoreVert,
                                label = "More",
                                active = isHold || isRecording || isBluetooth,
                                onClick = { showMoreDialog = true }
                            )
                        }

                        // Wide Material 3 Expressive Red End-Call Pill
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.72f)
                                .height(68.dp)
                                .clip(RoundedCornerShape(34.dp))
                                .background(Color(0xFFEA4335))
                                .clickable { onDeclineOrEnd(stage == CallStage.ACTIVE) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CallEnd,
                                contentDescription = "End Call",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMoreDialog) {
        AlertDialog(
            onDismissRequest = { showMoreDialog = false },
            containerColor = Color(0xFF1E2026),
            title = { Text("More call options", color = Color.White, fontSize = 18.sp) },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ExpressiveInCallTile(
                        icon = Icons.Default.RadioButtonChecked,
                        label = if (isRecording) "Stop Rec" else "Record",
                        active = isRecording,
                        onClick = { isRecording = !isRecording }
                    )
                    ExpressiveInCallTile(
                        icon = Icons.Default.Pause,
                        label = "Hold",
                        active = isHold,
                        onClick = {
                            isHold = !isHold
                            onHoldToggle(isHold)
                        }
                    )
                    ExpressiveInCallTile(
                        icon = Icons.Default.Bluetooth,
                        label = "Bluetooth",
                        active = isBluetooth,
                        onClick = { isBluetooth = !isBluetooth }
                    )
                    ExpressiveInCallTile(
                        icon = Icons.Default.AddIcCall,
                        label = "Add call",
                        active = false,
                        onClick = { showMoreDialog = false }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showMoreDialog = false }) { Text("Done", color = Color(0xFFA8C7FA)) }
            }
        )
    }

    if (showQuickReplyDialog) {
        AlertDialog(
            onDismissRequest = { showQuickReplyDialog = false },
            containerColor = Color(0xFF1E2026),
            title = { Text("Decline with message", color = Color.White, fontSize = 18.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    quickResponses.forEach { msg ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF2B2E36),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showQuickReplyDialog = false
                                    onQuickReplyDecline(msg)
                                }
                        ) {
                            Text(msg, color = Color.White, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQuickReplyDialog = false }) { Text("Cancel", color = Color(0xFFA8C7FA)) }
            }
        )
    }
}

@Composable
private fun ExpressiveInCallTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(if (active) RoundedCornerShape(20.dp) else CircleShape)
                .background(if (active) Color.White else Color(0xFF282C35).copy(alpha = 0.9f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color(0xFF14171E) else Color.White,
                modifier = Modifier.size(25.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = label, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
    }
}

@Composable
private fun HorizontalSwipeAnswerBar(
    onDecline: () -> Unit,
    onAnswer: () -> Unit
) {
    val trackWidthDp = 312.dp
    val thumbSizeDp = 64.dp
    val density = LocalDensity.current
    val maxOffsetPx = with(density) { ((trackWidthDp - thumbSizeDp) / 2 - 8.dp).toPx() }
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val progress = (offsetX.value / maxOffsetPx).coerceIn(-1f, 1f)
    val iconColor = when {
        progress < -0.1f -> lerp(Color(0xFF1F2430), Color(0xFFD93025), abs(progress))
        progress > 0.1f -> lerp(Color(0xFF1F2430), Color(0xFF1E8E3E), abs(progress))
        else -> Color(0xFF1F2430)
    }

    Box(
        modifier = Modifier
            .width(trackWidthDp)
            .height(78.dp)
            .clip(RoundedCornerShape(39.dp))
            .background(Color(0xFFDDE5FF).copy(alpha = 0.90f)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Decline", color = Color(0xFF1F2430).copy(alpha = (1f - (-progress).coerceAtLeast(0f)).coerceIn(0.2f, 1f)), fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text("Answer", color = Color(0xFF1F2430).copy(alpha = (1f - progress.coerceAtLeast(0f)).coerceIn(0.2f, 1f)), fontSize = 15.sp, fontWeight = FontWeight.Medium)
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .size(thumbSizeDp)
                .clip(CircleShape)
                .background(Color.White)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                when {
                                    offsetX.value <= -maxOffsetPx * 0.62f -> onDecline()
                                    offsetX.value >= maxOffsetPx * 0.62f -> onAnswer()
                                    else -> offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                                }
                            }
                        },
                        onDragCancel = { scope.launch { offsetX.animateTo(0f) } },
                        onHorizontalDrag = { _, dragAmount ->
                            scope.launch { offsetX.snapTo((offsetX.value + dragAmount).coerceIn(-maxOffsetPx, maxOffsetPx)) }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (progress < -0.2f) Icons.Default.CallEnd else Icons.Default.Call,
                contentDescription = "Swipe to answer or decline",
                tint = iconColor,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun InCallDtmfKeypad(
    digits: String,
    onDigit: (String) -> Unit,
    onHide: () -> Unit,
    onEndCall: () -> Unit
) {
    val toneGen = remember { runCatching { ToneGenerator(AudioManager.STREAM_DTMF, 60) }.getOrNull() }
    DisposableEffect(Unit) { onDispose { runCatching { toneGen?.release() } } }

    val grid = listOf(
        listOf("1" to ToneGenerator.TONE_DTMF_1, "2" to ToneGenerator.TONE_DTMF_2, "3" to ToneGenerator.TONE_DTMF_3),
        listOf("4" to ToneGenerator.TONE_DTMF_4, "5" to ToneGenerator.TONE_DTMF_5, "6" to ToneGenerator.TONE_DTMF_6),
        listOf("7" to ToneGenerator.TONE_DTMF_7, "8" to ToneGenerator.TONE_DTMF_8, "9" to ToneGenerator.TONE_DTMF_9),
        listOf("*" to ToneGenerator.TONE_DTMF_S, "0" to ToneGenerator.TONE_DTMF_0, "#" to ToneGenerator.TONE_DTMF_P)
    )

    Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(digits.ifEmpty { "Keypad" }, color = Color.White, fontSize = 20.sp, maxLines = 1)
        grid.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                row.forEach { (d, tone) ->
                    Box(
                        modifier = Modifier
                            .size(64.dp, 48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFF282C35))
                            .clickable {
                                runCatching { toneGen?.startTone(tone, 80) }
                                onDigit(d)
                            },
                        contentAlignment = Alignment.Center
                    ) { Text(d, color = Color.White, fontSize = 22.sp) }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(56.dp).clip(CircleShape).background(Color(0xFF282C35)).clickable { onHide() },
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Hide", tint = Color.White) }

            Box(
                modifier = Modifier.width(108.dp).height(58.dp).clip(RoundedCornerShape(29.dp)).background(Color(0xFFEA4335)).clickable { onEndCall() },
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.CallEnd, contentDescription = "End Call", tint = Color.White, modifier = Modifier.size(28.dp)) }

            Spacer(modifier = Modifier.size(56.dp))
        }
    }
}
