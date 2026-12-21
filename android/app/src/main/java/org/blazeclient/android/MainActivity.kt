package org.blazeclient.android

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(20, 17, 18)
        window.navigationBarColor = Color.rgb(20, 17, 18)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.rgb(20, 17, 18))
        }
        val title = TextView(this).apply {
            text = "🔥 BLAZE CLIENT"
            textSize = 30f
            setTextColor(Color.rgb(255, 105, 45))
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Android preview\n\nThe mobile launcher foundation is installed. Minecraft Java launching is not implemented in this preview yet."
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 0)
        }
        root.addView(title)
        root.addView(subtitle)
        setContentView(root)
    }
}
