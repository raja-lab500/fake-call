package com.arpit.fakecall.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.arpit.fakecall.data.FakeCallStore
import com.arpit.fakecall.model.FakeContact
import com.arpit.fakecall.model.ScheduledCallInfo

object FakeCallScheduler {
    const val EXTRA_CALLER_NAME = "extra_caller_name"
    const val EXTRA_CALLER_NUMBER = "extra_caller_number"
    const val EXTRA_CALLER_LABEL = "extra_caller_label"
    const val EXTRA_VOICE_PRESET = "extra_voice_preset"
    const val EXTRA_AVATAR_COLOR = "extra_avatar_color"
    const val EXTRA_IS_OUTGOING = "extra_is_outgoing"
    const val EXTRA_IS_SPAM = "extra_is_spam"
    const val EXTRA_CARD_PHOTO_URI = "extra_card_photo_uri"
    const val EXTRA_CARD_BACKDROP = "extra_card_backdrop"
    const val EXTRA_CARD_FONT = "extra_card_font"
    const val EXTRA_CARD_NAME_COLOR = "extra_card_name_color"
    const val EXTRA_CUSTOM_AUDIO_URI = "extra_custom_audio_uri"

    private const val REQUEST_CODE = 4043

    fun scheduleIncomingCall(
        context: Context,
        contact: FakeContact,
        delaySeconds: Int
    ): ScheduledCallInfo {
        val triggerAt = System.currentTimeMillis() + delaySeconds.coerceAtLeast(1) * 1000L
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, FakeCallReceiver::class.java).apply {
            putExtra(EXTRA_CALLER_NAME, contact.name)
            putExtra(EXTRA_CALLER_NUMBER, contact.phoneNumber)
            putExtra(EXTRA_CALLER_LABEL, contact.label)
            putExtra(EXTRA_VOICE_PRESET, contact.voicePreset.name)
            putExtra(EXTRA_AVATAR_COLOR, contact.avatarColorHex)
            putExtra(EXTRA_IS_SPAM, contact.isSpam)
            putExtra(EXTRA_CARD_PHOTO_URI, contact.callingCardPhotoUri ?: "")
            putExtra(EXTRA_CARD_BACKDROP, contact.callingCardBackdrop.name)
            putExtra(EXTRA_CARD_FONT, contact.callingCardFont.name)
            putExtra(EXTRA_CARD_NAME_COLOR, contact.callingCardNameColorHex)
            putExtra(EXTRA_CUSTOM_AUDIO_URI, contact.customAudioUri ?: "")
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }

        val info = ScheduledCallInfo(
            callerName = contact.name,
            phoneNumber = contact.phoneNumber,
            label = contact.label,
            voicePreset = contact.voicePreset,
            triggerAtMillis = triggerAt
        )
        FakeCallStore(context).saveScheduledCall(info)
        return info
    }

    fun buildActivityIntent(
        context: Context,
        contact: FakeContact,
        isOutgoing: Boolean
    ): Intent = Intent(context, com.arpit.fakecall.ui.FakeCallActivity::class.java).apply {
        putExtra(EXTRA_CALLER_NAME, contact.name)
        putExtra(EXTRA_CALLER_NUMBER, contact.phoneNumber)
        putExtra(EXTRA_CALLER_LABEL, contact.label)
        putExtra(EXTRA_VOICE_PRESET, contact.voicePreset.name)
        putExtra(EXTRA_AVATAR_COLOR, contact.avatarColorHex)
        putExtra(EXTRA_IS_SPAM, contact.isSpam)
        putExtra(EXTRA_CARD_PHOTO_URI, contact.callingCardPhotoUri ?: "")
        putExtra(EXTRA_CARD_BACKDROP, contact.callingCardBackdrop.name)
        putExtra(EXTRA_CARD_FONT, contact.callingCardFont.name)
        putExtra(EXTRA_CARD_NAME_COLOR, contact.callingCardNameColorHex)
        putExtra(EXTRA_CUSTOM_AUDIO_URI, contact.customAudioUri ?: "")
        putExtra(EXTRA_IS_OUTGOING, isOutgoing)
    }

    fun cancelScheduledCall(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, FakeCallReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        FakeCallStore(context).clearScheduledCall()
    }
}
