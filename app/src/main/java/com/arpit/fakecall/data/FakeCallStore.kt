package com.arpit.fakecall.data

import android.content.Context
import com.arpit.fakecall.model.AnswerGestureMode
import com.arpit.fakecall.model.AppSettings
import com.arpit.fakecall.model.CallDirection
import com.arpit.fakecall.model.CallLogEntry
import com.arpit.fakecall.model.CallerIdAnnouncementMode
import com.arpit.fakecall.model.CallingAccountSim
import com.arpit.fakecall.model.CallingCardBackdrop
import com.arpit.fakecall.model.CallingCardFontStyle
import com.arpit.fakecall.model.DefaultPresets
import com.arpit.fakecall.model.DialerThemeStyle
import com.arpit.fakecall.model.FakeContact
import com.arpit.fakecall.model.NameDisplayFormat
import com.arpit.fakecall.model.NameSortOrder
import com.arpit.fakecall.model.ScheduledCallInfo
import com.arpit.fakecall.model.VoiceScriptPreset
import org.json.JSONArray
import org.json.JSONObject

class FakeCallStore(context: Context) {
    private val prefs = context.getSharedPreferences("fake_call_v3_prefs", Context.MODE_PRIVATE)

    fun getContacts(): List<FakeContact> {
        val raw = prefs.getString(KEY_CONTACTS, null)
        if (raw == null) {
            val defaults = DefaultPresets.initialContacts()
            saveContacts(defaults)
            return defaults
        }
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                FakeContact(
                    id = o.optString("id"),
                    name = o.optString("name"),
                    phoneNumber = o.optString("phoneNumber"),
                    label = o.optString("label", "Mobile"),
                    avatarColorHex = o.optLong("avatarColorHex", 0xFF1A73E8),
                    isFavourite = o.optBoolean("isFavourite", false),
                    isSpam = o.optBoolean("isSpam", false),
                    voicePreset = runCatching {
                        VoiceScriptPreset.valueOf(o.optString("voicePreset", VoiceScriptPreset.URGENT_WORK.name))
                    }.getOrDefault(VoiceScriptPreset.URGENT_WORK),
                    callingCardPhotoUri = o.optString("callingCardPhotoUri", "").ifBlank { null },
                    callingCardBackdrop = runCatching {
                        CallingCardBackdrop.valueOf(o.optString("callingCardBackdrop", CallingCardBackdrop.STUDIO_SLATE.name))
                    }.getOrDefault(CallingCardBackdrop.STUDIO_SLATE),
                    callingCardFont = runCatching {
                        CallingCardFontStyle.valueOf(o.optString("callingCardFont", CallingCardFontStyle.SANS_MODERN.name))
                    }.getOrDefault(CallingCardFontStyle.SANS_MODERN),
                    callingCardNameColorHex = o.optLong("callingCardNameColorHex", 0xFFFFFFFF),
                    customAudioUri = o.optString("customAudioUri", "").ifBlank { null }
                )
            }
        }.getOrElse { DefaultPresets.initialContacts() }
    }

    fun saveContacts(contacts: List<FakeContact>) {
        val arr = JSONArray()
        contacts.forEach { c ->
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("phoneNumber", c.phoneNumber)
                    put("label", c.label)
                    put("avatarColorHex", c.avatarColorHex)
                    put("isFavourite", c.isFavourite)
                    put("isSpam", c.isSpam)
                    put("voicePreset", c.voicePreset.name)
                    put("callingCardPhotoUri", c.callingCardPhotoUri ?: "")
                    put("callingCardBackdrop", c.callingCardBackdrop.name)
                    put("callingCardFont", c.callingCardFont.name)
                    put("callingCardNameColorHex", c.callingCardNameColorHex)
                    put("customAudioUri", c.customAudioUri ?: "")
                }
            )
        }
        prefs.edit().putString(KEY_CONTACTS, arr.toString()).apply()
    }

    fun getCallLogs(): List<CallLogEntry> {
        val raw = prefs.getString(KEY_LOGS, null)
        if (raw == null) {
            val defaults = DefaultPresets.initialLogs()
            saveCallLogs(defaults)
            return defaults
        }
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                CallLogEntry(
                    id = o.optString("id"),
                    callerName = o.optString("callerName"),
                    phoneNumber = o.optString("phoneNumber"),
                    label = o.optString("label", "Mobile"),
                    direction = runCatching {
                        CallDirection.valueOf(o.optString("direction", CallDirection.INCOMING.name))
                    }.getOrDefault(CallDirection.INCOMING),
                    timestampMillis = o.optLong("timestampMillis", System.currentTimeMillis()),
                    durationSeconds = o.optInt("durationSeconds", 0),
                    isHd = o.optBoolean("isHd", true),
                    isSpam = o.optBoolean("isSpam", false),
                    avatarColorHex = o.optLong("avatarColorHex", 0xFF1A73E8),
                    callingCardPhotoUri = o.optString("callingCardPhotoUri", "").ifBlank { null },
                    callingCardBackdrop = runCatching {
                        CallingCardBackdrop.valueOf(o.optString("callingCardBackdrop", CallingCardBackdrop.STUDIO_SLATE.name))
                    }.getOrDefault(CallingCardBackdrop.STUDIO_SLATE)
                )
            }
        }.getOrElse { DefaultPresets.initialLogs() }
    }

    fun addCallLog(entry: CallLogEntry) {
        val current = getCallLogs().toMutableList()
        current.add(0, entry)
        saveCallLogs(current.take(80))
    }

    fun clearCallLogs() {
        saveCallLogs(emptyList())
    }

    fun saveCallLogs(logs: List<CallLogEntry>) {
        val arr = JSONArray()
        logs.forEach { l ->
            arr.put(
                JSONObject().apply {
                    put("id", l.id)
                    put("callerName", l.callerName)
                    put("phoneNumber", l.phoneNumber)
                    put("label", l.label)
                    put("direction", l.direction.name)
                    put("timestampMillis", l.timestampMillis)
                    put("durationSeconds", l.durationSeconds)
                    put("isHd", l.isHd)
                    put("isSpam", l.isSpam)
                    put("avatarColorHex", l.avatarColorHex)
                    put("callingCardPhotoUri", l.callingCardPhotoUri ?: "")
                    put("callingCardBackdrop", l.callingCardBackdrop.name)
                }
            )
        }
        prefs.edit().putString(KEY_LOGS, arr.toString()).apply()
    }

    fun getSettings(): AppSettings {
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return AppSettings()
        return runCatching {
            val o = JSONObject(raw)
            val blockedArr = o.optJSONArray("blockedNumbers")
            val blocked = if (blockedArr != null) {
                List(blockedArr.length()) { blockedArr.optString(it) }.filter { it.isNotBlank() }
            } else listOf("+91 14080 99210")

            val qrArr = o.optJSONArray("quickResponses")
            val quickResponses = if (qrArr != null && qrArr.length() > 0) {
                List(qrArr.length()) { qrArr.optString(it) }.filter { it.isNotBlank() }
            } else DefaultPresets.quickDeclineMessages

            AppSettings(
                themeStyle = runCatching { DialerThemeStyle.valueOf(o.optString("themeStyle", DialerThemeStyle.GOOGLE_BLUE.name)) }.getOrDefault(DialerThemeStyle.GOOGLE_BLUE),
                answerGestureMode = runCatching { AnswerGestureMode.valueOf(o.optString("answerGestureMode", AnswerGestureMode.HORIZONTAL_SWIPE.name)) }.getOrDefault(AnswerGestureMode.HORIZONTAL_SWIPE),
                assistedDialing = o.optBoolean("assistedDialing", true),
                blockUnknownNumbers = o.optBoolean("blockUnknownNumbers", false),
                blockedNumbers = blocked,
                callerIdAndSpam = o.optBoolean("callerIdAndSpam", true),
                filterSpamCalls = o.optBoolean("filterSpamCalls", true),
                callingAccount = runCatching { CallingAccountSim.valueOf(o.optString("callingAccount", CallingAccountSim.SIM_1_JIO.name)) }.getOrDefault(CallingAccountSim.SIM_1_JIO),
                autoRecordUnknown = o.optBoolean("autoRecordUnknown", false),
                silentCallRecording = o.optBoolean("silentCallRecording", true),
                nameSortOrder = runCatching { NameSortOrder.valueOf(o.optString("nameSortOrder", NameSortOrder.FIRST_NAME.name)) }.getOrDefault(NameSortOrder.FIRST_NAME),
                nameDisplayFormat = runCatching { NameDisplayFormat.valueOf(o.optString("nameDisplayFormat", NameDisplayFormat.FIRST_FIRST.name)) }.getOrDefault(NameDisplayFormat.FIRST_FIRST),
                quickResponses = quickResponses,
                vibrateForCalls = o.optBoolean("vibrateForCalls", true),
                dialPadTones = o.optBoolean("dialPadTones", true),
                callerIdAnnouncement = runCatching { CallerIdAnnouncementMode.valueOf(o.optString("callerIdAnnouncement", CallerIdAnnouncementMode.NEVER.name)) }.getOrDefault(CallerIdAnnouncementMode.NEVER),
                flipToSilence = o.optBoolean("flipToSilence", true),
                proximityScreenOff = o.optBoolean("proximityScreenOff", true),
                simulateVoiceByDefault = o.optBoolean("simulateVoiceByDefault", true),
                outgoingRingbackTone = o.optBoolean("outgoingRingbackTone", true),
                quickTileDelaySeconds = o.optInt("quickTileDelaySeconds", 10),
                defaultCallerName = o.optString("defaultCallerName", "Office"),
                defaultCallerNumber = o.optString("defaultCallerNumber", "+91 98110 44582"),
                defaultVoicePreset = runCatching { VoiceScriptPreset.valueOf(o.optString("defaultVoicePreset", VoiceScriptPreset.URGENT_WORK.name)) }.getOrDefault(VoiceScriptPreset.URGENT_WORK)
            )
        }.getOrElse { AppSettings() }
    }

    fun saveSettings(settings: AppSettings) {
        val obj = JSONObject().apply {
            put("themeStyle", settings.themeStyle.name)
            put("answerGestureMode", settings.answerGestureMode.name)
            put("assistedDialing", settings.assistedDialing)
            put("blockUnknownNumbers", settings.blockUnknownNumbers)
            put("blockedNumbers", JSONArray(settings.blockedNumbers))
            put("callerIdAndSpam", settings.callerIdAndSpam)
            put("filterSpamCalls", settings.filterSpamCalls)
            put("callingAccount", settings.callingAccount.name)
            put("autoRecordUnknown", settings.autoRecordUnknown)
            put("silentCallRecording", settings.silentCallRecording)
            put("nameSortOrder", settings.nameSortOrder.name)
            put("nameDisplayFormat", settings.nameDisplayFormat.name)
            put("quickResponses", JSONArray(settings.quickResponses))
            put("vibrateForCalls", settings.vibrateForCalls)
            put("dialPadTones", settings.dialPadTones)
            put("callerIdAnnouncement", settings.callerIdAnnouncement.name)
            put("flipToSilence", settings.flipToSilence)
            put("proximityScreenOff", settings.proximityScreenOff)
            put("simulateVoiceByDefault", settings.simulateVoiceByDefault)
            put("outgoingRingbackTone", settings.outgoingRingbackTone)
            put("quickTileDelaySeconds", settings.quickTileDelaySeconds)
            put("defaultCallerName", settings.defaultCallerName)
            put("defaultCallerNumber", settings.defaultCallerNumber)
            put("defaultVoicePreset", settings.defaultVoicePreset.name)
        }
        prefs.edit().putString(KEY_SETTINGS, obj.toString()).apply()
    }

    fun getScheduledCall(): ScheduledCallInfo? {
        val raw = prefs.getString(KEY_SCHEDULED, null) ?: return null
        return runCatching {
            val o = JSONObject(raw)
            val triggerAt = o.optLong("triggerAtMillis", 0L)
            if (triggerAt <= System.currentTimeMillis()) {
                clearScheduledCall()
                return null
            }
            ScheduledCallInfo(
                callerName = o.optString("callerName"),
                phoneNumber = o.optString("phoneNumber"),
                label = o.optString("label", "Mobile"),
                voicePreset = runCatching {
                    VoiceScriptPreset.valueOf(o.optString("voicePreset", VoiceScriptPreset.URGENT_WORK.name))
                }.getOrDefault(VoiceScriptPreset.URGENT_WORK),
                triggerAtMillis = triggerAt
            )
        }.getOrNull()
    }

    fun saveScheduledCall(info: ScheduledCallInfo) {
        val obj = JSONObject().apply {
            put("callerName", info.callerName)
            put("phoneNumber", info.phoneNumber)
            put("label", info.label)
            put("voicePreset", info.voicePreset.name)
            put("triggerAtMillis", info.triggerAtMillis)
        }
        prefs.edit().putString(KEY_SCHEDULED, obj.toString()).apply()
    }

    fun clearScheduledCall() {
        prefs.edit().remove(KEY_SCHEDULED).apply()
    }

    companion object {
        private const val KEY_CONTACTS = "contacts_json"
        private const val KEY_LOGS = "logs_json"
        private const val KEY_SETTINGS = "settings_json"
        private const val KEY_SCHEDULED = "scheduled_json"
    }
}
