package com.arpit.fakecall

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.arpit.fakecall.data.FakeCallStore
import com.arpit.fakecall.model.AppSettings
import com.arpit.fakecall.model.CallLogEntry
import com.arpit.fakecall.model.FakeContact
import com.arpit.fakecall.model.ScheduledCallInfo
import com.arpit.fakecall.scheduler.FakeCallScheduler
import com.arpit.fakecall.ui.components.ContactActionDialog
import com.arpit.fakecall.ui.components.ContactEditorDialog
import com.arpit.fakecall.ui.screens.ContactsScreen
import com.arpit.fakecall.ui.screens.GooglePhoneSettingsScreen
import com.arpit.fakecall.ui.screens.HomeRecentsScreen
import com.arpit.fakecall.ui.screens.KeypadScreen
import com.arpit.fakecall.ui.theme.FakeCallDialerTheme
import com.arpit.fakecall.ui.theme.LocalDialerPalette
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var store: FakeCallStore
    private var pendingPhotoUri = mutableStateOf<String?>(null)
    private var pendingAudioUri = mutableStateOf<String?>(null)

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val pickPhotoLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                runCatching {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                pendingPhotoUri.value = uri.toString()
            }
        }

    private val pickAudioLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                runCatching {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                pendingAudioUri.value = uri.toString()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = FakeCallStore(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            var settings by remember { mutableStateOf(store.getSettings()) }

            FakeCallDialerTheme(style = settings.themeStyle) {
                DialerAppRoot(
                    store = store,
                    settings = settings,
                    pickedPhotoUri = pendingPhotoUri.value,
                    pickedAudioUri = pendingAudioUri.value,
                    onPickPhoto = { pickPhotoLauncher.launch(arrayOf("image/*")) },
                    onPickAudio = { pickAudioLauncher.launch(arrayOf("audio/*")) },
                    onClearPickedMedia = {
                        pendingPhotoUri.value = null
                        pendingAudioUri.value = null
                    },
                    onUpdateSettings = { updated ->
                        settings = updated
                        store.saveSettings(updated)
                    },
                    onLaunchCallNow = { contact, outgoing ->
                        startActivity(FakeCallScheduler.buildActivityIntent(this, contact, outgoing))
                    },
                    onScheduleCall = { contact, delaySec ->
                        val info = FakeCallScheduler.scheduleIncomingCall(this, contact, delaySec)
                        Toast.makeText(this, "Incoming call from ${contact.name} in ${delaySec}s", Toast.LENGTH_SHORT).show()
                        info
                    },
                    onCancelScheduled = {
                        FakeCallScheduler.cancelScheduledCall(this)
                        Toast.makeText(this, "Scheduled call cancelled", Toast.LENGTH_SHORT).show()
                    },
                    onToast = { msg -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show() }
                )
            }
        }
    }
}

