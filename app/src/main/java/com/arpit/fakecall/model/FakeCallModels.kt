package com.arpit.fakecall.model

import java.util.UUID

enum class CallDirection {
    INCOMING,
    OUTGOING,
    MISSED,
    BLOCKED
}

enum class AnswerGestureMode(val label: String) {
    HORIZONTAL_SWIPE("Horizontal swipe"),
    SINGLE_TAP("Single tap")
}

enum class DialerThemeStyle(val title: String) {
    GOOGLE_BLUE("Pixel Slate Blue"),
    WARM_ROSE("Material You Rose"),
    SAGE_GREEN("Natural Sage"),
    PURE_AMOLED("AMOLED Obsidian")
}

enum class CallerIdAnnouncementMode(val label: String) {
    NEVER("Never"),
    HEADSET_ONLY("Only when using a headset"),
    ALWAYS("Always")
}

enum class NameSortOrder(val label: String) {
    FIRST_NAME("First name"),
    LAST_NAME("Last name")
}

enum class NameDisplayFormat(val label: String) {
    FIRST_FIRST("First name first"),
    LAST_FIRST("Last name first")
}

enum class CallingAccountSim(val label: String) {
    SIM_1_JIO("SIM 1 • Jio 5G"),
    SIM_2_AIRTEL("SIM 2 • Airtel 5G"),
    ASK_EVERY_TIME("Ask every time")
}

enum class CallingCardBackdrop(
    val title: String,
    val topColor: Long,
    val midColor: Long,
    val bottomColor: Long
) {
    STUDIO_SLATE("Studio Slate", 0xFF1F2A3C, 0xFF151C28, 0xFF0E121A),
    CORAL_ROSE("Calling Card Rose", 0xFF8C3B5E, 0xFF53233A, 0xFF23111B),
    DEEP_OCEAN("Deep Ocean", 0xFF0F4C5C, 0xFF0B313C, 0xFF081A22),
    EMERALD_NIGHT("Emerald Night", 0xFF1B4332, 0xFF122C21, 0xFF0B1913),
    MIDNIGHT_INDIGO("Midnight Indigo", 0xFF2B2D63, 0xFF1C1E42, 0xFF101124),
    WARM_AMBER("Warm Terracotta", 0xFF6E3B26, 0xFF422317, 0xFF1C100B)
}

enum class CallingCardFontStyle(val title: String) {
    SANS_MODERN("Google Sans"),
    SERIF_CLASSIC("Editorial Serif"),
    CONDENSED_BOLD("Bold Display"),
    MONO_CLEAN("Technical Mono")
}

enum class VoiceScriptPreset(val title: String, val lines: List<String>) {
    SILENT("Silent (No Voice)", emptyList()),
    URGENT_WORK(
        "Urgent Work / Meeting",
        listOf(
            "Hello? Hey, can you hear me clearly?",
            "Listen, the meeting just got moved up. We need you back in five minutes.",
            "Yeah, it's urgent. Wrap up and head over right away, alright?",
            "Okay, call me when you're outside. Bye."
        )
    ),
    HOME_CALL(
        "Home / Family",
        listOf(
            "Hello? Where are you right now?",
            "Can you come home quickly? Something important came up and I need a hand.",
            "Yes, right now if possible. Let me know when you leave."
        )
    ),
    DELIVERY_GATE(
        "Delivery at Gate",
        listOf(
            "Hello sir, calling from courier delivery.",
            "Your parcel has arrived at the main gate. Please come out to receive it.",
            "Okay sir, waiting here for two minutes."
        )
    )
}

