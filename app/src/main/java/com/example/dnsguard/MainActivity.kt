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
            text = "DNS এবং VPN লক করুন (অন্য অ্যাপ চালু থাকবে)"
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

            // ২. যেকোনো VPN কনফিগার বা কানেক্ট করা সম্পূর্ণ বন্ধ
            // (এর ফলে প্লে স্টোর থেকে কোনো VPN নামালেও সেটি কানেক্ট হতে পারবে না)
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_CONFIG_VPN)

            // ৩. DNS Guard অ্যাপটি আনইনস্টল করা ব্লক করা
            dpm.setUninstallBlocked(adminComponent, packageName, true)

            // ৪. সেফ মোডে বুট করা বন্ধ রাখা
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_SAFE_BOOT)

            Toast.makeText(
                this,
                "সফলভাবে লক হয়েছে! এখন অন্য অ্যাপ ইনস্টল করা যাবে, কিন্তু DNS ও VPN বদলানো যাবে না।",
                Toast.LENGTH_LONG
            ).show()
        } catch (e: SecurityException) {
            Toast.makeText(this, "এরর: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
