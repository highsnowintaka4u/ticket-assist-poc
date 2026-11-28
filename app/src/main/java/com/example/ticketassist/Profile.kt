package com.example.ticketassist

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.Properties

/** 本人情報(PoC では架空データのみ)。分割フォームと結合フォームの両方に値を出せるよう、部品単位で保持する。 */
data class Profile(
    val lastName: String = "",
    val firstName: String = "",
    val lastKana: String = "",
    val firstKana: String = "",
    val postalCode: String = "", // 例: 100-0001(ハイフン有無どちらでも可)
    val prefecture: String = "",
    val city: String = "",
    val street: String = "",
    val building: String = "",
    val phone: String = "",      // 例: 03-0000-0000
    val email: String = "",
) {
    val fullName get() = join(" ", lastName, firstName)
    val fullKana get() = join(" ", lastKana, firstKana)
    val fullAddress get() = prefecture + city + street + building

    private val postalDigits get() = postalCode.filter { it.isDigit() }
    /** 結合欄用: 7 桁なら 123-4567 形式、それ以外は入力どおり。 */
    val postalFull get() = if (postalDigits.length == 7) postalDigits.substring(0, 3) + "-" + postalDigits.substring(3) else postalCode
    val postalFirst get() = if (postalDigits.length == 7) postalDigits.substring(0, 3) else ""
    val postalSecond get() = if (postalDigits.length == 7) postalDigits.substring(3) else ""

    /** ハイフンで 3 分割できるときだけ分割値を返す(推測で分割しない)。 */
    fun phonePart(index: Int): String {
        val parts = phone.split('-')
        return if (parts.size == 3 && parts.all { it.isNotEmpty() }) parts[index] else ""
    }

    fun toBytes(): ByteArray {
        val p = Properties()
        p.setProperty("lastName", lastName); p.setProperty("firstName", firstName)
        p.setProperty("lastKana", lastKana); p.setProperty("firstKana", firstKana)
        p.setProperty("postalCode", postalCode); p.setProperty("prefecture", prefecture)
        p.setProperty("city", city); p.setProperty("street", street); p.setProperty("building", building)
        p.setProperty("phone", phone); p.setProperty("email", email)
        val out = ByteArrayOutputStream()
        p.store(out, null)
        return out.toByteArray()
    }

    // ログ漏えい防止のため値を含めない
    override fun toString(): String = "Profile(<redacted>)"

    companion object {
        private fun join(sep: String, a: String, b: String) =
            listOf(a, b).filter { it.isNotEmpty() }.joinToString(sep)

        private fun splitTwo(s: String): Pair<String, String> {
            val parts = s.trim().split(Regex("[\\s\\u3000]+"), limit = 2)
            return parts[0] to parts.getOrElse(1) { "" }
        }

        fun fromBytes(bytes: ByteArray): Profile {
            val p = Properties()
            p.load(ByteArrayInputStream(bytes))
            fun g(k: String) = p.getProperty(k, "")
            if (!p.containsKey("lastName") && p.containsKey("name")) { // 旧形式(Phase 1)からの移行
                val (ln, fn) = splitTwo(g("name"))
                val (lk, fk) = splitTwo(g("furigana"))
                return Profile(ln, fn, lk, fk, g("postalCode"), street = g("address"), phone = g("phone"), email = g("email"))
            }
            return Profile(
                g("lastName"), g("firstName"), g("lastKana"), g("firstKana"), g("postalCode"),
                g("prefecture"), g("city"), g("street"), g("building"), g("phone"), g("email"),
            )
        }
    }
}
