# Aggiornamenti, conservazione dati e downgrade

## Come Android conserva i dati
PROMETEO usa l'applicationId `it.prometeo.ultimate` e EVOLUTION usa `it.prometeo.evolution`. Un aggiornamento conserva i dati privati dell'app quando mantiene lo stesso applicationId e viene firmato con lo stesso certificato (o una lineage di rotazione valida). Il versionCode del pacchetto da installare deve essere uguale o superiore a quello installato.

Non disinstallare l'app per aggiornare: la disinstallazione cancella i dati privati. Prima di ogni aggiornamento importante, creare anche un backup esportato dalla schermata Impostazioni > Backup, ripristino e downgrade.

Riferimento ufficiale: https://developer.android.com/google/play/app-updates

## Firma stabile GitHub Actions
Il workflow resta manuale. Per generare APK aggiornabili tra esecuzioni diverse, creare una chiave di firma dedicata e conservarla esclusivamente nei GitHub Actions Secrets del repository.

**Se devi aggiornare un'installazione già presente, non creare subito una chiave nuova:** devi usare lo stesso certificato che ha firmato l'APK installato.

- Se l'APK installato è stato generato da Android Studio sul tuo PC, il keystore debug esistente si trova normalmente in `%USERPROFILE%\\.android\\debug.keystore` su Windows oppure `~/.android/debug.keystore` su Linux/macOS. Alias predefinito: `androiddebugkey`; password predefinite: `android`. È una chiave di test, non una chiave da distribuzione pubblica.
- Per una nuova installazione o dopo una migrazione dati, puoi creare una chiave dedicata di rilascio.

Comando per creare una nuova chiave (solo se non devi mantenere il certificato già installato):
```bash
keytool -genkeypair -v -keystore prometeo-release.jks -alias prometeo -keyalg RSA -keysize 4096 -validity 10000
base64 -w 0 prometeo-release.jks
```

Su Windows PowerShell, per convertire un keystore esistente in base64:
```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("$env:USERPROFILE\\.android\\debug.keystore"))
```

Aggiungere questi Actions Secrets:
- `ANDROID_KEYSTORE_BASE64`: output base64 del keystore.
- `ANDROID_KEYSTORE_PASSWORD`: password del keystore.
- `ANDROID_KEY_ALIAS`: alias usato sopra.
- `ANDROID_KEY_PASSWORD`: password della chiave.

Non inserire il keystore, la password o la chiave privata nel repository. La stessa chiave viene usata per PROMETEO ed EVOLUTION, che hanno applicationId distinti.

Finché i quattro secrets non sono configurati, il workflow produce APK debug di test e avvisa che non è garantita la compatibilità di aggiornamento tra esecuzioni. Non usare tali APK come canale stabile di aggiornamento.

## Primo passaggio alla firma persistente
Se una versione già installata è stata firmata con una chiave diversa o temporanea, Android rifiuterà l'aggiornamento. In quel caso:
1. Aprire la vecchia app e creare un backup, se la funzione è disponibile nella versione installata.
2. Configurare i quattro secrets e generare la build firmata.
3. Se la firma precedente è incompatibile, esportare prima i dati disponibili; solo dopo valutare la disinstallazione e installare la build firmata.
4. Importare il backup nella nuova installazione.

Non è possibile ricavare dal nuovo APK una chiave privata persa di una vecchia build.

### Migrazione se la firma precedente non è più disponibile
Se la vecchia app è una build debug e Android rifiuta l'aggiornamento per firma diversa, prima di disinstallarla si può tentare un'esportazione tecnica dei dati da un computer con ADB. Il comando funziona solo se il vecchio APK è debuggable e il dispositivo autorizza il computer:

```bash
adb devices
adb exec-out run-as it.prometeo.ultimate cat shared_prefs/prometeo_local_v1.xml > prometeo_local_v1.xml
```

Conservare il file XML sul computer. Installare la nuova versione firmata solo dopo avere verificato che il file esista e abbia dimensione non nulla; quindi aprire PROMETEO > Impostazioni > Backup, ripristino e downgrade e selezionare il file XML. L'importazione legge soltanto le chiavi dati consentite e non importa frase segreta, password, hash, endpoint o integrazioni.

Se `run-as` risponde che il pacchetto non è debuggable o non è accessibile, non disinstallare: questa via di migrazione non è disponibile e serve mantenere la firma originale per aggiornare in-place.

## VersionCode e pacchetto rollback
Il versionCode viene ricavato dall'orario di compilazione in secondi. Il pacchetto rollback riceve un valore successivo a quello dell'APK principale della stessa esecuzione. La successiva build normale viene compilata più tardi e avrà un numero maggiore.

Il rollback contiene il codice stabile precedente, ma viene distribuito come aggiornamento con versionCode crescente. In questo modo Android lo accetta senza disinstallare l'app e i dati privati restano al loro posto, purché la firma sia identica.

Da PROMETEO: Impostazioni > Backup, ripristino e downgrade > Apri versioni e pacchetti rollback. Scaricare `Prometeo-Rollback.apk` dalla release più recente e confermare l'installazione di aggiornamento. Fare prima un backup.

Il rollback non è un downgrade del versionCode: è un ripristino del codice precedente confezionato come aggiornamento compatibile. Android normalmente rifiuta un APK con versionCode inferiore sopra una versione più nuova.

## Contenuto del backup
Il file `.pmtbackup` contiene note, attività, cronologia chat, memoria ORACLE e preferenze non sensibili. Esclude frase segreta, password, hash, endpoint AI e integrazioni che potrebbero contenere credenziali. Il backup è versionato e include un checksum SHA-256 per rilevare file corrotti o alterati; il checksum non è una firma/autenticazione del mittente. Può essere importato da una versione successiva che supporti lo stesso formato.

Il versionCode viene ricavato dall'orario di compilazione in secondi, così anche le build locali e quelle CI hanno una sequenza crescente. Il pacchetto rollback usa un valore successivo all'APK principale della stessa esecuzione; la successiva build normale viene generata più tardi e avrà un valore maggiore.
