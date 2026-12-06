package it.prometeo.ultimate

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.io.File
import java.security.MessageDigest

private data class KnowledgeResource(
    val id: String,
    val title: String,
    val description: String,
    val url: String,
    val fileName: String,
    val expectedBytes: Long,
    val expectedHash: String,
    val hashKind: String
)

@OptIn(ExperimentalMaterial3Api::class)
class ResourceCenterActivity : ComponentActivity() {
    private val dictionary = KnowledgeResource(
        "it-words", "Lessico italiano Morph-it! · 393.253 forme",
        "4,66 MB · derivato da Morph-it! dell’Università di Bologna · CC BY-SA 2.0 / LGPL",
        "https://raw.githubusercontent.com/FredrikBorgstrom/dict-it-it/e276fa3d2b4dc2b994e7862476bb7b403e33ec49/output/italian_it_it_morphit.txt",
        "morph-it-italian-words.txt", 4660414L,
        "5d34e06b5764c3b2423b2e6cde45907a93beaf6c", "git-blob-sha1"
    )
    private val wiktionary = KnowledgeResource(
        "wiktionary-it", "Dizionario italiano Wiktionary · 541.000 voci",
        "Archivio JSONL compresso · circa 40 MB · CC BY-SA 4.0 · include definizioni e forme; indicizzazione locale da completare",
        "https://raw.githubusercontent.com/povlabs/lexema-data/383118f64825ca1b5931df017929abb62b64bee4/source/it-extract.jsonl.gz",
        "wiktionary-it-extract.jsonl.gz", 39890237L,
        "0c432803c672aceccd48787eb64807c5366fdbd6796715c9a99e31c0024d5dcf", "sha256"
    )
    private val model = KnowledgeResource(
        "qwen-05b", "Modello linguistico Qwen2.5 · 0.5B Q4_K_M",
        "GGUF quantizzato · circa 491 MB · licenza Apache 2.0. Il download non attiva ancora l'inferenza nell'app.",
        "https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF/resolve/6dd44a1fb35d11b5d1b28902876ce3cc9e882d0e/qwen2.5-0.5b-instruct-q4_k_m.gguf",
        "qwen2.5-0.5b-instruct-q4_k_m.gguf", 491400032L,
        "74a4da8c9fdbcd15bd1f6d01d621410d31c6fc00986f5eb687824e7b93d7a9db", "sha256"
    )
    private var status by mutableStateOf("Nessun download avviato. I file vengono scaricati solo dopo la tua conferma e solo tramite HTTPS.")
    private var receiverRegistered = false
    private val downloadReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != DownloadManager.ACTION_DOWNLOAD_COMPLETE) return
            val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
            if (id < 0) return
            verifyCompletedDownload(id)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val filter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(downloadReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        else {
            @Suppress("DEPRECATION")
            registerReceiver(downloadReceiver, filter)
        }
        receiverRegistered = true
        status = getSharedPreferences("knowledge_resources", MODE_PRIVATE).getString("status", status) ?: status
        verifyExistingDownloads()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF29C7FF))) {
                var confirmQueue by remember { mutableStateOf(false) }
                Scaffold(topBar = { TopAppBar(title = { Text("Biblioteca di conoscenza") }) }) { padding ->
                    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Risorse selezionate", style = MaterialTheme.typography.titleLarge)
                        Text("Fonti controllate, licenze dichiarate e checksum verificati al termine del download. I download sono limitati al Wi-Fi per evitare consumo dati imprevisto.")
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(dictionary.title, style = MaterialTheme.typography.titleMedium)
                                Text(dictionary.description, style = MaterialTheme.typography.bodySmall)
                                Text("Attribuzione: Marco Baroni ed Eros Zanchetta, SLI-IACOBUCCI Lab, Università di Bologna.", style = MaterialTheme.typography.bodySmall)
                                Button(onClick = { enqueue(dictionary) }, modifier = Modifier.fillMaxWidth()) { Text("Scarica vocabolario") }
                            }
                        }
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(wiktionary.title, style = MaterialTheme.typography.titleMedium)
                                Text(wiktionary.description, style = MaterialTheme.typography.bodySmall)
                                Text("Attribuzione: Wiktionary contributors e Kaikki.org / Wiktextract.", style = MaterialTheme.typography.bodySmall)
                                Button(onClick = { enqueue(wiktionary) }, modifier = Modifier.fillMaxWidth()) { Text("Scarica dizionario con definizioni") }
                            }
                        }
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(model.title, style = MaterialTheme.typography.titleMedium)
                                Text(model.description, style = MaterialTheme.typography.bodySmall)
                                Button(onClick = { enqueue(model) }, modifier = Modifier.fillMaxWidth()) { Text("Scarica modello linguistico") }
                            }
                        }
                        OutlinedButton(onClick = { confirmQueue = true }, modifier = Modifier.fillMaxWidth()) { Text("Avvia coda consigliata (lessico + dizionario + modello)") }
                        HorizontalDivider()
                        Text("Enciclopedia italiana", style = MaterialTheme.typography.titleMedium)
                        Text("I dump ufficiali di Wikipedia sono gratuiti ma molto grandi e hanno licenze CC BY-SA/GFDL con obblighi di attribuzione. Per evitare download di decine di GB non richiesti, apri il catalogo ufficiale e scegli il dump adatto.")
                        OutlinedButton(onClick = { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://dumps.wikimedia.org/backup-index.html"))) }, modifier = Modifier.fillMaxWidth()) { Text("Apri catalogo dump Wikimedia") }
                        Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        Text("Nota: il modello Qwen è archiviato in GGUF; per usarlo nella chat serve ancora integrare e testare il motore llama.cpp Android. Il download da solo non rende Prometeo generativo.", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (confirmQueue) {
                    AlertDialog(
                        onDismissRequest = { confirmQueue = false },
                        title = { Text("Conferma download") },
                        text = { Text("Verranno messi in coda circa 536 MB di file. Il download avverrà solo su Wi-Fi. Vuoi procedere?") },
                        confirmButton = { TextButton(onClick = { confirmQueue = false; enqueue(dictionary); enqueue(wiktionary); enqueue(model) }) { Text("Avvia") } },
                        dismissButton = { TextButton(onClick = { confirmQueue = false }) { Text("Annulla") } }
                    )
                }
            }
        }
    }

    private fun enqueue(resource: KnowledgeResource) {
        if (!resource.url.startsWith("https://")) { status = "URL non sicuro: download rifiutato"; return }
        val dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        if (dir == null) { status = "Memoria esterna app non disponibile"; saveStatus(); return }
        val requiredFree = resource.expectedBytes + if (resource.id == model.id) 256L * 1024L * 1024L else 8L * 1024L * 1024L
        if (StatFs(dir.path).availableBytes < requiredFree) {
            status = "Spazio libero insufficiente per ${resource.title}"
            saveStatus()
            return
        }
        val target = File(dir, resource.fileName)
        if (target.exists() && verifyFile(target, resource)) {
            status = "${resource.title}: già presente e verificato"
            saveStatus()
            return
        }
        if (target.exists()) target.delete()
        val request = DownloadManager.Request(Uri.parse(resource.url))
            .setTitle(resource.title)
            .setDescription("PROMETEO · download verificato")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(false)
            .setAllowedOverRoaming(false)
            .setDestinationInExternalFilesDir(this, Environment.DIRECTORY_DOWNLOADS, resource.fileName)
        val prefs = getSharedPreferences("knowledge_resources", MODE_PRIVATE)
        val activeId = prefs.getLong("active.${resource.id}", -1L)
        if (activeId >= 0L) {
            val activeCursor = (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).query(DownloadManager.Query().setFilterById(activeId))
            val stillActive = activeCursor?.use { it.moveToFirst() && it.getInt(it.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)) in listOf(DownloadManager.STATUS_PENDING, DownloadManager.STATUS_RUNNING, DownloadManager.STATUS_PAUSED) } == true
            if (stillActive) { status = "${resource.title}: download già in corso"; saveStatus(); return }
        }
        val id = (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
        prefs.edit().putLong("active.${resource.id}", id)
            .putString("resource.$id", resource.id).putString("file.$id", resource.fileName).apply()
        status = "Download in coda: ${resource.title}. Controllo integrità al completamento."
        saveStatus()
    }

    private fun verifyCompletedDownload(id: Long) {
        val manager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
        val cursor = manager.query(DownloadManager.Query().setFilterById(id)) ?: return
        cursor.use {
            if (!it.moveToFirst()) return
            val result = it.getInt(it.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
            if (result != DownloadManager.STATUS_SUCCESSFUL) {
                status = "Download non completato correttamente (codice $result)"
                saveStatus()
                return
            }
        }
        val prefs = getSharedPreferences("knowledge_resources", MODE_PRIVATE)
        val fileName = prefs.getString("file.$id", null) ?: return
        val resourceId = prefs.getString("resource.$id", null)
        val resource = when (resourceId) { dictionary.id -> dictionary; wiktionary.id -> wiktionary; model.id -> model; else -> null } ?: return
        val dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: return
        val file = File(dir, fileName)
        if (verifyFile(file, resource)) status = "${resource.title}: download completato e checksum verificato."
        else { file.delete(); status = "${resource.title}: verifica checksum fallita. File eliminato." }
        saveStatus()
    }

    private fun verifyFile(file: File, resource: KnowledgeResource): Boolean {
        if (!file.isFile || file.length() != resource.expectedBytes) return false
        val algorithm = if (resource.hashKind == "sha256") "SHA-256" else "SHA-1"
        val digest = MessageDigest.getInstance(algorithm)
        if (resource.hashKind == "git-blob-sha1") {
            digest.update("blob ${file.length()}\u0000".toByteArray(Charsets.UTF_8))
        }
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) { val count = input.read(buffer); if (count < 0) break; digest.update(buffer, 0, count) }
        }
        val actual = digest.digest().joinToString("") { "%02x".format(it) }
        return actual.equals(resource.expectedHash, ignoreCase = true)
    }

    private fun verifyExistingDownloads() {
        val dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: return
        val verified = listOf(dictionary, wiktionary, model).filter { resource ->
            val file = File(dir, resource.fileName)
            if (!file.exists()) false
            else if (verifyFile(file, resource)) true
            else { file.delete(); false }
        }
        if (verified.isNotEmpty()) {
            status = "Risorse già scaricate e verificate: " + verified.joinToString(", ") { it.title }
            saveStatus()
        }
    }

    private fun saveStatus() { getSharedPreferences("knowledge_resources", MODE_PRIVATE).edit().putString("status", status).apply() }

    override fun onDestroy() {
        if (receiverRegistered) unregisterReceiver(downloadReceiver)
        super.onDestroy()
    }
}
