package com.trademindai.accessibility

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class ScreenReaderService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val allowedPackages = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getStringSet(KEY_ALLOWED_PACKAGES, emptySet())
            .orEmpty()

        // Fail closed: never inspect a window unless its package was explicitly selected.
        if (event.packageName?.toString() !in allowedPackages) {
            lastText = emptyList()
            return
        }

        val root = rootInActiveWindow ?: return
        try {
            val found = mutableListOf<String>()
            collect(root, found)
            lastText = found.distinct().take(60)
        } finally {
            root.recycle()
        }
    }

    private fun collect(node: AccessibilityNodeInfo, out: MutableList<String>) {
        if (!node.isVisibleToUser || node.isPassword) return
        node.text?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.let(out::add)
        node.contentDescription?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.let(out::add)
        for (index in 0 until node.childCount) {
            val child = node.getChild(index) ?: continue
            try {
                collect(child, out)
            } finally {
                child.recycle()
            }
        }
    }

    override fun onInterrupt() = Unit

    companion object {
        const val PREFS_NAME = "trademind_accessibility"
        const val KEY_ALLOWED_PACKAGES = "allowed_trading_packages"
        @Volatile var lastText: List<String> = emptyList()
            private set

        fun clearLastText() {
            lastText = emptyList()
        }
    }
}
