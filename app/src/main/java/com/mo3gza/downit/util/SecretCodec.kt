package com.mo3gza.downit.util

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Encrypts secrets (cookies, PO token) with a key that never leaves the Android
 * Keystore. A fresh AES key encrypts the data, and the Keystore key wraps that
 * key only, so large cookie files stay small enough for the Keystore.
 *
 * Stored text is "ks1:" + base64(wrap IV + wrapped key + data IV + data).
 * A value without the prefix is an older plain value and is returned as it is.
 */
object SecretCodec {
    private const val KEY_ALIAS = "downit-secrets-v1"
    private const val PREFIX = "ks1:"
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128
    private const val TAG_BYTES = TAG_BITS / 8
    private const val WRAP_BYTES = IV_BYTES + 32 + TAG_BYTES

    private fun keyStore(): KeyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    @Synchronized
    private fun getOrCreateKey(): SecretKey {
        (keyStore().getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.secretKey?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    private fun gcm(mode: Int, key: SecretKey, iv: ByteArray? = null) =
        Cipher.getInstance("AES/GCM/NoPadding").apply {
            if (iv == null) init(mode, key) else init(mode, key, GCMParameterSpec(TAG_BITS, iv))
        }

    /** Returns the encrypted text, or null when the Keystore call fails. */
    fun seal(plain: String): String? =
        runCatching {
            val dataKey = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES).apply { init(256) }.generateKey()
            val wrap = gcm(Cipher.ENCRYPT_MODE, getOrCreateKey())
            val data = gcm(Cipher.ENCRYPT_MODE, dataKey)
            val blob = wrap.iv + wrap.doFinal(dataKey.encoded) + data.iv + data.doFinal(plain.toByteArray())
            PREFIX + Base64.encodeToString(blob, Base64.NO_WRAP)
        }.getOrNull()

    /** Opens a sealed value. A value without the prefix is returned as it is. */
    fun open(stored: String): String? {
        if (!stored.startsWith(PREFIX)) return stored
        return runCatching {
            val blob = Base64.decode(stored.removePrefix(PREFIX), Base64.NO_WRAP)
            require(blob.size > WRAP_BYTES + IV_BYTES + TAG_BYTES)
            val wrappedKey = gcm(Cipher.DECRYPT_MODE, getOrCreateKey(), blob.copyOfRange(0, IV_BYTES))
                .doFinal(blob.copyOfRange(IV_BYTES, WRAP_BYTES))
            val dataKey = SecretKeySpec(wrappedKey, "AES")
            val plain = gcm(Cipher.DECRYPT_MODE, dataKey, blob.copyOfRange(WRAP_BYTES, WRAP_BYTES + IV_BYTES))
                .doFinal(blob.copyOfRange(WRAP_BYTES + IV_BYTES, blob.size))
            String(plain, Charsets.UTF_8)
        }.getOrNull()
    }
}
