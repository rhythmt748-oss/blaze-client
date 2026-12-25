package org.blazeclient.android

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    companion object {
        init { System.loadLibrary("blaze_android") }
        @JvmStatic private external fun nativeStatus(): String
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(20, 17, 18)
        window.navigationBarColor = Color.rgb(20, 17, 18)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
            setBackgroundColor(Color.rgb(20, 17, 18))
        }
        root.addView(TextView(this).apply {
            text = "BLAZE CLIENT"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(255, 105, 45))
        })
        root.addView(TextView(this).apply {
            text = "MINECRAFT: JAVA EDITION"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
            setPadding(0, 8, 0, 24)
        })
        root.addView(TextView(this).apply {
            text = try { nativeStatus() } catch (error: UnsatisfiedLinkError) {
                "Rust engine could not be loaded: ${error.message}"
            }
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        })
        setContentView(root)
    }
}