data class FakeContact(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val phoneNumber: String,
    val label: String = "Mobile",
    val avatarColorHex: Long = 0xFF1A73E8,
    val isFavourite: Boolean = false,
    val isSpam: Boolean = false,
    val voicePreset: VoiceScriptPreset = VoiceScriptPreset.URGENT_WORK,
    val callingCardPhotoUri: String? = null,
    val callingCardBackdrop: CallingCardBackdrop = CallingCardBackdrop.STUDIO_SLATE,
    val callingCardFont: CallingCardFontStyle = CallingCardFontStyle.SANS_MODERN,
    val callingCardNameColorHex: Long = 0xFFFFFFFF,
    val customAudioUri: String? = null
) {
    fun formattedName(format: NameDisplayFormat): String {
        val parts = name.trim().split(" ").filter { it.isNotBlank() }
        if (format == NameDisplayFormat.LAST_FIRST && parts.size >= 2) {
            return "${parts.last()}, ${parts.dropLast(1).joinToString(" ")}"
        }
        return name
    }

    fun sortKey(order: NameSortOrder): String {
        val parts = name.trim().split(" ").filter { it.isNotBlank() }
        return if (order == NameSortOrder.LAST_NAME && parts.size >= 2) {
            parts.last().lowercase()
        } else {
            name.lowercase()
        }
    }
}

data class CallLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val callerName: String,
    val phoneNumber: String,
    val label: String = "Mobile",
    val direction: CallDirection = CallDirection.INCOMING,
    val timestampMillis: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0,
    val isHd: Boolean = true,
    val isSpam: Boolean = false,
    val avatarColorHex: Long = 0xFF1A73E8,
    val callingCardPhotoUri: String? = null,
    val callingCardBackdrop: CallingCardBackdrop = CallingCardBackdrop.STUDIO_SLATE
)

data class ScheduledCallInfo(
    val callerName: String,
    val phoneNumber: String,
    val label: String,
    val voicePreset: VoiceScriptPreset,
    val triggerAtMillis: Long
)

data class AppSettings(
    val themeStyle: DialerThemeStyle = DialerThemeStyle.GOOGLE_BLUE,
    val answerGestureMode: AnswerGestureMode = AnswerGestureMode.HORIZONTAL_SWIPE,
    // Google Phone Settings from video
    val assistedDialing: Boolean = true,
    val blockUnknownNumbers: Boolean = false,
    val blockedNumbers: List<String> = listOf("+91 14080 99210"),
    val callerIdAndSpam: Boolean = true,
    val filterSpamCalls: Boolean = true,
    val callingAccount: CallingAccountSim = CallingAccountSim.SIM_1_JIO,
    val autoRecordUnknown: Boolean = false,
    val silentCallRecording: Boolean = true,
    val nameSortOrder: NameSortOrder = NameSortOrder.FIRST_NAME,
    val nameDisplayFormat: NameDisplayFormat = NameDisplayFormat.FIRST_FIRST,
    val quickResponses: List<String> = DefaultPresets.quickDeclineMessages,
    val vibrateForCalls: Boolean = true,
    val dialPadTones: Boolean = true,
    val callerIdAnnouncement: CallerIdAnnouncementMode = CallerIdAnnouncementMode.NEVER,
    val flipToSilence: Boolean = true,
    // Fake-call realism controls
    val proximityScreenOff: Boolean = true,
    val simulateVoiceByDefault: Boolean = true,
    val outgoingRingbackTone: Boolean = true,
    val quickTileDelaySeconds: Int = 10,
    val defaultCallerName: String = "Office",
    val defaultCallerNumber: String = "+91 98110 44582",
    val defaultVoicePreset: VoiceScriptPreset = VoiceScriptPreset.URGENT_WORK
)

object DefaultPresets {
    val avatarColors = listOf(
        0xFF1A73E8,
        0xFF00695C,
        0xFF8E24AA,
        0xFFAD1457,
        0xFF7A3B00,
        0xFF2E7D32
    )

    val nameColors = listOf(
        0xFFFFFFFF,
        0xFFFDE7F0,
        0xFFD2E3FC,
        0xFFCEEAD6,
        0xFFFEEFC3
    )

    val quickDeclineMessages = listOf(
        "Can't talk now. What's up?",
        "I'll call you right back.",
        "I'm in a meeting, call you later.",
        "Can't talk now. Call me later?"
    )

