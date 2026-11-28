package com.example.ticketassist

import android.app.Activity
import android.view.View
import android.view.WindowInsets

/** edge-to-edge 強制(targetSdk 35 以上)で、コンテンツがシステムバーの下に潜らないよう余白を取る。 */
fun Activity.applySystemBarInsets() {
    val content = findViewById<View>(android.R.id.content)
    content.setOnApplyWindowInsetsListener { v, insets ->
        val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
        v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
        WindowInsets.CONSUMED
    }
    content.requestApplyInsets()
}
