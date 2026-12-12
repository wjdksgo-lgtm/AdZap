package com.worm.adzap

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 50, 50, 50)
        
        val title = TextView(this)
        title.text = "AdZap - تخطي الإعلانات الفوري\n\nفعّل الخدمة ليقوم التطبيق بضغط زر X أو تخطي أوتوماتيكياً في أي لعبة أو تطبيق لتحصل على المكافأة فوراً."
        title.textSize = 18f
        
        val btn = Button(this)
        btn.text = "تفعيل خدمة التخطي التلقائي"
        btn.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        
        layout.addView(title)
        layout.addView(btn)
        setContentView(layout)
    }
}