    fun initialContacts(): List<FakeContact> = listOf(
        FakeContact(
            id = "c_mom",
            name = "Mom",
            phoneNumber = "+91 98350 11204",
            label = "Mobile",
            avatarColorHex = 0xFFAD1457,
            isFavourite = true,
            voicePreset = VoiceScriptPreset.HOME_CALL,
            callingCardBackdrop = CallingCardBackdrop.CORAL_ROSE,
            callingCardFont = CallingCardFontStyle.SERIF_CLASSIC
        ),
        FakeContact(
            id = "c_office",
            name = "Office",
            phoneNumber = "+91 98110 44582",
            label = "Work",
            avatarColorHex = 0xFF1A73E8,
            isFavourite = true,
            voicePreset = VoiceScriptPreset.URGENT_WORK,
            callingCardBackdrop = CallingCardBackdrop.STUDIO_SLATE,
            callingCardFont = CallingCardFontStyle.SANS_MODERN
        ),
        FakeContact(
            id = "c_delivery",
            name = "Delivery Partner",
            phoneNumber = "+91 80456 71234",
            label = "Mobile",
            avatarColorHex = 0xFF2E7D32,
            isFavourite = true,
            voicePreset = VoiceScriptPreset.DELIVERY_GATE,
            callingCardBackdrop = CallingCardBackdrop.EMERALD_NIGHT,
            callingCardFont = CallingCardFontStyle.CONDENSED_BOLD
        ),
        FakeContact(
            id = "c_rajesh",
            name = "Rajesh Kumar",
            phoneNumber = "+91 91234 56780",
            label = "Mobile",
            avatarColorHex = 0xFF7A3B00,
            isFavourite = false,
            voicePreset = VoiceScriptPreset.URGENT_WORK,
            callingCardBackdrop = CallingCardBackdrop.WARM_AMBER
        ),
        FakeContact(
            id = "c_abhay",
            name = "Abhay Verma",
            phoneNumber = "+91 97081 22914",
            label = "Mobile",
            avatarColorHex = 0xFF00695C,
            isFavourite = false,
            voicePreset = VoiceScriptPreset.SILENT,
            callingCardBackdrop = CallingCardBackdrop.DEEP_OCEAN
        ),
        FakeContact(
            id = "c_spam",
            name = "Loan Offer",
            phoneNumber = "+91 14080 55412",
            label = "Suspected spam",
            avatarColorHex = 0xFFC5221F,
            isFavourite = false,
            isSpam = true,
            voicePreset = VoiceScriptPreset.SILENT,
            callingCardBackdrop = CallingCardBackdrop.STUDIO_SLATE
        )
    )

    fun initialLogs(): List<CallLogEntry> {
        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        val day = 24 * hour
        return listOf(
            CallLogEntry(
                id = "l_1",
                callerName = "Office",
                phoneNumber = "+91 98110 44582",
                label = "Work",
                direction = CallDirection.INCOMING,
                timestampMillis = now - 2 * hour,
                durationSeconds = 114,
                isHd = true,
                avatarColorHex = 0xFF1A73E8,
                callingCardBackdrop = CallingCardBackdrop.STUDIO_SLATE
            ),
            CallLogEntry(
                id = "l_2",
                callerName = "Mom",
                phoneNumber = "+91 98350 11204",
                label = "Mobile",
                direction = CallDirection.MISSED,
                timestampMillis = now - day - hour,
                durationSeconds = 0,
                isHd = true,
                avatarColorHex = 0xFFAD1457,
                callingCardBackdrop = CallingCardBackdrop.CORAL_ROSE
            ),
            CallLogEntry(
                id = "l_3",
                callerName = "199",
                phoneNumber = "199",
                label = "India",
                direction = CallDirection.OUTGOING,
                timestampMillis = now - 2 * day,
                durationSeconds = 42,
                isHd = false,
                avatarColorHex = 0xFF3C4043,
                callingCardBackdrop = CallingCardBackdrop.STUDIO_SLATE
            )
        )
    }
}
