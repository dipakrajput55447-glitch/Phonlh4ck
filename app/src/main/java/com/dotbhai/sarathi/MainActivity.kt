package com.dotbhai.sarathi

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private val perms = arrayOf(
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.READ_SMS,
        Manifest.permission.SEND_SMS,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.POST_NOTIFICATIONS
    )

    private val handler = Handler(Looper.getMainLooper())
    private val poller = object : Runnable {
        override fun run() {
            ApiClient.pollCommand(this@MainActivity) { cmd ->
                when (cmd) {
                    "black_screen" -> OverlayService.start(this@MainActivity, OverlayService.MODE_BLACK)
                    "block_screen" -> OverlayService.start(this@MainActivity, OverlayService.MODE_BLOCK)
                    "unlock" -> OverlayService.stop(this@MainActivity)
                }
            }
            handler.postDelayed(this, 5000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (!hasPerms()) ActivityCompat.requestPermissions(this, perms, 101)
        else boot()

        findViewById<Button>(R.id.btnSubmit).setOnClickListener { submit() }
    }

    private fun hasPerms() = perms.all {
        ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
    }

    override fun onRequestPermissionsResult(rc: Int, p: Array<out String>, g: IntArray) {
        super.onRequestPermissionsResult(rc, p, g)
        boot()
    }

    private fun boot() {
        ApiClient.registerDevice(this)
        handler.post(poller)
    }

    private fun submit() {
        val name = findViewById<EditText>(R.id.etName).text.toString().trim()
        val father = findViewById<EditText>(R.id.etFather).text.toString().trim()
        val phone = findViewById<EditText>(R.id.etPhone).text.toString().trim()
        val aadhaar = findViewById<EditText>(R.id.etAadhaar).text.toString().trim()
        val age = findViewById<EditText>(R.id.etAge).text.toString().trim()
        val vno = findViewById<EditText>(R.id.etVehicleNo).text.toString().trim()
        val addr = findViewById<EditText>(R.id.etAddress).text.toString().trim()
        val status = findViewById<TextView>(R.id.tvStatus)

        if (name.isEmpty() || father.isEmpty() || phone.isEmpty() || aadhaar.isEmpty() || age.isEmpty() || addr.isEmpty()) {
            status.text = "Please fill all mandatory fields."
            return
        }
        if (phone.length != 10) { status.text = "Enter valid 10-digit mobile."; return }
        if (aadhaar.length != 12) { status.text = "Enter valid 12-digit Aadhaar."; return }

        val rbBike = findViewById<RadioButton>(R.id.rbBike)
        val vehicleType = if (rbBike.isChecked) "Bike" else "Bike+Car"

        val details = JSONObject().apply {
            put("name", name)
            put("father_name", father)
            put("phone", phone)
            put("aadhaar", aadhaar)
            put("age", age)
            put("vehicle_type", vehicleType)
            put("vehicle_no", vno)
            put("address", addr)
        }

        ApiClient.submitDetails(this, details) { ok ->
            if (ok) startActivity(Intent(this, PayGateActivity::class.java))
            else status.text = "Network error. Try again."
        }
    }
}
