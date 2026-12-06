# Generare gli APK PROMETEO da GitHub Actions

## Unico workflow

Il repository contiene un solo workflow manuale: **Prometeo Ultimate - Quality & Build**.

1. Aprire [Actions / Prometeo Ultimate](https://github.com/d2allocca-dev/prometeo-ultimate2/actions/workflows/prometeo.yml).
2. Selezionare il branch `main`.
3. Scegliere `auto` in `build_type` (impostazione consigliata).
4. Premere **Run workflow**.

Non avviare workflow separati “Quality” o “Ultimate”: i controlli e la build sono riuniti in questa unica esecuzione.

## Controlli eseguiti
- installazione dipendenze Python e compilazione sintattica del backend;
- test automatici pytest del backend COSMO;
- test Kotlin condivisi;
- compilazione Kotlin del modulo Desktop;
- compilazione APK di PROMETEO ULTIMATE ed EVOLUTION;
- creazione del pacchetto rollback dal precedente commit Android verde, se disponibile;
- creazione ZIP completo e caricamento degli artifact.

Il workflow è manuale e non parte a ogni push.

## Scelta della build
- `auto`: release firmata se tutti e quattro i signing secrets sono validi; altrimenti debug.
- `debug`: APK di test, anche se la firma release è configurata.
- `release`: richiede tutti i signing secrets e interrompe la run se mancano o sono incompleti.

Secrets richiesti per la firma persistente:
- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

Per aggiornare un'installazione esistente, la chiave deve essere la stessa che ha firmato l'APK già installato. Le istruzioni per verificare/mantenere il certificato sono in `INSTALLAZIONE_AGGIORNAMENTI_DOWNGRADE.md`.

## Artifact
- `prometeo-ultimate-apk` — APK PROMETEO ULTIMATE.
- `prometeo-evolution-apk` — APK PROMETEO EVOLUTION.
- `prometeo-rollback-apk` — APK rollback, se esiste un precedente commit verde.
- `prometeo-complete-package` — ZIP con sorgenti e APK della stessa esecuzione.
- `prometeo-quality-reports` — report pytest e report dei test Kotlin, se generati.

## Limiti della verifica
Una run verde dimostra che i test automatici inclusi sono passati e che i pacchetti sono stati compilati. Non dimostra il corretto funzionamento su ogni tablet/telefono, non testa DJI/domotica o servizi esterni e non sostituisce una prova d'installazione fisica. Gli APK debug non sono garantiti come aggiornamenti tra esecuzioni diverse.
