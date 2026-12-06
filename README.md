# PROMETEO ULTIMATE — progetto principale

Questa è la radice ufficiale del progetto Gradle. Aprire **questa cartella** in Android Studio: non aprire la sottocartella `pom 0.12.0` come progetto indipendente.

## Moduli
- `:androidApp` — PROMETEO ULTIMATE per Android.
- `:evolutionApp` — PROMETEO EVOLUTION, app Android separata.
- `:shared` — logica e componenti condivisi.
- `:desktopApp` — modulo desktop di supporto.

I sorgenti e la documentazione di prodotto sono conservati in `pom 0.12.0/`; il progetto Gradle principale li include direttamente da lì.

## Compilazione
Requisiti: JDK 17, Android SDK 35 e Gradle 8.9.

Da Android Studio: aprire la radice del repository e attendere Gradle Sync.

Da terminale:
```bash
gradle :shared:allTests :androidApp:assembleDebug :evolutionApp:assembleDebug
```

Gli APK vengono prodotti in:
- `pom 0.12.0/androidApp/build/outputs/apk/debug/androidApp-debug.apk`
- `pom 0.12.0/evolutionApp/build/outputs/apk/debug/evolutionApp-debug.apk`

## Versioni sorgente
- PROMETEO ULTIMATE: 0.12.2 (versionCode 11)
- PROMETEO EVOLUTION: 1.0.2 (versionCode 3)

La prossima build deve essere generata dal commit più recente di `main`. Le APK precedenti non contengono le modifiche successive.

## Stato funzionale
Sono presenti dashboard, chat locale deterministica, note, attività, preferenze, rilevamento hardware, area COSMO locale di sviluppo e companion EVOLUTION con import/export JSON locale. Il gate di auto-evoluzione è una policy di controllo: non esegue patch né modifica il codice dell'APK installato. I profili visuali sono modelli dati, non ancora un selettore grafico completo con importazione e rendering di immagini/GIF.

Non considerare operative AI generativa, LLM offline, autenticazione COSMO server-side, sincronizzazione o integrazioni DJI/D-Flight/domotica finché non vengono implementate e verificate con servizi e dispositivi reali.

Non inserire password, token, chiavi API o credenziali nel repository o negli APK.