@Composable
private fun DialerAppRoot(
    store: FakeCallStore,
    settings: AppSettings,
    pickedPhotoUri: String?,
    pickedAudioUri: String?,
    onPickPhoto: () -> Unit,
    onPickAudio: () -> Unit,
    onClearPickedMedia: () -> Unit,
    onUpdateSettings: (AppSettings) -> Unit,
    onLaunchCallNow: (FakeContact, Boolean) -> Unit,
    onScheduleCall: (FakeContact, Int) -> ScheduledCallInfo,
    onCancelScheduled: () -> Unit,
    onToast: (String) -> Unit
) {
    val palette = LocalDialerPalette.current
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showSettingsScreen by remember { mutableStateOf(false) }
    var contacts by remember { mutableStateOf(store.getContacts()) }
    var logs by remember { mutableStateOf(store.getCallLogs()) }
    var scheduledCall by remember { mutableStateOf(store.getScheduledCall()) }

    var activeContactForSheet by remember { mutableStateOf<FakeContact?>(null) }
    var editingContact by remember { mutableStateOf<FakeContact?>(null) }
    var showCreateContact by remember { mutableStateOf(false) }

    if (showSettingsScreen) {
        Box(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            GooglePhoneSettingsScreen(
                settings = settings,
                onUpdateSettings = onUpdateSettings,
                onBack = { showSettingsScreen = false }
            )
        }
        return
    }

    fun contactFromLog(log: CallLogEntry): FakeContact {
        return contacts.find {
            it.name.equals(log.callerName, ignoreCase = true) ||
                it.phoneNumber.replace(" ", "") == log.phoneNumber.replace(" ", "")
        } ?: FakeContact(
            name = log.callerName,
            phoneNumber = log.phoneNumber,
            label = log.label,
            isSpam = log.isSpam,
            avatarColorHex = log.avatarColorHex,
            callingCardPhotoUri = log.callingCardPhotoUri,
            callingCardBackdrop = log.callingCardBackdrop,
            voicePreset = settings.defaultVoicePreset
        )
    }

    // Authentic Google Phone Left Navigation Drawer (matches video 01:53)
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = palette.surfaceCard,
                modifier = Modifier.width(290.dp)
            ) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Phone",
                    color = palette.textPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
                )

                val itemColors = NavigationDrawerItemDefaults.colors(
                    unselectedContainerColor = Color.Transparent,
                    unselectedIconColor = palette.textSecondary,
                    unselectedTextColor = palette.textPrimary
                )

                NavigationDrawerItem(
                    label = { Text("Contacts") },
                    selected = false,
                    icon = { Icon(Icons.Default.Group, contentDescription = null) },
                    colors = itemColors,
                    onClick = {
                        selectedTab = 1
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Settings") },
                    selected = false,
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    colors = itemColors,
                    onClick = {
                        scope.launch { drawerState.close() }
                        showSettingsScreen = true
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Clear call history") },
                    selected = false,
                    icon = { Icon(Icons.Default.DeleteSweep, contentDescription = null) },
                    colors = itemColors,
                    onClick = {
                        store.clearCallLogs()
                        logs = emptyList()
                        scope.launch { drawerState.close() }
                        onToast("Call history cleared")
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Help & stealth codes") },
                    selected = false,
                    icon = { Icon(Icons.Default.HelpOutline, contentDescription = null) },
                    colors = itemColors,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onToast("Dial *05# / *15# / *30# or flip phone face down to silence")
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    ) {
        Scaffold(
            containerColor = palette.background,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            bottomBar = {
                DialerBottomBar(
                    selectedTab = selectedTab,
                    onSelectTab = {
                        selectedTab = it
                        logs = store.getCallLogs()
                        scheduledCall = store.getScheduledCall()
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    0 -> HomeRecentsScreen(
                        logs = logs,
                        favourites = contacts.filter { it.isFavourite },
                        scheduledCall = scheduledCall,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onAddFavourite = {
                            onClearPickedMedia()
                            editingContact = null
                            showCreateContact = true
                        },
                        onTriggerContactSheet = { activeContactForSheet = it },
                        onStartOutgoingFromLog = { log -> onLaunchCallNow(contactFromLog(log), true) },
                        onIncomingNowFromLog = { log -> onLaunchCallNow(contactFromLog(log), false) },
                        onScheduleFromLog = { log -> activeContactForSheet = contactFromLog(log) },
                        onBlockFromLog = { log ->
                            val updated = settings.copy(blockedNumbers = (settings.blockedNumbers + log.phoneNumber).distinct())
                            onUpdateSettings(updated)
                            onToast("Blocked ${log.callerName}")
                        },
                        onCancelScheduled = {
                            onCancelScheduled()
                            scheduledCall = null
                        }
                    )

                    1 -> ContactsScreen(
                        contacts = contacts,
                        sortOrder = settings.nameSortOrder,
                        nameFormat = settings.nameDisplayFormat,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onCreateContactClick = {
                            onClearPickedMedia()
                            editingContact = null
                            showCreateContact = true
                        },
                        onContactClick = { activeContactForSheet = it }
                    )

                    2 -> KeypadScreen(
                        contacts = contacts,
                        dialPadTonesEnabled = settings.dialPadTones,
                        onFakeOutgoingCall = { number ->
                            val matched = contacts.find {
                                it.phoneNumber.replace(" ", "") == number.replace(" ", "")
                            } ?: FakeContact(name = number, phoneNumber = number, voicePreset = settings.defaultVoicePreset)
                            onLaunchCallNow(matched, true)
                        },
                        onSelectMatchedContact = { activeContactForSheet = it },
                        onScheduleFakeIncoming = { number, delaySec ->
                            val target = if (number.isBlank()) {
                                contacts.firstOrNull { it.name.equals(settings.defaultCallerName, true) }
                                    ?: FakeContact(name = settings.defaultCallerName, phoneNumber = settings.defaultCallerNumber, voicePreset = settings.defaultVoicePreset)
                            } else {
                                FakeContact(name = number, phoneNumber = number, voicePreset = settings.defaultVoicePreset)
                            }
                            scheduledCall = onScheduleCall(target, delaySec)
                        },
                        onOpenScheduleForNumber = { number ->
                            val target = if (number.isBlank()) {
                                contacts.firstOrNull { it.name.equals(settings.defaultCallerName, true) }
                                    ?: FakeContact(name = settings.defaultCallerName, phoneNumber = settings.defaultCallerNumber, voicePreset = settings.defaultVoicePreset)
                            } else {
                                FakeContact(name = number, phoneNumber = number, voicePreset = settings.defaultVoicePreset)
                            }
                            activeContactForSheet = target
                        }
                    )
                }
            }
        }
    }

    activeContactForSheet?.let { contact ->
        ContactActionDialog(
            contact = contact,
            onDismiss = { activeContactForSheet = null },
            onIncomingNow = { c ->
                activeContactForSheet = null
                onLaunchCallNow(c, false)
            },
            onScheduleIncoming = { c, delaySec ->
                activeContactForSheet = null
                scheduledCall = onScheduleCall(c, delaySec)
            },
            onFakeOutgoing = { c ->
                activeContactForSheet = null
                onLaunchCallNow(c, true)
            },
            onEditCallingCard = { c ->
                activeContactForSheet = null
                onClearPickedMedia()
                editingContact = c
                showCreateContact = true
            },
            onToggleFavourite = { c ->
                val updated = contacts.map { if (it.id == c.id) it.copy(isFavourite = !it.isFavourite) else it }
                contacts = updated
                store.saveContacts(updated)
                activeContactForSheet = c.copy(isFavourite = !c.isFavourite)
            },
            onDeleteContact = { c ->
                val updated = contacts.filterNot { it.id == c.id }
                contacts = updated
                store.saveContacts(updated)
                activeContactForSheet = null
            }
        )
    }

    if (showCreateContact) {
        ContactEditorDialog(
            initialContact = editingContact,
            pickedPhotoUri = pickedPhotoUri,
            pickedAudioUri = pickedAudioUri,
            onPickPhoto = onPickPhoto,
            onPickAudio = onPickAudio,
            onDismiss = {
                showCreateContact = false
                editingContact = null
                onClearPickedMedia()
            },
            onSave = { saved ->
                val exists = contacts.any { it.id == saved.id }
                val updated = if (exists) contacts.map { if (it.id == saved.id) saved else it } else contacts + saved
                contacts = updated
                store.saveContacts(updated)
                showCreateContact = false
                editingContact = null
                onClearPickedMedia()
            }
        )
    }
}

@Composable
private fun DialerBottomBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val palette = LocalDialerPalette.current
    val items = listOf(
        Triple("Home", Icons.Default.Home, 0),
        Triple("Contacts", Icons.Default.Group, 1),
        Triple("Keypad", Icons.Default.Dialpad, 2)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.navBar)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (label, icon, index) ->
            val selected = selectedTab == index
            val isKeypad = index == 2
            val pillColor = when {
                selected && isKeypad -> palette.keypadPillActive
                selected -> palette.activePill
                else -> Color.Transparent
            }
            val labelColor = when {
                selected && isKeypad -> palette.keypadLabelActive
                selected -> palette.accent
                else -> palette.textSecondary
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(96.dp)
                    .clickable { onSelectTab(index) }
            ) {
                Box(
                    modifier = Modifier
                        .width(62.dp)
                        .height(32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(pillColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (selected) palette.activePillText else palette.textSecondary,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    color = labelColor,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}
