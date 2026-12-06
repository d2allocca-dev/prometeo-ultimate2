# Revisione integrazione PROMETEO — 6 dicembre 2026

## Perimetro della revisione
Sono stati riletti la configurazione Gradle della radice, i moduli Android/EVOLUTION/shared/Desktop, gli entry point Android, la dashboard e le Impostazioni, il visualizzatore, i test Kotlin, il backend COSMO, i manifest e le pipeline GitHub Actions.

## Esito della revisione funzionale

### Collegato e utilizzabile nel codice
- La Home chiama direttamente `EntityVisualizer`; non è un file isolato.
- Volto, Boot e Sfera sono selezionabili dalla Home e dalle Impostazioni.
- Il profilo volto femminile/maschile/neutro è selezionabile esplicitamente.
- Modalità e genere vengono salvati in `PlatformStore` e inclusi nelle chiavi ammesse al backup.
- Il volto anima occhi, sguardo, palpebre, bocca e inclinazione; Boot e Sfera hanno animazioni indipendenti.
- Chat locale, note, attività, impostazioni, memoria ORACLE locale e backup/ripristino sono collegati alle schermate Android.
- EVOLUTION è un'app separata e supporta salvataggio, importazione ed esportazione di configurazioni JSON locali.
- Il centro risorse scarica file da fonti fissate e ne verifica dimensioni/hash prima di considerarli validi.

### Presente ma non ancora collegato a un servizio reale
- L'endpoint AI può essere memorizzato e validato come URL HTTPS, ma il client non invia richieste a un servizio AI.
- Il modello Qwen può essere scaricato, ma non viene caricato in un runtime llama.cpp e non genera risposte.
- L'archivio Wiktionary può essere scaricato, ma non viene ancora decompresso e indicizzato.
- Il backend COSMO ha API di autenticazione/MFA/ruoli/ORACLE, ma l'app Android non lo usa e il backend non è distribuito.
- EVOLUTION salva un endpoint e una preferenza di sincronizzazione, ma non effettua sincronizzazione.
- Le strutture DeviceRegistry e DroneFlightPlan sono modelli locali: non associano o comandano dispositivi reali.
- I pannelli Domotica, Droni e Meteo non sono integrazioni operative.
- Le animazioni dell'entità sono procedurali, non reazioni a un motore conversazionale, non sono un avatar 3D e non attivano la fotocamera.

## Revisione pipeline
La pipeline unificata è predisposta per eseguire nello stesso job:
1. test Python del backend;
2. test Kotlin condivisi;
3. compilazione del modulo Desktop;
4. build APK PROMETEO ULTIMATE ed EVOLUTION;
5. APK rollback dal precedente commit Android verde, quando disponibile;
6. ZIP completo e report.

Il workflow è manuale. Non sono stati eseguiti test o build sul commit di questa revisione perché l'avvio è lasciato al comando Run dell'utente.

## Condizioni per dichiarare un risultato positivo
- La run GitHub deve terminare `success`.
- I due APK devono esistere e avere dimensione non nulla.
- Il pacchetto completo deve essere presente e scaricabile.
- I log devono confermare il completamento dei test Python e Kotlin e della compilazione.
- L'installazione e l'uso su tablet restano una verifica separata su hardware reale.

Questa revisione non dichiara completate le funzioni elencate come non collegate. Non si devono presentare segnaposto, impostazioni memorizzate o modelli dati come integrazioni attive.
