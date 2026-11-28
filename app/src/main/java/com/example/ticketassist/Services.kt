package com.example.ticketassist

import android.content.Context
import java.io.File

object Services {
    fun repository(context: Context): ProfileRepository =
        ProfileRepository(
            File(context.filesDir, "profile.enc"),
            CryptoBox(CryptoBox.androidKeystoreProvider()),
        )
}
