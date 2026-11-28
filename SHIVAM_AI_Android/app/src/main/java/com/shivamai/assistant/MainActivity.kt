package com.shivamai.assistant

import android.Manifest
import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32,48,32,32) }
        layout.addView(TextView(this).apply { text = "SHIVAM AI Voice Assistant"; textSize = 25f })
        layout.addView(TextView(this).apply { text = "Voice runs as a visible foreground service. Enable Accessibility only if you want screen gestures." })
        layout.addView(Button(this).apply { text = "Start voice assistant"; setOnClickListener {
            if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED)
                requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
            else startVoice()
        }})
        layout.addView(Button(this).apply { text = "Stop voice assistant"; setOnClickListener { stopService(Intent(this@MainActivity, VoiceService::class.java)) } })
        layout.addView(Button(this).apply { text = "Enable screen control (Accessibility)"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } })
        layout.addView(Button(this).apply { text = "Enable lock-screen permission"; setOnClickListener {
            val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val admin = ComponentName(this@MainActivity, LockAdminReceiver::class.java)
            startActivity(Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin).putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Allow SHIVAM AI to lock this device when you explicitly ask."))
        }})
        setContentView(layout)
    }
    private fun startVoice() {
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(Intent(this, VoiceService::class.java))
        else startService(Intent(this, VoiceService::class.java))
        Toast.makeText(this, "Voice assistant started", Toast.LENGTH_SHORT).show()
    }
    override fun onRequestPermissionsResult(requestCode:Int, permissions:Array<out String>, grantResults:IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 10 && grantResults.firstOrNull() == android.content.pm.PackageManager.PERMISSION_GRANTED) startVoice()
    }
}
