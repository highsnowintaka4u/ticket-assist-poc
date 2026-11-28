package com.example.ticketassist

import android.app.Activity
import android.os.Bundle
import android.view.autofill.AutofillManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView

/** 自動入力検証用の模擬フォーム。自動入力そのものは OS の Autofill に任せる(Phase 2 で Service 実装)。 */
class MockFormActivity : Activity() {
    private lateinit var fields: List<EditText>
    private lateinit var result: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mock_form)
        applySystemBarInsets()
        fields = listOf(
            R.id.formName, R.id.formFurigana, R.id.formPostal,
            R.id.formAddress, R.id.formPhone, R.id.formEmail,
        ).map { findViewById<EditText>(it) }
        result = findViewById(R.id.txtResult)

        findViewById<Button>(R.id.btnClear).setOnClickListener {
            fields.forEach { it.setText("") }
            result.text = ""
        }
        findViewById<Button>(R.id.btnStatus).setOnClickListener {
            val am = getSystemService(AutofillManager::class.java)
            result.text = "Autofill 対応: ${am?.isAutofillSupported}\n" +
                "有効なサービスあり: ${am?.hasEnabledAutofillServices()}\n" +
                "このアプリで有効: ${am?.isEnabled}"
        }
        findViewById<Button>(R.id.btnComplete).setOnClickListener {
            val filled = fields.count { it.text.isNotEmpty() }
            result.text = "入力済み: $filled / ${fields.size} 項目"
        }
        findViewById<Button>(R.id.btnHome).setOnClickListener { finish() }
    }
}
