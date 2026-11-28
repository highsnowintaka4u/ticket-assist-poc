package com.example.ticketassist

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

class ProfileEditActivity : Activity() {
    private lateinit var f: List<EditText>
    private lateinit var result: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_edit)
        applySystemBarInsets()
        // 並び順は Profile のコンストラクタ引数と同じ
        f = listOf(
            R.id.editLastName, R.id.editFirstName, R.id.editLastKana, R.id.editFirstKana,
            R.id.editPostal, R.id.editPrefecture, R.id.editCity, R.id.editStreet,
            R.id.editBuilding, R.id.editPhone, R.id.editEmail,
        ).map { findViewById<EditText>(it) }
        result = findViewById(R.id.txtResult)
        val repo = Services.repository(this)

        runCatching { repo.load() }.getOrNull()?.let { show(it) }

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val t = f.map { it.text.toString().trim() }
            val p = Profile(t[0], t[1], t[2], t[3], t[4], t[5], t[6], t[7], t[8], t[9], t[10])
            runCatching { repo.save(p) }
                .onSuccess { toast("保存しました") }
                .onFailure { toast("保存に失敗しました") } // 例外内容・値はログに出さない
        }
        findViewById<Button>(R.id.btnShow).setOnClickListener {
            val p = runCatching { repo.load() }.getOrNull()
            result.text = if (p == null) "未登録です" else
                "氏名: ${p.fullName}\nフリガナ: ${p.fullKana}\n郵便番号: ${p.postalFull}\n" +
                    "住所: ${p.fullAddress}\n電話番号: ${p.phone}\nメール: ${p.email}"
        }
        findViewById<Button>(R.id.btnReset).setOnClickListener {
            repo.clear()
            runCatching { CryptoBox.deleteAndroidKeystoreKey() }
            f.forEach { it.setText("") }
            result.text = ""
            toast("初期化しました")
        }
        findViewById<Button>(R.id.btnHome).setOnClickListener { finish() }
    }

    private fun show(p: Profile) {
        val v = listOf(p.lastName, p.firstName, p.lastKana, p.firstKana, p.postalCode,
            p.prefecture, p.city, p.street, p.building, p.phone, p.email)
        f.forEachIndexed { i, e -> e.setText(v[i]) }
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
