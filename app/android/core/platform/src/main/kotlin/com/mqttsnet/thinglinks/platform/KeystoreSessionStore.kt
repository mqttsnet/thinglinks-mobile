package com.mqttsnet.thinglinks.platform

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.core.session.SessionStore
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** 登录态用 Keystore 里的密钥加密后保存，密钥不会离开设备。 */
class KeystoreSessionStore(context: Context) : SessionStore {
    private val preferences = context.applicationContext.getSharedPreferences("session", Context.MODE_PRIVATE)

    /** 换机恢复或密钥失效后无法解密，按未登录处理 */
    override fun load(): Session? = runCatching {
        val (iv, data) = preferences.getString(KEY, null)?.split(':')?.map { Base64.decode(it, Base64.NO_WRAP) } ?: return null
        val cipher = Cipher.getInstance(TRANSFORMATION).apply { init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv)) }
        val json = JSONObject(cipher.doFinal(data).decodeToString())
        Session(json.getString("token"), json.getString("refreshToken"), json.optString("tenantId").ifEmpty { null })
    }.getOrNull()

    override fun save(session: Session?) {
        if (session == null) {
            preferences.edit().remove(KEY).apply()
            return
        }
        val json = JSONObject().put("token", session.token).put("refreshToken", session.refreshToken).put("tenantId", session.tenantId)
        val cipher = Cipher.getInstance(TRANSFORMATION).apply { init(Cipher.ENCRYPT_MODE, secretKey()) }
        val data = cipher.doFinal(json.toString().encodeToByteArray())
        preferences.edit().putString(KEY, listOf(cipher.iv, data).joinToString(":") { Base64.encodeToString(it, Base64.NO_WRAP) }).apply()
    }

    private fun secretKey(): SecretKey {
        val store = KeyStore.getInstance(PROVIDER).apply { load(null) }
        (store.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val spec = KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER).apply { init(spec) }.generateKey()
    }

    private companion object {
        const val KEY = "current"
        const val ALIAS = "thinglinks.session"
        const val PROVIDER = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}
