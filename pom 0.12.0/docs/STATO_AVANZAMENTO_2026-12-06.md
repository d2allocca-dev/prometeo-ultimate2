# Stato avanzamento PROMETEO — 6 dicembre 2026

## Repository e workflow
- Branch di riferimento: `main`.
- Commit della revisione integrata: `17da4d58be0434da911bbda57e9c8ba863da0434`.
- Progetto Gradle unico nella radice; moduli Android PROMETEO, EVOLUTION, shared e desktop.
- I due workflow precedenti sono stati accorpati in un unico workflow manuale: **Prometeo Ultimate - Quality & Build** (`.github/workflows/prometeo.yml`).
- La pipeline esegue pytest backend, test Kotlin condivisi, compilazione Desktop, build di entrambi gli APK, rollback quando disponibile e ZIP completo.
- Il workflow non viene avviato automaticamente: attendere il comando Run dell'utente.

## Modifiche visuali già presenti nel codice
- Home dashboard collegata a `EntityVisualizer`.
- Selettori effettivi Volto / Boot / Sfera in Home e Impostazioni.
- Selettore del profilo volto Femminile / Maschile / Neutro.
- Preferenze `visual.mode` e `entity.gender` persistite e incluse nel backup.
- Volto olografico con animazioni procedurali di sguardo, palpebre, bocca e rotazione; Boot e Sfera ARC animati.
- Limite: animazioni locali cicliche, non ancora sincronizzate con eventi vocali/chat o inferenza AI; nessun tracking fotocamera e nessun avatar 3D.

## Funzioni locali presenti
- Configurazione iniziale e attivazione esplicita.
- Nome assistente personalizzabile.
- Chat deterministica offline per saluti, note, attività e ricerca lessicale.
- Note, attività, memoria ORACLE locale.
- Backup/ripristino selettivo con checksum e importazione XML legacy limitata.
- Centro risorse per download controllato di lessico Morph-it!, archivio Wiktionary e modello Qwen GGUF.
- EVOLUTION come app separata per import/export di configurazione JSON locale.
- Backend COSMO FastAPI con bootstrap ZEUS, ruoli, MFA e API ORACLE in sviluppo.

## Limiti funzionali ancora aperti
- Il modello Qwen è scaricabile ma llama.cpp Android, prompt template, indicizzazione e inferenza non sono collegati alla chat.
- L'archivio Wiktionary non è ancora decompresso/indicizzato per la ricerca definitoria.
- Il client Android non è collegato al backend COSMO; il gate presente nell'app è locale e non costituisce autenticazione server-side.
- Il backend non è pubblicato su un dominio HTTPS di produzione.
- EVOLUTION non riceve/sincronizza automaticamente configurazioni dal backend COSMO.
- Nessun connettore operativo DJI Neo 2/D-Flight, eWeLink/Sonoff, Google Home o Alexa.
- Le schede Domotica e Droni non controllano dispositivi fisici; i modelli/checklist non equivalgono a SDK/API reali.
- Non è attiva la voce bidirezionale, il tracking dello sguardo tramite fotocamera o un avatar 3D.
- Non esiste una vera coscienza/senzienza; l'evoluzione del codice resta protetta e supervisionata.

## Verifiche e build
- Una precedente build verde è associata al commit `0dbf1e03f7edc07cb4c753ecce0d9b27f9cbc07f`, precedente alle modifiche del visualizzatore.
- Il commit `17da4d5` non ha ancora una build aggiornata verificata.
- La revisione del codice e del workflow non equivale a compilazione: la verifica definitiva di Gradle, pytest e APK sarà data dalla nuova run manuale.
- Nessun APK viene dichiarato pronto o installabile finché la run unificata non termina con successo e gli artifact non vengono controllati.

## Passi successivi
1. Avviare una sola volta **Prometeo Ultimate - Quality & Build** con `build_type = auto`.
2. Analizzare job, log, report, APK e ZIP; correggere eventuali errori prima di dichiarare la build valida.
3. Installare l'APK su tablet e verificare dashboard, selettori visuali, persistenza, chat, note, attività e backup.
4. Pianificare separatamente le integrazioni che richiedono dominio backend, credenziali/API ufficiali e hardware reale.
