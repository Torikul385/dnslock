package com.example.dnsguard

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.os.UserManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var dpm: DevicePolicyManager
    private lateinit var adminComponent: ComponentName

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        adminComponent = ComponentName(this, MyDeviceAdminReceiver::class.java)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 100, 50, 50)
        }

        val btnLock = Button(this).apply {
            text = "DNS এবং Uninstall চিরস্থায়ীভাবে লক করুন"
            setOnClickListener {
                if (dpm.isDeviceOwnerApp(packageName)) {
                    applyStrictRestrictions()
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "আগে ADB দিয়ে অ্যাপটিকে Device Owner সেট করুন!",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        layout.addView(btnLock)
        setContentView(layout)
    }

    private fun applyStrictRestrictions() {
        try {
            // ১. Private DNS পরিবর্তন করা সম্পূর্ণ বন্ধ (ভাষা নির্বিশেষে কাজ করবে)
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_CONFIG_PRIVATE_DNS)

            // ২. অ্যাপটি আনইনস্টল করা ব্লক করা
            dpm.setUninstallBlocked(adminComponent, packageName, true)

            // ৩. সেফ মোডে বুট করাও বন্ধ রাখা (ঐচ্ছিক কিন্তু শক্তিশালী)
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_SAFE_BOOT)

            // ৪. ভবিষ্যতে ADB দিয়েও যেন সহজে ডিবাগ/পরিবর্তন না করা যায় (সতর্কতার সাথে ব্যবহার করুন)
            // dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_DEBUGGING_FEATURES)

            Toast.makeText(this, "সফলভাবে লক হয়েছে! এটি এখন ফ্যাক্টরি রিসেট ছাড়া সরবে না।", Toast.LENGTH_LONG).show()
        } catch (e: SecurityException) {
            Toast.makeText(this, "এরর: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
