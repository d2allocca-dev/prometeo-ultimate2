# Stato avanzamento PROMETEO — 6 dicembre 2026

## Consolidamento repository
- Branch di riferimento: `main`.
- Progetto Gradle unico nella radice del repository.
- Moduli: Android PROMETEO, EVOLUTION, shared e desktop.
- Sorgenti e documentazione prodotto conservati in `pom 0.12.0/`.
- Workflow Android e backend ad avvio manuale, non a ogni push.
- VersionCode calcolato dal timestamp di compilazione; versionName visibile nella dashboard.
- ApplicationId invariati: `it.prometeo.ultimate` e `it.prometeo.evolution`.

## Continuità dati e aggiornamenti
- Aggiunta schermata Android per esportare e importare un backup versionato.
- Backup include note, attività, chat, memoria ORACLE e preferenze non sensibili; esclude frase segreta, password, hash, endpoint AI e integrazioni potenzialmente sensibili.
- Backup con checksum SHA-256 per rilevare corruzioni e alterazioni accidentali.
- Aggiunta schermata in-app per aprire il catalogo delle release e installare il pacchetto rollback.
- Workflow manuale costruisce un APK rollback dal commit stabile precedente con versionCode successivo a quello della build corrente.
- La pubblicazione delle release firmate richiede i quattro Actions Secrets descritti nella guida. Senza di essi il workflow produce APK debug di test e non garantisce aggiornamenti installabili tra esecuzioni.
- Android conserva i dati solo se applicationId e certificato di firma sono compatibili e il versionCode è uguale o superiore. Un cambio firma può richiedere migrazione iniziale tramite backup.

## Biblioteca di conoscenza
- Schermata Android per download Wi-Fi-only di lessico Morph-it! derivato dall'Università di Bologna (CC BY-SA 2.0/LGPL) e modello Qwen2.5 0.5B GGUF Apache 2.0.
- Verifica dimensione e hash (Git blob SHA-1 per il lessico, SHA-256 per il modello); risorse verificate al riavvio dell'app.
- Collegamento al catalogo ufficiale dei dump Wikimedia; i dump enciclopedici non vengono scaricati automaticamente per le dimensioni elevate.
- Il lessico scaricato è consultabile dalla chat per verificare la presenza/prefisso di una parola.
- Il modello Qwen è soltanto scaricabile: runtime llama.cpp Android, prompt template, limiti hardware e inferenza non sono ancora integrati.
- L'archivio Wiktionary con definizioni è scaricabile e verificato ma non è ancora decompresso/indicizzato né interrogabile dalla chat; serve un indicizzatore locale con attribuzione delle fonti.

## Risultati dell'audit precedente
- Corretto un possibile bypass MFA: il controllo dell'identità non accetta il parametro query `allow_mfa_pending`.
- Solo ZEUS può concedere l'eccezione di accesso COSMO agli amministratori; ADE e Poseidone gestiscono gli account ordinari ma non concedono COSMO.
- Modifiche effettive di ruolo/approvazione revocano le sessioni precedenti e invalidano l'eccezione COSMO.
- Chat: le richieste operative prevalgono sui saluti; riconosciuto il comando breve `AI?`.
- Gate di auto-evoluzione: target protetti → approvazione ZEUS → test superati → snapshot rollback → autorizzazione.

## Parti ancora da completare
- Integrare e testare llama.cpp Android per rendere utilizzabile il modello scaricato nella chat.
- Integrare i dump enciclopedici con estrazione, indicizzazione, attribuzione e ricerca locale.
- Collegare la procedura di download a una gestione completa di avanzamento, pausa/ripresa e rimozione risorse.
- Collegare la UI ai comandi PMT.EVO con proposte di modifica, esecuzione isolata, snapshot e rollback effettivi.
- Selettore grafico, importazione immagine con permesso persistente, rendering sfondi statici e animati.
- Autenticazione server-side collegata all'app, deployment e sincronizzazione sicura multi-dispositivo.
- Integrazioni DJI/D-Flight, eWeLink/Sonoff, Google Home e Alexa.
- Test funzionali su tablet/dispositivi reali, firma release e distribuzione stabile.

## Stato verifiche/build
Sono stati aggiunti test per backup/checksum, intenti lessicali e policy backend. Non è stato avviato un nuovo workflow in questa sessione: non dichiaro superati i test Gradle/pytest né la build Android aggiornata. La precedente build verde è associata al commit `0dbf1e0`, precedente a queste modifiche.

## Istruzioni operative
Aprire la radice del repository in Android Studio. Prima di distribuire aggiornamenti GitHub configurare i quattro signing secrets. Avviare il workflow Android una sola volta alla fine della sessione; verificare che la run sia verde e che la Release contenga `Prometeo-Rollback.apk`.
