package com.example.ticketassist

import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/** 実機/エミュレータ専用: Android Keystore の実動作と、保存の永続化・初期化を確認する。 */
class KeystoreInstrumentedTest {
    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext
    private val file = File(ctx.filesDir, "profile-test.enc")
    private val sample = Profile("山田", "太郎", "ヤマダ", "タロウ", "100-0001", "東京都", "千代田区", "1-1", "", "03-1234-5678", "t@example.com")

    @Before fun setUp() { file.delete(); CryptoBox.deleteAndroidKeystoreKey() }
    @After fun tearDown() { file.delete(); CryptoBox.deleteAndroidKeystoreKey() }

    private fun repo() = ProfileRepository(file, CryptoBox(CryptoBox.androidKeystoreProvider()))

    @Test fun roundTripWithRealKeystore() {
        repo().save(sample)
        assertEquals(sample, repo().load()) // 新しいインスタンスで読み直す(再起動相当)
    }

    @Test fun fileIsNotPlaintext() {
        repo().save(sample)
        assertFalse(String(file.readBytes(), Charsets.ISO_8859_1).contains("example.com"))
    }

    @Test fun resetRemovesDataAndKey() {
        repo().save(sample)
        repo().clear()
        CryptoBox.deleteAndroidKeystoreKey()
        assertNull(repo().load())
    }

    @Test fun noInternetPermission() {
        val info = ctx.packageManager.getPackageInfo(ctx.packageName, android.content.pm.PackageManager.GET_PERMISSIONS)
        assertFalse(info.requestedPermissions?.contains("android.permission.INTERNET") == true)
    }
}
