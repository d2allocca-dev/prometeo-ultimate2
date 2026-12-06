# Stato avanzamento PROMETEO — 6 dicembre 2026

## Consolidamento repository
- Branch di riferimento: `main`.
- Progetto Gradle unico nella radice del repository.
- Moduli: Android PROMETEO, EVOLUTION, shared e desktop.
- Sorgenti e documentazione prodotto conservati in `pom 0.12.0/`.
- Workflow Android e backend ad avvio manuale, non a ogni push.
- Prossima versione sorgente PROMETEO 0.12.2 / versionCode 11.
- Prossima versione sorgente EVOLUTION 1.0.2 / versionCode 3.

## Risultati dell'audit
- Rilevato che l'ultima APK disponibile era stata compilata da un commit precedente a sette commit presenti ora su `main`; per questo l'installazione non mostrava le modifiche recenti.
- Corretto un possibile bypass MFA: il controllo dell'identità non accetta più il parametro query `allow_mfa_pending`. Le sessioni in attesa di MFA possono accedere soltanto agli endpoint dedicati di configurazione/conferma MFA.
- Allineata la policy client di gestione utenti al backend: ADMIN non ha i privilegi di gestione riservati a ZEUS/ADE/Poseidone.
- Separata l'approvazione ordinaria degli account dall'eccezione COSMO: soltanto ZEUS può concedere l'accesso COSMO aggiuntivo a un ADMIN; ADE/Poseidone non possono farlo approvando un account.
- Ogni modifica effettiva di ruolo o approvazione ordinaria azzera una precedente eccezione COSMO e revoca le sessioni già emesse; le sessioni incomplete o di account non approvati non superano i controlli backend.
- Nella chat, le richieste operative (memoria, attività, offline, stato AI) prevalgono sui saluti; il comando breve `AI?` viene riconosciuto anche se l'acronimo è composto da due lettere.
- Resa esplicita la sequenza di autorizzazione delle patch: target consentito → approvazione ZEUS → test superati → snapshot rollback → autorizzazione.
- Aggiunti test di regressione backend per bypass MFA, eccezione COSMO ZEUS-only e permessi ADMIN; aggiunti test comuni per ruoli, priorità patch e sovrapposizione degli intenti.
- Corrette le etichette di versione visibili in PROMETEO ed EVOLUTION.

## Funzioni presenti
- Configurazione iniziale e attivazione esplicita dell'assistente.
- Dashboard, chat locale deterministica, note, attività e impostazioni.
- Preferenza offline e rilevamento/adattamento hardware.
- Gate COSMO locale di sviluppo, EFESTO e ORACLE con memoria locale.
- EVOLUTION separata con import/export JSON locale.
- Backend COSMO con API di bootstrap, enrollment, login, MFA, ruoli, configurazioni, audit e memoria.

## Parti ancora da completare
- Collegamento reale della UI ai comandi PMT.EVO, con proposte di modifica, esecuzione isolata dei test, snapshot e rollback.
- Applicazione sicura di aggiornamenti di moduli/configurazioni: l'APK Android installato non può riscrivere autonomamente il proprio codice firmato.
- Selettore grafico, importazione immagine con permesso persistente, rendering sfondi statici e animati, profili e accessibilità.
- Modello AI generativo e LLM offline.
- Autenticazione server-side collegata all'app, deployment, enrollment e sincronizzazione sicura multi-dispositivo.
- Integrazioni DJI/D-Flight, eWeLink/Sonoff, Google Home e Alexa.
- Test funzionali su tablet/dispositivi reali, firma release e distribuzione non-debug.

## Stato verifiche/build
L'ultima esecuzione GitHub Actions completata con successo era associata al commit precedente `0dbf1e0`, non ai sorgenti più recenti. La prossima APK deve essere compilata dal commit aggiornato di `main`. I test aggiunti non sono ancora dichiarati superati finché non viene eseguito il workflow manuale. Non sono stati effettuati test su dispositivo fisico.

## Istruzioni operative
Aprire la **radice del repository** in Android Studio. Non aprire `pom 0.12.0/` come progetto Gradle autonomo. Per la consegna, avviare una sola volta `Build Android APKs` al termine della sessione.
