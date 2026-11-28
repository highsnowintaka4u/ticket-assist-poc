package com.example.ticketassist

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button

class HomeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        applySystemBarInsets()
        findViewById<Button>(R.id.btnEdit).setOnClickListener {
            startActivity(Intent(this, ProfileEditActivity::class.java))
        }
        findViewById<Button>(R.id.btnForm).setOnClickListener {
            startActivity(Intent(this, MockFormActivity::class.java))
        }
        findViewById<Button>(R.id.btnSplitForm).setOnClickListener {
            startActivity(Intent(this, MockSplitFormActivity::class.java))
        }
        findViewById<Button>(R.id.btnAutofillSettings).setOnClickListener {
            val intent = Intent(
                Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE,
                Uri.parse("package:$packageName"),
            )
            runCatching { startActivity(intent) }
        }
    }
}
