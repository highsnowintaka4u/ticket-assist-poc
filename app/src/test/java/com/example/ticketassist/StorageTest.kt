package com.example.ticketassist

import java.io.File
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StorageTest {
    private val key: SecretKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
    private val crypto = CryptoBox { key }
    private val sample = Profile("山田", "太郎", "ヤマダ", "タロウ", "100-0001", "東京都", "千代田区", "1-1", "テストビル", "03-0000-0000", "test@example.com")

    private fun tempFile() = File.createTempFile("profile", ".enc").also { it.delete(); it.deleteOnExit() }

    @Test fun encryptDecryptRoundTrip() {
        val plain = sample.toBytes()
        assertArrayEquals(plain, crypto.decrypt(crypto.encrypt(plain)))
    }

    @Test fun ivDiffersEachTime() {
        val plain = sample.toBytes()
        assertFalse(crypto.encrypt(plain).contentEquals(crypto.encrypt(plain)))
    }

    @Test fun tamperedDataIsRejected() {
        val enc = crypto.encrypt(sample.toBytes())
        enc[enc.size - 1] = (enc[enc.size - 1].toInt() xor 1).toByte()
        val failed = runCatching { crypto.decrypt(enc) }.isFailure
        assertTrue(failed)
    }

    @Test fun savedFileIsNotPlaintext() {
        val f = tempFile()
        ProfileRepository(f, crypto).save(sample)
        val raw = f.readBytes()
        assertFalse(String(raw, Charsets.ISO_8859_1).contains("example.com"))
        assertFalse(String(raw, Charsets.UTF_8).contains("山田"))
    }

    @Test fun saveLoadClear() {
        val repo = ProfileRepository(tempFile(), crypto)
        assertNull(repo.load()) // 未登録
        repo.save(sample)
        assertEquals(sample, repo.load())
        repo.clear()
        assertNull(repo.load())
    }

    @Test fun emptyFieldsSurvive() {
        val repo = ProfileRepository(tempFile(), crypto)
        repo.save(Profile(lastName = "A"))
        val p = repo.load()
        assertNotNull(p)
        assertEquals("", p!!.email)
    }

    @Test fun toStringDoesNotLeakValues() {
        assertFalse(sample.toString().contains("山田"))
    }
}
