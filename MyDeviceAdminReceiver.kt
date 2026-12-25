package com.example.dnsguard

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent

class MyDeviceAdminReceiver : DeviceAdminReceiver() {
    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        // কেউ ডিজেবল করতে চাইলে সতর্কবার্তা দেখাবে
        return "DNS Guard বন্ধ করা যাবে না!"
    }
}
