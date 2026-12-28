package com.arpit.fakecall.service

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import com.arpit.fakecall.data.FakeCallStore
import com.arpit.fakecall.model.FakeContact
import com.arpit.fakecall.scheduler.FakeCallScheduler

class FakeCallTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        val scheduled = FakeCallStore(applicationContext).getScheduledCall()
        qsTile?.apply {
            state = if (scheduled != null) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = if (scheduled != null) "Call Armed" else "Quick Call"
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val store = FakeCallStore(applicationContext)
        val existing = store.getScheduledCall()
        if (existing != null) {
            FakeCallScheduler.cancelScheduledCall(applicationContext)
            Toast.makeText(applicationContext, "Scheduled call cancelled", Toast.LENGTH_SHORT).show()
            qsTile?.apply {
                state = Tile.STATE_INACTIVE
                label = "Quick Call"
                updateTile()
            }
        } else {
            val settings = store.getSettings()
            val matched = store.getContacts().firstOrNull {
                it.name.equals(settings.defaultCallerName, ignoreCase = true)
            } ?: FakeContact(
                name = settings.defaultCallerName,
                phoneNumber = settings.defaultCallerNumber,
                voicePreset = settings.defaultVoicePreset
            )

            FakeCallScheduler.scheduleIncomingCall(
                context = applicationContext,
                contact = matched,
                delaySeconds = settings.quickTileDelaySeconds
            )
            Toast.makeText(
                applicationContext,
                "Incoming call from ${matched.name} in ${settings.quickTileDelaySeconds}s",
                Toast.LENGTH_SHORT
            ).show()
            qsTile?.apply {
                state = Tile.STATE_ACTIVE
                label = "Call Armed"
                updateTile()
            }
        }
    }
}
