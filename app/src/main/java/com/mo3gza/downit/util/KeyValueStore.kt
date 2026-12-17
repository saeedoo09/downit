package com.mo3gza.downit.util

import com.tencent.mmkv.MMKV
import java.util.concurrent.ConcurrentHashMap

/**
 * The few calls the app makes on its key-value store. MMKV in the app; tests
 * swap in [MemoryStore] because MMKV's native library doesn't load on the JVM.
 */
interface KeyValueStore {
    fun decodeInt(key: String, default: Int): Int

    fun decodeLong(key: String, default: Long): Long

    fun decodeBool(key: String, default: Boolean): Boolean

    fun decodeString(key: String): String?

    fun decodeStringSet(key: String): Set<String>?

    fun encode(key: String, value: Int): Boolean

    fun encode(key: String, value: Long): Boolean

    fun encode(key: String, value: Boolean): Boolean

    fun encode(key: String, value: String): Boolean

    fun encode(key: String, value: Set<String>): Boolean

    fun containsKey(key: String): Boolean

    fun removeValueForKey(key: String)
}

private class MmkvStore(private val kv: MMKV) : KeyValueStore {
    override fun decodeInt(key: String, default: Int) = kv.decodeInt(key, default)

    override fun decodeLong(key: String, default: Long) = kv.decodeLong(key, default)

    override fun decodeBool(key: String, default: Boolean) = kv.decodeBool(key, default)

    override fun decodeString(key: String): String? = kv.decodeString(key)

    override fun decodeStringSet(key: String): Set<String>? = kv.decodeStringSet(key)

    override fun encode(key: String, value: Int) = kv.encode(key, value)

    override fun encode(key: String, value: Long) = kv.encode(key, value)

    override fun encode(key: String, value: Boolean) = kv.encode(key, value)

    override fun encode(key: String, value: String) = kv.encode(key, value)

    override fun encode(key: String, value: Set<String>) = kv.encode(key, value)

    override fun containsKey(key: String) = kv.containsKey(key)

    override fun removeValueForKey(key: String) = kv.removeValueForKey(key)
}

/** Everything in a map: for tests and previews. */
class MemoryStore : KeyValueStore {
    private val map = ConcurrentHashMap<String, Any>()

    override fun decodeInt(key: String, default: Int) = map[key] as? Int ?: default

    override fun decodeLong(key: String, default: Long) = map[key] as? Long ?: default

    override fun decodeBool(key: String, default: Boolean) = map[key] as? Boolean ?: default

    override fun decodeString(key: String) = map[key] as? String

    @Suppress("UNCHECKED_CAST") override fun decodeStringSet(key: String) = map[key] as? Set<String>

    override fun encode(key: String, value: Int) = true.also { map[key] = value }

    override fun encode(key: String, value: Long) = true.also { map[key] = value }

    override fun encode(key: String, value: Boolean) = true.also { map[key] = value }

    override fun encode(key: String, value: String) = true.also { map[key] = value }

    override fun encode(key: String, value: Set<String>) = true.also { map[key] = value.toSet() }

    override fun containsKey(key: String) = map.containsKey(key)

    override fun removeValueForKey(key: String) {
        map.remove(key)
    }
}

/** The store the app reads and writes; replace [store] before first use to change it. */
object Kv {
    @Volatile private var override: KeyValueStore? = null
    private val mmkv by lazy { MmkvStore(MMKV.defaultMMKV()) }

    var store: KeyValueStore
        get() = override ?: mmkv
        set(value) {
            override = value
        }
}
