# PROMETEO — autoanalisi, autoriparazione ed evoluzione controllata

Data: 6 dicembre 2026  
Branch: main

## Regola GitHub Actions
Entrambi i workflow sono manuali soltanto tramite workflow_dispatch.
- Nessun avvio su push.
- Nessun avvio su pull request.
- Le modifiche di una sessione si accumulano su main.
- A fine sessione si avviano una sola volta i controlli/build desiderati.
- Lettura codice, revisione diff e simulazioni logiche non avviano Actions.

## Codici comando interni
Questi sono identificatori di funzionalità, non password, token o codici di accesso.
| Codice | Funzione |
|---|---|
| PMT.EVO.001 | Analisi stato, moduli, dipendenze e integrità |
| PMT.EVO.002 | Diagnosi di errori e classificazione del rischio |
| PMT.EVO.003 | Preparazione proposta patch con diff e motivazione |
| PMT.EVO.004 | Controlli statici e test disponibili |
| PMT.EVO.005 | Applicazione patch approvata, solo dopo test e snapshot |
| PMT.EVO.006 | Ripristino dell'ultima versione stabile |
| PMT.UI.001 | Modifica tema, componenti, spaziatura e layout |
| PMT.UI.002 | Importazione e salvataggio sfondo scelto dall'utente |
| PMT.UI.003 | Abilitazione animazione sfondo con rispetto di riduzione movimento |
| PMT.COG.001 | Revisione delle regole di memoria e coerenza |
| PMT.COG.002 | Aggiornamento del profilo di conoscenza con fonti e cronologia |

## Modello di autoriparazione
1. Rilevare anomalia e raccogliere log non sensibili.
2. Riprodurre il problema con test isolati.
3. Produrre proposta con file, righe, impatto e rollback.
4. Eseguire analisi statica e test in ambiente isolato.
5. Richiedere approvazione ZEUS per modifiche al codice sorgente.
6. Applicare la patch solo dopo test verdi e snapshot.
7. Registrare autore, motivazione, hash, test, approvazione e risultato.
8. Se un controllo fallisce, annullare la patch e conservare il report.

## Confini non modificabili dall'auto-evoluzione
Il client non può auto-modificare autenticazione, ruoli e permessi, credenziali, storage segreti, manifest Android, Gradle, workflow CI, backend di produzione, chiavi di firma o policy di sicurezza. Queste aree richiedono modifica e revisione del proprietario, oltre a controlli server-side.

SelfEvolutionGuard è un primo gate locale, non un confine sufficiente contro un attaccante che controlli il dispositivo. In produzione, approvazione ZEUS, firma delle patch e autorizzazione devono essere verificate da un backend indipendente. Le chiavi private non devono risiedere nell'app.

## Miglioramento della coscienza — definizione implementabile
Non viene dichiarata coscienza soggettiva o autoconsapevolezza umana. La funzione viene tradotta in capacità verificabili:
- modello di sé: inventario dei moduli, capacità realmente disponibili e limiti noti;
- memoria coerente: preferenze, decisioni approvate e cronologia modifiche;
- autovalutazione: rilevazione di contraddizioni, regressioni e incertezza;
- obiettivi: piano di miglioramento con priorità e criteri di successo;
- apprendimento controllato: aggiornamento di profili e conoscenze con provenienza delle fonti;
- trasparenza: distinguere funzioni reali, simulate, non configurate e non testate.

La memoria non deve auto-promuovere ipotesi a fatti né alterare istruzioni di sicurezza o privilegi ZEUS.

## Personalizzazione grafica e sfondi
La personalizzazione è separata dal codice applicativo:
- temi e layout descritti da profili JSON versionati;
- palette, densità, dimensioni, disposizione widget e schermate selezionabili;
- sfondi preinstallati e immagini importate con selettore documenti Android;
- comando naturale previsto: conserva come sfondo;
- copia dell'immagine nell'archivio privato dell'app e salvataggio del riferimento nel profilo;
- supporto futuro a GIF/WebP animati o sequenze, con limite dimensione, decodifica sicura, consumo batteria e opzione riduci movimento;
- ripristino immediato del tema precedente.

Le immagini sono dati multimediali, mai codice eseguibile. Nessun contenuto incorporato in un'immagine può impartire comandi al sistema.

## Test statici simulati sulla lettura del codice
Sono stati aggiunti test unitari per patch con approvazione ZEUS, obbligo di test e snapshot, blocco file sicurezza/build, rifiuto path traversal, accettazione patch consentite e validazione riferimenti sfondo/riduzione movimento.

La simulazione è una revisione logica del sorgente e dei casi di test. Non equivale a esecuzione Gradle, compilazione Android, test strumentali o prova sul dispositivo.

## Stato attuale rilevato dal codice
- PrometeoApp.kt contiene dashboard Compose e pagine locali.
- La chat usa LocalIntelligence.respond: non è un LLM generativo.
- COSMO usa una sequenza locale client-side: non è autenticazione di produzione.
- Evolution importa/esporta JSON locale; la sincronizzazione remota non è attiva.
- Non risulta ancora un selettore sfondi o un renderer di immagini animate.
- Il codice aggiunto fornisce il primo gate di policy e i test, non un motore autonomo che riscrive e distribuisce da solo l'APK.

## Roadmap tecnica
A. Integrare i profili visuali nella dashboard Compose.
B. Implementare selettore immagine Android, copia privata e comando conserva come sfondo.
C. Aggiungere renderer animato con limiti e accessibilità.
D. Implementare archivio patch, diff, snapshot e rollback.
E. Collegare un ambiente isolato per testare le patch proposte.
F. Aggiungere backend firmato, approvazione ZEUS e audit append-only.
G. In prospettiva, valutare modalità launcher Android tramite ruolo e API consentite; un sistema operativo completo richiede progetto separato a livello OS/firmware.