package com.example.ticketassist

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutofillLogicTest {
    @Test fun hintsAreClassified() {
        assertEquals(FieldType.NAME, FieldClassifier.classify(listOf("personName"), null))
        assertEquals(FieldType.FURIGANA, FieldClassifier.classify(listOf("jp.furigana"), null))
        assertEquals(FieldType.POSTAL_CODE, FieldClassifier.classify(listOf("postalCode"), null))
        assertEquals(FieldType.ADDRESS, FieldClassifier.classify(listOf("streetAddressLine1"), null))
        assertEquals(FieldType.PHONE, FieldClassifier.classify(listOf("phone"), null))
        assertEquals(FieldType.EMAIL, FieldClassifier.classify(listOf("emailAddress"), null))
    }

    @Test fun hintTakesPriorityOverId() {
        assertEquals(FieldType.EMAIL, FieldClassifier.classify(listOf("emailAddress"), "formName"))
    }

    @Test fun idFallbackWhenNoHint() {
        assertEquals(FieldType.FURIGANA, FieldClassifier.classify(null, "formFurigana"))
        assertEquals(FieldType.ADDRESS, FieldClassifier.classify(emptyList(), "formAddress"))
    }

    @Test fun unknownFieldIsNull() {
        assertNull(FieldClassifier.classify(listOf("username"), "searchBox"))
        assertNull(FieldClassifier.classify(null, null))
    }

    @Test fun packagePolicyAllowsOnlyOwnPackage() {
        val policy = PackagePolicy("com.example.ticketassist")
        assertTrue(policy.isAllowed("com.example.ticketassist"))
        assertFalse(policy.isAllowed("com.android.chrome"))
        assertFalse(policy.isAllowed("com.example.ticketassist.evil"))
        assertFalse(policy.isAllowed(null))
    }

    @Test fun unregisteredFieldsAreNull() {
        val p = Profile(lastName = "A")
        assertEquals("A", p.valueFor(FieldType.FAMILY_NAME))
        assertNull(p.valueFor(FieldType.GIVEN_NAME))
        assertNull(p.valueFor(FieldType.EMAIL))
        assertNull(Profile().valueFor(FieldType.PHONE))
    }

    private val full = Profile("山田", "太郎", "ヤマダ", "タロウ", "100-0001", "東京都", "千代田区", "1-1", "テストビル", "03-1234-5678", "t@example.com")

    @Test fun splitAndCombinedValues() {
        assertEquals("山田 太郎", full.valueFor(FieldType.NAME))
        assertEquals("山田", full.valueFor(FieldType.FAMILY_NAME))
        assertEquals("太郎", full.valueFor(FieldType.GIVEN_NAME))
        assertEquals("ヤマダ タロウ", full.valueFor(FieldType.FURIGANA))
        assertEquals("ヤマダ", full.valueFor(FieldType.KANA_FAMILY))
        assertEquals("100-0001", full.valueFor(FieldType.POSTAL_CODE))
        assertEquals("100", full.valueFor(FieldType.POSTAL_1))
        assertEquals("0001", full.valueFor(FieldType.POSTAL_2))
        assertEquals("東京都千代田区1-1テストビル", full.valueFor(FieldType.ADDRESS))
        assertEquals("東京都", full.valueFor(FieldType.PREFECTURE))
        assertEquals("03", full.valueFor(FieldType.PHONE_1))
        assertEquals("1234", full.valueFor(FieldType.PHONE_2))
        assertEquals("5678", full.valueFor(FieldType.PHONE_3))
    }

    @Test fun postalWithoutHyphenIsSplit() {
        val p = Profile(postalCode = "1000001")
        assertEquals("100-0001", p.valueFor(FieldType.POSTAL_CODE))
        assertEquals("0001", p.valueFor(FieldType.POSTAL_2))
    }

    @Test fun undividablePhoneAndPostalAreNotGuessed() {
        val p = Profile(postalCode = "100", phone = "0312345678")
        assertNull(p.valueFor(FieldType.POSTAL_1))
        assertNull(p.valueFor(FieldType.PHONE_1))
        assertEquals("0312345678", p.valueFor(FieldType.PHONE))
    }

    @Test fun splitHintsAndIds() {
        assertEquals(FieldType.FAMILY_NAME, FieldClassifier.classify(listOf("personFamilyName"), null))
        assertEquals(FieldType.KANA_GIVEN, FieldClassifier.classify(listOf("jp.furigana.given"), null))
        assertEquals(FieldType.PHONE_3, FieldClassifier.classify(null, "splitPhone3"))
        assertEquals(FieldType.BUILDING, FieldClassifier.classify(listOf("jp.building"), null))
    }

    @Test fun legacyFormatIsMigrated() {
        val legacy = java.util.Properties().apply {
            setProperty("name", "山田　太郎"); setProperty("furigana", "ヤマダ タロウ")
            setProperty("address", "東京都千代田区1-1")
        }
        val out = java.io.ByteArrayOutputStream().also { legacy.store(it, null) }.toByteArray()
        val p = Profile.fromBytes(out)
        assertEquals("山田", p.lastName); assertEquals("太郎", p.firstName)
        assertEquals("ヤマダ", p.lastKana); assertEquals("東京都千代田区1-1", p.street)
    }
}
