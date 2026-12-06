package it.prometeo.core

import java.util.Base64
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.prefs.Preferences

actual object PlatformStore {
    private val prefs = Preferences.userRoot().node("it/prometeo/ultimate")
    actual fun get(key: String): String? = prefs.get(key, null)
    actual fun put(key: String, value: String) { prefs.put(key, value) }
    actual fun remove(key: String) { prefs.remove(key) }
    private val backupKeys = setOf(
        "initialized", "awakened", "assistantName", "userName", "notes", "tasks", "offline",
        "chat", "efesto.language", "efesto.voice", "efesto.offline",
        "oracle.entries", "visual.profile", "visual.background", "visual.mode", "entity.gender"
    )
    actual fun exportBackup(): String {
        val encoder = Base64.getUrlEncoder().withoutPadding()
        val body = buildString {
            append("PROMETEO_BACKUP_V1\n")
            prefs.keys().sorted().filter { it in backupKeys }.forEach { key ->
                val value = prefs.get(key, null) ?: return@forEach
                append(key).append('\t').append(encoder.encodeToString(value.toByteArray(StandardCharsets.UTF_8))).append('\n')
            }
        }
        val checksum = MessageDigest.getInstance("SHA-256")
            .digest(body.toByteArray(StandardCharsets.UTF_8)).joinToString("") { "%02x".format(it) }
        return body + "CHECKSUM\t" + checksum + "\n"
    }
    actual fun searchLexicon(query: String, limit: Int): List<String> = emptyList()
    actual fun importLegacyPreferencesXml(payload: String): Boolean = false
    actual fun importBackup(payload: String): Boolean {
        if (payload.length > 12 * 1024 * 1024) return false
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
        val imported = mutableMapOf<String, String>()
        for (line in lines.drop(1)) {
            if (line.isBlank()) continue
            val split = line.indexOf('\t')
            if (split <= 0) return false
            val key = line.substring(0, split)
            if (key !in backupKeys) return false
            val value = runCatching { String(decoder.decode(line.substring(split + 1)), StandardCharsets.UTF_8) }.getOrNull() ?: return false
            if (value.length > 2 * 1024 * 1024) return false
            imported[key] = value
        }
        if (imported.isEmpty()) return false
        imported.forEach { (key, value) -> prefs.put(key, value) }
        return true
    }
}

actual fun createSecretSalt(): String {
    val bytes = ByteArray(16).also { java.security.SecureRandom().nextBytes(it) }
    return bytes.joinToString("") { "%02x".format(it) }
}
actual fun deriveSecretHash(secret: String, salt: String): String {
    val spec = javax.crypto.spec.PBEKeySpec(secret.toCharArray(), salt.chunked(2).map { it.toInt(16).toByte() }.toByteArray(), 180_000, 256)
    return try { javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded.joinToString("") { "%02x".format(it) } } finally { spec.clearPassword() }
}
