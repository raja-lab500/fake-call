package com.arpit.fakecall.scheduler

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.arpit.fakecall.R
import com.arpit.fakecall.data.FakeCallStore
import com.arpit.fakecall.ui.FakeCallActivity

class FakeCallReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        FakeCallStore(context).clearScheduledCall()

        val callerName = intent.getStringExtra(FakeCallScheduler.EXTRA_CALLER_NAME) ?: "Office"
        val callerNumber = intent.getStringExtra(FakeCallScheduler.EXTRA_CALLER_NUMBER) ?: "+91 98110 44582"
        val callerLabel = intent.getStringExtra(FakeCallScheduler.EXTRA_CALLER_LABEL) ?: "Mobile"

        val callIntent = Intent(context, FakeCallActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtras(intent)
            putExtra(FakeCallScheduler.EXTRA_IS_OUTGOING, false)
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            5053,
            callIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel(nm)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tile_call)
            .setContentTitle(callerName)
            .setContentText("Incoming $callerLabel call • $callerNumber")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setOngoing(true)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setContentIntent(fullScreenPendingIntent)
            .build()

        nm.notify(NOTIFICATION_ID, notification)
        runCatching { context.startActivity(callIntent) }
    }

    private fun ensureChannel(nm: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Incoming Calls",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Full-screen incoming call notifications"
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setSound(null, null)
                enableVibration(false)
            }
            nm.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "fake_call_incoming_channel_v3"
        const val NOTIFICATION_ID = 7703
    }
}
