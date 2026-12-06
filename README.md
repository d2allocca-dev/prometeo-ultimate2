# PROMETEO ULTIMATE — progetto principale

Questa è la radice ufficiale del progetto Gradle. Aprire **questa cartella** in Android Studio: non aprire più la sottocartella `pom 0.12.0` come progetto indipendente.

## Moduli
- `:androidApp` — PROMETEO ULTIMATE per Android.
- `:evolutionApp` — PROMETEO EVOLUTION, app Android separata ma collegata all'ecosistema.
- `:shared` — logica e componenti condivisi.
- `:desktopApp` — modulo desktop di supporto.

I sorgenti e la documentazione di prodotto sono conservati in `pom 0.12.0/`; il progetto Gradle principale li include direttamente da lì.

## Compilazione
Requisiti: JDK 17, Android SDK 35 e Gradle 8.9.

Da Android Studio: aprire la radice del repository e attendere Gradle Sync.

Da terminale:
```bash
gradle :androidApp:assembleDebug :evolutionApp:assembleDebug
```

Gli APK vengono prodotti in:
- `pom 0.12.0/androidApp/build/outputs/apk/debug/androidApp-debug.apk`
- `pom 0.12.0/evolutionApp/build/outputs/apk/debug/evolutionApp-debug.apk`

## Versioni
- PROMETEO ULTIMATE: 0.12.1 (versionCode 10)
- PROMETEO EVOLUTION: 1.0.1 (versionCode 2)

La dashboard mostra la sigla di build per identificare la versione installata.

## Limiti funzionali dichiarati
La UI e i moduli locali sono presenti, ma non si devono considerare operative AI generativa, LLM offline, autenticazione COSMO server-side, backend cloud, sincronizzazione o integrazioni DJI/D-Flight/domotica finché non vengono implementate e verificate con servizi e dispositivi reali. Consultare `pom 0.12.0/docs/` per architettura, sicurezza e stato di avanzamento.

Non inserire password, token, chiavi API o credenziali nel repository o negli APK.
