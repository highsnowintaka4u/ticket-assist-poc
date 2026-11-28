package com.example.ticketassist

import java.io.File

/** 暗号化した本人情報をファイルに保存する。未登録なら null。 */
class ProfileRepository(private val file: File, private val crypto: CryptoBox) {

    fun save(profile: Profile) {
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeBytes(crypto.encrypt(profile.toBytes()))
        if (!tmp.renameTo(file)) {
            file.writeBytes(tmp.readBytes())
            tmp.delete()
        }
    }

    fun load(): Profile? {
        if (!file.exists()) return null
        return Profile.fromBytes(crypto.decrypt(file.readBytes()))
    }

    /** データ初期化。保存ファイルを削除する(鍵の削除は呼び出し側)。 */
    fun clear() {
        file.delete()
    }
}
