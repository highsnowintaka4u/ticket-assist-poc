package com.example.ticketassist

import android.app.Activity
import android.os.Bundle
import android.view.autofill.AutofillManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView

/** 姓名・住所・郵便番号・電話番号を別欄に分けた模擬フォーム(結合フォームと別パターン)。 */
class MockSplitFormActivity : Activity() {
    private lateinit var fields: List<EditText>
    private lateinit var result: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mock_split_form)
        applySystemBarInsets()
        fields = listOf(
            R.id.splitLastName, R.id.splitFirstName, R.id.splitLastKana, R.id.splitFirstKana,
            R.id.splitPostal1, R.id.splitPostal2, R.id.splitPrefecture, R.id.splitCity,
            R.id.splitStreet, R.id.splitBuilding, R.id.splitPhone1, R.id.splitPhone2,
            R.id.splitPhone3, R.id.splitEmail,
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
            result.text = "入力済み: ${fields.count { it.text.isNotEmpty() }} / ${fields.size} 項目"
        }
        findViewById<Button>(R.id.btnHome).setOnClickListener { finish() }
    }
}
