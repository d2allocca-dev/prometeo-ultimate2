# PROMETEO ULTIMATE — progetto principale

Questa è la radice ufficiale del progetto Gradle. Aprire **questa cartella** in Android Studio.

## Moduli
- `:androidApp` — PROMETEO ULTIMATE.
- `:evolutionApp` — PROMETEO EVOLUTION, app separata.
- `:shared` — logica e dati comuni.
- `:desktopApp` — modulo desktop di supporto.

I sorgenti di prodotto sono in `pom 0.12.0/`; la radice Gradle li include direttamente.

## Build
Requisiti: JDK 17, Android SDK 35 e Gradle 8.9.

```bash
gradle :shared:allTests :androidApp:assembleDebug :evolutionApp:assembleDebug
```

GitHub Actions è manuale e non parte a ogni modifica. Il workflow esegue i test condivisi, genera PROMETEO, EVOLUTION e un pacchetto rollback dal commit stabile precedente. I versionCode vengono calcolati dal timestamp di compilazione; il rollback usa un valore successivo all'APK principale.

## Aggiornamenti e conservazione dati
ApplicationId PROMETEO: `it.prometeo.ultimate`.
ApplicationId EVOLUTION: `it.prometeo.evolution`.

Android conserva i dati durante un aggiornamento compatibile se applicationId e firma digitale coincidono e il versionCode non diminuisce. Per rendere le build GitHub aggiornabili tra esecuzioni diverse, configurare i quattro Actions Secrets descritti in `pom 0.12.0/docs/INSTALLAZIONE_AGGIORNAMENTI_DOWNGRADE.md`. Senza secrets vengono prodotti APK debug di test e non è garantita la firma stabile.

Nell'app PROMETEO sono disponibili backup/ripristino selettivo e accesso alle release rollback. Il backup include note, attività, chat, ORACLE e preferenze non sensibili; esclude credenziali, endpoint e hash di accesso.

## Biblioteca di conoscenza
La schermata Impostazioni permette di scaricare un lessico Morph-it! derivato dall'Università di Bologna, un archivio definizioni Wiktionary CC BY-SA 4.0 e un modello Qwen GGUF Apache 2.0, entrambi con checksum e download Wi-Fi-only. Il catalogo Wikimedia consente di scegliere dump enciclopedici di grandi dimensioni. Il runtime llama.cpp Android non è ancora collegato: il download del modello non attiva da solo l'inferenza. L'archivio Wiktionary è scaricabile ma non ancora indicizzato per le risposte della chat.

## Stato reale delle funzioni
La chat corrente usa ancora funzioni locali deterministiche. Non dichiarare attive AI generativa, LLM offline, autenticazione COSMO server-side, sincronizzazione o integrazioni DJI/D-Flight/domotica finché non vengono implementate e verificate su dispositivi e servizi reali.

Non inserire password, token, chiavi API o chiavi di firma nel repository o negli APK.
