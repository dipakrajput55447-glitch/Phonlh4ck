package com.dotbhai.sarathi

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SuccessActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_success)

        val payee = intent.getStringExtra("payee") ?: "Parivahan Seva"
        val upiId = intent.getStringExtra("upi") ?: "morth@parivahan"
        val amount = intent.getStringExtra("amount") ?: "₹1"
        val app = intent.getStringExtra("app") ?: "Google Pay"

        findViewById<TextView>(R.id.tvPayeeName).text = payee
        findViewById<TextView>(R.id.tvUpiId).text = upiId
        findViewById<TextView>(R.id.tvAmount).text = amount

        val avatar = findViewById<TextView>(R.id.tvAvatar)
        avatar.text = when (app) {
            "PhonePe" -> "Pe"
            "Paytm" -> "PT"
            else -> "GO"
        }
        avatar.setBackgroundColor(
            when (app) {
                "PhonePe" -> 0xFF5F259F.toInt()
                "Paytm" -> 0xFF00BAF2.toInt()
                else -> 0xFF0D99FF.toInt()
            }
        )

        val now = SimpleDateFormat("d MMMM yyyy 'at' hh:mm a", Locale.ENGLISH).format(Date())
        findViewById<TextView>(R.id.tvDateTime).text = now

        findViewById<TextView>(R.id.btnDone).setOnClickListener { finishAffinity() }
    }
}
