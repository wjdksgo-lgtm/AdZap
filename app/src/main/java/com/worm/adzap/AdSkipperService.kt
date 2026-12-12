package com.worm.adzap

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import java.util.Locale

class AdSkipperService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private val scanRunnable = object : Runnable {
        override fun run() {
            try { scan(rootInActiveWindow) } catch (_: Exception) {}
            // يفحص الشاشة كل 100 مللي ثانية لضمان السرعة القصوى
            handler.postDelayed(this, 100) 
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        handler.post(scanRunnable)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        try { scan(rootInActiveWindow) } catch (_: Exception) {}
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        handler.removeCallbacks(scanRunnable)
        super.onDestroy()
    }

    private fun scan(node: AccessibilityNodeInfo?) {
        if (node == null) return
        try {
            if (tryClick(node)) return
            for (i in 0 until node.childCount) {
                val c = node.getChild(i) ?: continue
                try { scan(c) } finally { c.recycle() }
            }
        } catch (_: Exception) {}
    }

    private fun tryClick(node: AccessibilityNodeInfo): Boolean {
        val label = buildString {
            node.text?.let { append(it).append(' ') }
            node.contentDescription?.let { append(it).append(' ') }
        }.lowercase(Locale.ROOT).trim()

        if (label.isEmpty()) return false

        // الكلمات المفتاحية للتخطي
        val skipWords = listOf(
            "skip", "skip ad", "skip video", "skip now", "close", "close ad", "x",
            "تخطي", "تخطى", "تخطي الإعلان", "تخطي الاعلان", "إغلاق", "اغلاق", "إغلاق الإعلان", "اغلاق الاعلان"
        )

        for (w in skipWords) {
            if (label == w || label.contains(w)) {
                if (node.isClickable && node.isEnabled) {
                    if (node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
                }
                var p = node.parent
                var depth = 0
                // يبحث في العناصر الأب لو الزر نفسه مش قابل للنقر
                while (p != null && depth < 3) {
                    if (p.isClickable && p.isEnabled) {
                        if (p.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
                    }
                    p = p.parent; depth++
                }
            }
        }
        return false
    }
}
