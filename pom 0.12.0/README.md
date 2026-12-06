# PROMETEO ULTIMATE 0.12.2

Applicazione Android nativa Kotlin / Jetpack Compose, gestita da un unico progetto Gradle nella radice del repository.

## Moduli
- PROMETEO ULTIMATE: dashboard, chat locale deterministica, note, attività, preferenze e rilevamento hardware.
- PROMETEO EVOLUTION: app Android separata per importare/esportare una configurazione JSON locale.
- Shared: logica comune, policy di accesso, memoria locale e test.
- COSMO backend: sorgenti API FastAPI con autenticazione, MFA, ruoli e memoria ORACLE server-side in fase di sviluppo.

## Build
Requisiti: JDK 17, Android SDK 35 e Gradle 8.9. Aprire **la radice del repository** in Android Studio.

Da terminale:
```bash
gradle :shared:allTests :androidApp:assembleDebug :evolutionApp:assembleDebug
```

Oppure avviare manualmente il workflow GitHub Actions `Build Android APKs`. Il workflow è configurato per avvio manuale, non a ogni modifica.

## Versioni sorgente
- PROMETEO ULTIMATE 0.12.2 — versionCode 11.
- PROMETEO EVOLUTION 1.0.2 — versionCode 3.

## Funzioni e limiti
La chat corrente usa risposte locali deterministiche: non è ancora collegata a un modello generativo o LLM offline. L'area COSMO nell'app Android resta un gate locale di sviluppo; non sostituisce l'autenticazione del backend. EVOLUTION salva preferenze e importa/esporta JSON, ma non sincronizza automaticamente con COSMO.

La policy di auto-evoluzione controlla richieste e priorità, ma non applica patch al codice installato. La personalizzazione visuale con sfondi importati e animati non è ancora collegata alla UI. Non dichiarare attive integrazioni DJI/D-Flight, eWeLink/Sonoff, Google Home o Alexa finché non vengono collegate e testate.

Prima di una distribuzione reale servono backend pubblicato e protetto, test su dispositivi, firma release e revisione sicurezza. Non inserire password, token, chiavi API o credenziali nel repository o negli APK.
