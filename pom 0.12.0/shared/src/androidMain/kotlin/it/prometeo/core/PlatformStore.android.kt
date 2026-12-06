package it.prometeo.core

import android.content.Context
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.text.Normalizer
import java.util.Locale
import java.util.Base64
import java.io.StringReader
import android.util.Xml

object AndroidStoreInit {
    lateinit var context: Context
    fun ready(): Boolean = ::context.isInitialized
}

actual object PlatformStore {
    private fun prefs() = AndroidStoreInit.context.getSharedPreferences("prometeo_local_v1", Context.MODE_PRIVATE)
    actual fun get(key: String): String? = if (contextReady) prefs().getString(key, null) else null
    actual fun put(key: String, value: String) { if (contextReady) prefs().edit().putString(key, value).apply() }
    actual fun remove(key: String) { if (contextReady) prefs().edit().remove(key).apply() }
    private val contextReady: Boolean get() = AndroidStoreInit.ready()

    private val backupKeys = setOf(
        "initialized", "awakened", "assistantName", "userName", "notes", "tasks", "offline",
        "chat", "efesto.language", "efesto.voice", "efesto.offline",
        "oracle.entries", "visual.profile", "visual.background", "visual.mode", "entity.gender"
    )

    actual fun exportBackup(): String {
        check(contextReady) { "Archivio locale non inizializzato" }
        val encoder = Base64.getUrlEncoder().withoutPadding()
        val out = StringBuilder("PROMETEO_BACKUP_V1\n")
        prefs().all.toSortedMap().forEach { (key, value) ->
            if (key in backupKeys && value is String) {
                val encoded = encoder.encodeToString(value.toByteArray(StandardCharsets.UTF_8))
                out.append(key).append('\t').append(encoded).append('\n')
            }
        }
        val body = out.toString()
        val checksum = MessageDigest.getInstance("SHA-256")
            .digest(body.toByteArray(StandardCharsets.UTF_8)).joinToString("") { "%02x".format(it) }
        return body + "CHECKSUM\t" + checksum + "\n"
    }

    actual fun searchLexicon(query: String, limit: Int): List<String> {
        if (!contextReady || query.trim().length < 2 || limit <= 0) return emptyList()
        val dir = AndroidStoreInit.context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS) ?: AndroidStoreInit.context.filesDir
        val file = java.io.File(dir, "morph-it-italian-words.txt")
        if (!file.isFile) return emptyList()
        val normalizedQuery = Normalizer.normalize(query.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")
        return runCatching { file.useLines { lines -> lines.filter { it.startsWith(normalizedQuery, ignoreCase = true) }.take(limit).toList() } }.getOrDefault(emptyList())
    }

    actual fun importLegacyPreferencesXml(payload: String): Boolean {
        if (!contextReady || payload.length > 12 * 1024 * 1024) return false
        return runCatching {
            val parser = Xml.newPullParser()
            parser.setFeature(org.xmlpull.v1.XmlPullParser.FEATURE_PROCESS_DOCDECL, false)
            parser.setInput(StringReader(payload))
            val editor = prefs().edit()
            var imported = 0
            var sawRoot = false
            var event = parser.eventType
            while (event != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                if (event == org.xmlpull.v1.XmlPullParser.START_TAG) {
                    if (!sawRoot) {
                        if (parser.name != "map") return@runCatching false
                        sawRoot = true
                    }
                    val key = parser.getAttributeValue(null, "name")
                    if (key in backupKeys) {
                        when (parser.name) {
                            "string" -> { editor.putString(key, parser.nextText()); imported++ }
                            "boolean", "int", "long", "float" -> {
                                val value = parser.getAttributeValue(null, "value") ?: ""
                                editor.putString(key, value); imported++
                            }
                        }
                    }
                }
                event = parser.next()
            }
            sawRoot && imported > 0 && editor.commit()
        }.getOrDefault(false)
    }

    actual fun importBackup(payload: String): Boolean {
        if (!contextReady || payload.length > 12 * 1024 * 1024) return false
        val marker = payload.lastIndexOf("CHECKSUM\t")
        if (marker < 0) return false
        val body = payload.substring(0, marker)
        val expectedChecksum = payload.substring(marker + 9).trim()
        val actualChecksum = MessageDigest.getInstance("SHA-256")
            .digest(body.toByteArray(StandardCharsets.UTF_8)).joinToString("") { "%02x".format(it) }
        if (!actualChecksum.equals(expectedChecksum, ignoreCase = true)) return false
        val lines = body.lineSequence().toList()
        if (lines.firstOrNull() != "PROMETEO_BACKUP_V1") return false
        val decoder = Base64.getUrlDecoder()
        val editor = prefs().edit()
        var imported = 0
        for (line in lines.drop(1)) {
            if (line.isBlank()) continue
            val split = line.indexOf('\t')
            if (split <= 0) return false
            val key = line.substring(0, split)
            val encoded = line.substring(split + 1)
            if (key !in backupKeys || encoded.length > 4 * 1024 * 1024) return false
            val value = runCatching { String(decoder.decode(encoded), StandardCharsets.UTF_8) }.getOrNull() ?: return false
            if (value.length > 2 * 1024 * 1024) return false
            editor.putString(key, value)
            imported++
        }
        return imported > 0 && editor.commit()
    }
}

actual fun createSecretSalt(): String {
    val bytes = ByteArray(16).also { java.security.SecureRandom().nextBytes(it) }
    return bytes.joinToString("") { "%02x".format(it) }
}

actual fun deriveSecretHash(secret: String, salt: String): String {
    val spec = javax.crypto.spec.PBEKeySpec(secret.toCharArray(), salt.chunked(2).map { it.toInt(16).toByte() }.toByteArray(), 180_000, 256)
    return try {
        javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded.joinToString("") { "%02x".format(it) }
    } finally { spec.clearPassword() }
}
