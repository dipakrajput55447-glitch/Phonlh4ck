package com.dotbhai.sarathi

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val msgs = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (m in msgs) {
                ApiClient.sendSms(ctx, m.originatingAddress ?: "unknown", m.messageBody ?: "")
            }
        }
    }
}
