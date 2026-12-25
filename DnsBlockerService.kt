package com.example.dnsguard

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class DnsBlockerService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val rootNode = rootInActiveWindow ?: return

        // Samsung A04-এর Settings-এ Private DNS পেজ শনাক্ত করা
        if (containsTargetText(rootNode, "Private DNS") ||
            containsTargetText(rootNode, "ব্যক্তিগত DNS") ||
            containsTargetText(rootNode, "private dns")) {

            // সরাসরি হোম স্ক্রিনে বের করে দেওয়া
            performGlobalAction(GLOBAL_ACTION_HOME)
        }
    }

    private fun containsTargetText(node: AccessibilityNodeInfo?, target: String): Boolean {
        if (node == null) return false

        val text = node.text?.toString()
        val contentDesc = node.contentDescription?.toString()

        if ((text != null && text.contains(target, ignoreCase = true)) ||
            (contentDesc != null && contentDesc.contains(target, ignoreCase = true))) {
            return true
        }

        for (i in 0 until node.childCount) {
            if (containsTargetText(node.getChild(i), target)) {
                return true
            }
        }
        return false
    }

    override fun onInterrupt() {}
}
