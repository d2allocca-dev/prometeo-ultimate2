# Stato avanzamento PROMETEO — 6 dicembre 2026

## Consolidamento repository
- Branch di riferimento: `main`.
- Progetto Gradle unico con configurazione nella radice del repository.
- Moduli inclusi: Android PROMETEO, EVOLUTION, shared e desktop.
- Sorgenti e documentazione conservati in `pom 0.12.0/`.
- Workflow Android aggiornato per compilare dalla radice.
- Versione PROMETEO 0.12.1 / versionCode 10.
- Versione EVOLUTION 1.0.1 / versionCode 2.
- Dashboard con identificatore visibile BUILD 0.12.1 · MAIN.

## Funzioni già presenti nel codice
- Configurazione iniziale e attivazione esplicita dell'assistente.
- Dashboard, chat locale deterministica, note, attività e impostazioni.
- Preferenza offline e rilevamento/adattamento hardware.
- Accesso COSMO locale di sviluppo, EFESTO e ORACLE con memoria locale.
- App EVOLUTION separata con importazione configurazione.
- Sorgenti backend COSMO e workflow CI.

## Da completare prima di una release operativa
- Motore AI generativo e modello LLM offline.
- Autenticazione e autorizzazione COSMO server-side, MFA, ruoli ZEUS/ADE/Poseidone, audit e revoca.
- Deployment backend, enrollment e sincronizzazione sicura multi-dispositivo.
- Integrazioni reali DJI/D-Flight, eWeLink/Sonoff, Google Home e Alexa.
- Test funzionali e di compatibilità su tablet e altri dispositivi Android.
- Firma release e distribuzione non-debug.

## Stato delle verifiche
Le modifiche strutturali e ai sorgenti sono state registrate in `main`. Non dichiarare superata la build 0.12.1 finché il workflow GitHub Actions non termina con esito positivo. L'installazione e il controllo dell'interfaccia devono poi essere confermati sul dispositivo reale.

## Istruzioni operative
Aprire la **radice del repository** in Android Studio. Non aprire `pom 0.12.0/` come progetto Gradle autonomo. Per ottenere gli APK usare il workflow GitHub Actions `Build Android APKs`.
