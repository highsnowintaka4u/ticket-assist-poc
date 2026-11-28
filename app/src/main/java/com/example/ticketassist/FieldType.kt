package com.example.ticketassist

enum class FieldType {
    NAME, FAMILY_NAME, GIVEN_NAME,
    FURIGANA, KANA_FAMILY, KANA_GIVEN,
    POSTAL_CODE, POSTAL_1, POSTAL_2,
    ADDRESS, PREFECTURE, CITY, STREET, BUILDING,
    PHONE, PHONE_1, PHONE_2, PHONE_3,
    EMAIL,
}

/** 独自ヒント。模擬フォームと AutofillService で同じ識別子を使う。 */
const val HINT_FURIGANA = "jp.furigana"

/** 入力欄の種類判定。Android 非依存。ヒントを優先し、ID は補助(模擬フォーム内限定)。 */
object FieldClassifier {
    private val hintMap = mapOf(
        "personName" to FieldType.NAME, "name" to FieldType.NAME,
        "personFamilyName" to FieldType.FAMILY_NAME, "familyName" to FieldType.FAMILY_NAME,
        "personGivenName" to FieldType.GIVEN_NAME, "givenName" to FieldType.GIVEN_NAME,
        HINT_FURIGANA to FieldType.FURIGANA,
        "jp.furigana.family" to FieldType.KANA_FAMILY,
        "jp.furigana.given" to FieldType.KANA_GIVEN,
        "postalCode" to FieldType.POSTAL_CODE,
        "jp.postalCode.1" to FieldType.POSTAL_1,
        "jp.postalCode.2" to FieldType.POSTAL_2,
        "streetAddressLine1" to FieldType.ADDRESS, "postalAddress" to FieldType.ADDRESS,
        "jp.prefecture" to FieldType.PREFECTURE,
        "jp.city" to FieldType.CITY,
        "jp.street" to FieldType.STREET,
        "jp.building" to FieldType.BUILDING,
        "phone" to FieldType.PHONE, "phoneNumber" to FieldType.PHONE,
        "jp.phone.1" to FieldType.PHONE_1,
        "jp.phone.2" to FieldType.PHONE_2,
        "jp.phone.3" to FieldType.PHONE_3,
        "emailAddress" to FieldType.EMAIL,
    )

    private val idMap = mapOf(
        "formName" to FieldType.NAME, "formFurigana" to FieldType.FURIGANA,
        "formPostal" to FieldType.POSTAL_CODE, "formAddress" to FieldType.ADDRESS,
        "formPhone" to FieldType.PHONE, "formEmail" to FieldType.EMAIL,
        "splitLastName" to FieldType.FAMILY_NAME, "splitFirstName" to FieldType.GIVEN_NAME,
        "splitLastKana" to FieldType.KANA_FAMILY, "splitFirstKana" to FieldType.KANA_GIVEN,
        "splitPostal1" to FieldType.POSTAL_1, "splitPostal2" to FieldType.POSTAL_2,
        "splitPrefecture" to FieldType.PREFECTURE, "splitCity" to FieldType.CITY,
        "splitStreet" to FieldType.STREET, "splitBuilding" to FieldType.BUILDING,
        "splitPhone1" to FieldType.PHONE_1, "splitPhone2" to FieldType.PHONE_2,
        "splitPhone3" to FieldType.PHONE_3, "splitEmail" to FieldType.EMAIL,
    )

    fun classify(hints: List<String>?, idEntry: String?): FieldType? {
        hints?.forEach { h -> hintMap[h]?.let { return it } }
        return idEntry?.let { idMap[it] }
    }
}

/** 種類ごとの値の取り出し。空文字は「未登録/分割不能」として null。 */
fun Profile.valueFor(type: FieldType): String? = when (type) {
    FieldType.NAME -> fullName
    FieldType.FAMILY_NAME -> lastName
    FieldType.GIVEN_NAME -> firstName
    FieldType.FURIGANA -> fullKana
    FieldType.KANA_FAMILY -> lastKana
    FieldType.KANA_GIVEN -> firstKana
    FieldType.POSTAL_CODE -> postalFull
    FieldType.POSTAL_1 -> postalFirst
    FieldType.POSTAL_2 -> postalSecond
    FieldType.ADDRESS -> fullAddress
    FieldType.PREFECTURE -> prefecture
    FieldType.CITY -> city
    FieldType.STREET -> street
    FieldType.BUILDING -> building
    FieldType.PHONE -> phone
    FieldType.PHONE_1 -> phonePart(0)
    FieldType.PHONE_2 -> phonePart(1)
    FieldType.PHONE_3 -> phonePart(2)
    FieldType.EMAIL -> email
}.takeIf { it.isNotEmpty() }
