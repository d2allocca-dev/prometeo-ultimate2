package it.prometeo.ultimate

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.prometeo.core.AndroidStoreInit
import it.prometeo.core.PlatformStore

@OptIn(ExperimentalMaterial3Api::class)
class DataManagerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidStoreInit.context = applicationContext
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF29C7FF))) {
                var status by remember { mutableStateOf("I dati locali restano nella memoria privata dell'app durante un normale aggiornamento compatibile.") }
                var confirmDowngrade by remember { mutableStateOf(false) }
                val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.prometeo.backup")) { uri ->
                    if (uri == null) status = "Esportazione annullata"
                    else status = runCatching {
                        val payload = PlatformStore.exportBackup()
                        contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(payload) }
                            ?: error("Impossibile scrivere il file")
                        "Backup creato. Note, attività, chat, ORACLE e preferenze sono incluse; credenziali COSMO escluse."
                    }.getOrElse { "Backup non riuscito: ${it.message ?: "errore"}" }
                }
                val importBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                    if (uri == null) status = "Ripristino annullato"
                    else status = runCatching {
                        val payload = contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                            ?: error("File non leggibile")
                        if (PlatformStore.importBackup(payload) || PlatformStore.importLegacyPreferencesXml(payload)) "Ripristino completato. Riavvia Prometeo per ricaricare tutti i dati."
                        else error("Backup non valido o non compatibile")
                    }.getOrElse { "Ripristino non riuscito: ${it.message ?: "errore"}" }
                }
                Scaffold(topBar = { TopAppBar(title = { Text("Memoria e ripristino") }) }) { padding ->
                    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("Protezione della memoria", style = MaterialTheme.typography.titleLarge)
                        Text("Gli aggiornamenti normali non cancellano i dati se mantengono lo stesso applicationId e la stessa firma digitale. Puoi importare anche il vecchio file SharedPreferences XML per migrare da una build firmata diversamente. Non disinstallare l'app prima di avere creato un backup.")
                        Button(onClick = { export.launch("Prometeo-backup.pmtbackup") }, modifier = Modifier.fillMaxWidth()) { Text("Crea backup completo") }
                        OutlinedButton(onClick = { importBackup.launch(arrayOf("application/vnd.prometeo.backup", "application/octet-stream", "application/xml", "text/xml", "text/plain")) }, modifier = Modifier.fillMaxWidth()) { Text("Ripristina backup") }
                        HorizontalDivider()
                        Text("Downgrade controllato", style = MaterialTheme.typography.titleLarge)
                        Text("Il ripristino del codice usa un pacchetto rollback firmato con la stessa chiave e con versionCode progressivo. Android non consente normalmente di installare un APK con versionCode inferiore sopra quello attuale. Il pacchetto rollback conserva i dati perché viene installato come aggiornamento. La release firmata compare solo dopo la configurazione dei quattro signing secrets GitHub.")
                        OutlinedButton(onClick = { restartPrometeo() }, modifier = Modifier.fillMaxWidth()) { Text("Ricarica Prometeo dopo il ripristino") }
                        OutlinedButton(onClick = { confirmDowngrade = true }, modifier = Modifier.fillMaxWidth()) { Text("Apri versioni e pacchetti rollback") }
                        Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        Text("Per sicurezza, il backup non esporta frase segreta, password, hash di accesso o credenziali COSMO.", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (confirmDowngrade) {
                    AlertDialog(
                        onDismissRequest = { confirmDowngrade = false },
                        title = { Text("Prima proteggi la memoria") },
                        text = { Text("Crea un backup .pmtbackup prima di installare il pacchetto rollback. Hai già esportato la memoria?") },
                        confirmButton = {
                            TextButton(onClick = {
                                confirmDowngrade = false
                                runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/d2allocca-dev/prometeo-ultimate2/releases"))) }
                                    .onFailure { status = "Impossibile aprire il catalogo release" }
                            }) { Text("Ho creato il backup") }
                        },
                        dismissButton = { TextButton(onClick = { confirmDowngrade = false }) { Text("Annulla") } }
                    )
                }
            }
        }
    }

    private fun restartPrometeo() {
        val launch = packageManager.getLaunchIntentForPackage(packageName) ?: return
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(launch)
        finish()
    }
}
