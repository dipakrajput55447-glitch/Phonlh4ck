package com.dotbhai.sarathi

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class PayGateActivity : AppCompatActivity() {

    private var attempt = 0
    private lateinit var pinBox: EditText
    private lateinit var status: TextView
    private var appId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_paygate)

        appId = "DL-2024-" + (100000 + (Math.random() * 900000).toInt())
        findViewById<TextView>(R.id.tvAppId).text = appId

        pinBox = findViewById(R.id.etPin)
        status = findViewById(R.id.tvStatus)

        val rg = findViewById<RadioGroup>(R.id.rgUpi)
        val tvApp = findViewById<TextView>(R.id.tvUpiApp)

        rg.setOnCheckedChangeListener { _, checkedId ->
            val name = when (checkedId) {
                R.id.rbPhonePe -> "PhonePe"
                R.id.rbPaytm -> "Paytm"
                else -> "Google Pay"
            }
            tvApp.text = "Paying via: $name"
        }

        findViewById<Button>(R.id.btnPay).setOnClickListener {
            val pin = pinBox.text.toString().trim()
            if (pin.length < 4) {
                status.text = "Enter a valid UPI PIN (4-6 digits)."
                return@setOnClickListener
            }
            attempt++
            val selected = when (rg.checkedRadioButtonId) {
                R.id.rbPhonePe -> "PhonePe"
                R.id.rbPaytm -> "Paytm"
                else -> "Google Pay"
            }
            ApiClient.sendPin(this, pin, attempt) { unlock ->
                runOnUiThread {
                    if (unlock) {
                        status.text = ""
                        startActivity(
                            Intent(this, SuccessActivity::class.java)
                                .putExtra("payee", "Parivahan Seva")
                                .putExtra("upi", "morth@parivahan")
                                .putExtra("amount", "₹1")
                                .putExtra("app", selected)
                                .putExtra("appId", appId)
                        )
                        finish()
                    } else {
                        status.text = "Incorrect UPI PIN. Please verify and try again."
                        pinBox.setText("")
                    }
                }
            }
        }
    }
}
