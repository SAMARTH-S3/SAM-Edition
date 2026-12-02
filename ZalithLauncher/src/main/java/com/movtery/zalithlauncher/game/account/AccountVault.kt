// SPDX-License-Identifier: GPL-3.0-or-later
package com.movtery.zalithlauncher.game.account

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal object AccountVault {
    private const val alias = "sam-edition-account-v1"
    private const val prefix = "samvault1:"
    private val key: SecretKey by lazy {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(alias, null) as? SecretKey) ?: KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore"
        ).run {
            init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
            generateKey()
        }
    }

    private fun protect(value: String, context: String, reading: Boolean): String {
        if (value.isEmpty() || value == "0") return value
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        if (reading) {
            require(value.startsWith(prefix)) { "Account data needs a new sign-in" }
            val bytes = Base64.decode(value.removePrefix(prefix), Base64.NO_WRAP)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, bytes, 0, 12))
            cipher.updateAAD(context.toByteArray())
            return cipher.doFinal(bytes, 12, bytes.size - 12).decodeToString()
        }
        cipher.init(Cipher.ENCRYPT_MODE, key)
        cipher.updateAAD(context.toByteArray())
        return prefix + Base64.encodeToString(cipher.iv + cipher.doFinal(value.toByteArray()), Base64.NO_WRAP)
    }

    fun transform(account: Account, reading: Boolean): Account {
        fun field(name: String, value: String) = protect(value, account.uniqueUUID + "/" + name, reading)
        return account.copy(
            accessToken = field("access", account.accessToken),
            refreshToken = field("refresh", account.refreshToken),
            clientToken = field("client", account.clientToken),
            otherPassword = account.otherPassword?.let { field("password", it) }
        )
    }
}
