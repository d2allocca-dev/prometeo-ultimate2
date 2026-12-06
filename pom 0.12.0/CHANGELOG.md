# Changelog

## 0.4.0-dev
- Aggiunto adapter di persistenza locale Android/desktop.
- Salvati configurazione iniziale, attivazione, nomi, preferenza offline, note, attività e cronologia chat.
- Aggiunta specifica architetturale e contratti backend per AI, memoria, ruoli e configurazioni.
- Test e compilazione APK non eseguiti, come richiesto.

## 0.4.1-alpha – 8 novembre 2026
- Corretto il codec locale per preservare correttamente backslash e separatori nei dati.
- Salvato l'endpoint AI tra le preferenze locali.
- Rimosso l'indicatore che permetteva di dichiarare un endpoint semplicemente “configurato”: ora viene indicato soltanto il formato HTTPS inserito, non una connessione verificata.
- Corretto il ripristino della procedura iniziale affinché azzeri anche lo stato di attivazione dell'assistente.
- Aggiornata la descrizione della persistenza delle note.

## 0.6.0
- Motore locale deterministico e ricerca appunti collegati alla chat.
- Test unitari comuni aggiunti; validazione endpoint HTTPS centralizzata.

## 0.7.0
- Aggiunti modelli EFESTO, ORACLE, registro dispositivi e piano volo/checklist.
- Rafforzata la validazione dell'endpoint HTTPS (rifiuta authority con userinfo e host locali).
- Aggiunti test unitari comuni per i nuovi moduli.
- Aggiornata documentazione con limiti espliciti delle integrazioni esterne e della sicurezza client.

## 0.7.1-dev
- Rafforzata la validazione sintattica degli endpoint HTTPS.
- Rifiutati user-info, query/fragment, porte non valide e host locali/privati.
- Aggiunti test unitari Kotlin per gli endpoint.
- Aggiornati metadati Android alla versione 0.7.1-dev.

## 0.8.0 – area riservata locale
- Aggiunto accesso non pubblicizzato tramite sette tocchi sul titolo superiore.
- Credenziale locale derivata PBKDF2-HMAC-SHA256 con salt casuale.
- Aggiunti pannelli EFESTO e ORACLE accessibili solo dopo sblocco locale.
- Rimosse le etichette ORACLE dalla navigazione standard.
- Aggiunte istruzioni e limiti di sicurezza in docs/IMPLEMENTAZIONE_AREA_RISERVATA_0_8.md.

## 0.10.1-dev
- Ridisegnata la Home PROMETEO per avvicinarla al concept grafico PROMETEO/COSMO: testata blu notte, saluto, invito vocale, sei riquadri funzionali e spazio personale.
- Aggiunta guida Windows per generare un APK debug con Android Studio o Gradle.
- Nessuna integrazione esterna viene dichiarata attiva se non collegata.


## 0.10.2 - Build pipeline hardening
- Declared the Kotlin JVM plugin version explicitly for the desktop module.
- Updated Android versionName to 0.10.2-dev.
- Hardened GitHub Actions with Gradle configuration check, shared tests, APK existence check and clearer artifact naming.
- This source package has not yet been compiled on a real Android SDK runner; a successful Actions run is still required to verify the APK.

## 0.12.0-adaptive — 12 novembre 2026
- Aggiunto `AdaptiveRuntime`: profili conservativi in base a RAM totale/disponibile, core CPU, modalità risparmio energetico e acceleratori dichiarati dal dispositivo.
- Aggiunto probe Android nativo senza permessi speciali e senza invio di telemetria; la dashboard mostra il profilo hardware rilevato.
- Aggiunti test comuni per dispositivi con poca RAM, dispositivi standard, risparmio energetico e dati hardware mancanti.
- L'adattamento sceglie limiti e profili di esecuzione: non modifica fisicamente l'hardware e non installa da solo un modello AI.


## 0.12.2 — consolidamento audit
- Allineata la policy client di gestione utenti ai ruoli effettivamente autorizzati dal backend: ADMIN non può usare le API riservate a ZEUS/ADE/Poseidone.
- Rimossa la possibilità di tentare di superare il gate MFA tramite il parametro query `allow_mfa_pending`; le sessioni MFA incomplete restano ammesse solo agli endpoint dedicati di enrollment.
- Aggiunto test backend di regressione per il tentativo di bypass MFA.
- Resa esplicita la priorità delle patch: percorso e file protetti → approvazione ZEUS → test superati → snapshot di rollback → autorizzazione.
- Aggiunti test di coerenza della gerarchia dei ruoli e dell'ordine dei controlli.
- Incrementate le versioni Android a PROMETEO 0.12.2 (versionCode 11) ed EVOLUTION 1.0.2 (versionCode 3), così da distinguere la prossima APK da quella già installata.
- Precisato che il gate evolutivo non modifica il codice dell'APK e che i profili visuali non sono ancora collegati a un selettore/sfondo grafico.

- Separata l'approvazione ordinaria di un account dall'eccezione di accesso COSMO: soltanto ZEUS può concedere o revocare l'eccezione dedicata; ADE e Poseidone non possono abilitarla approvando un amministratore.
- Qualsiasi modifica a ruolo/approvazione invalida l'eventuale eccezione COSMO precedente.
- Riordinata la gestione degli intenti nella chat: richieste operative prevalgono sui saluti; riconosciuta correttamente anche la richiesta breve "AI?".
- Le modifiche effettive di ruolo/approvazione revocano le sessioni precedenti; l'autorizzazione COSMO viene invalidata quando cambia il ruolo o l'approvazione ordinaria.


## 0.12.3 — continuità dati e biblioteca di conoscenza
- VersionCode basato sul timestamp di compilazione per mantenere l'ordine anche tra build locali e CI; versionName mostrato in dashboard.
- Aggiunta configurazione di firma CI persistente tramite GitHub Actions Secrets.
- Il workflow manuale costruisce un pacchetto rollback dal commit stabile precedente, con versionCode superiore, e pubblica una Release firmata quando i secrets sono presenti.
- Aggiunte schermate Android per backup/ripristino selettivo dei dati locali e accesso al catalogo release rollback.
- Il backup versionato include note, attività, chat, ORACLE e preferenze non sensibili; esclude frase segreta, password, hash, endpoint e integrazioni potenzialmente sensibili; checksum SHA-256 anti-corruzione.
- Aggiunta biblioteca di conoscenza con download Wi-Fi-only di un lessico Morph-it! (CC BY-SA 2.0/LGPL), archivio definizioni Wiktionary (CC BY-SA 4.0) e modello Qwen GGUF; checksum e dimensioni vengono verificati.
- Aggiunto controllo lessicale nella chat per verificare la presenza di parole nel lessico scaricato.
- Aggiunto collegamento al catalogo ufficiale Wikimedia per i dump enciclopedici, senza download automatico di archivi di grandi dimensioni.
- Il runtime llama.cpp Android non è ancora integrato: il download del modello non attiva l'inferenza.
- Corretto il test backend COSMO per riattivare il ruolo ADMIN prima della seconda approvazione ZEUS.
