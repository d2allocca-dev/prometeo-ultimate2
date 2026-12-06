# PROMETEO ULTIMATE 0.12.3

Applicazione Android nativa Kotlin / Jetpack Compose, gestita da un unico progetto Gradle nella radice del repository.

## Moduli
- PROMETEO ULTIMATE: dashboard, chat locale deterministica, note, attività, preferenze, profilo hardware, backup e biblioteca di risorse.
- PROMETEO EVOLUTION: app Android separata per importare/esportare una configurazione JSON locale.
- Shared: logica comune, policy di accesso, memoria locale, visualizzatore e test.
- COSMO backend: sorgenti API FastAPI con autenticazione, MFA, ruoli e memoria ORACLE server-side in fase di sviluppo.

## Visualizzatore della dashboard
Nella Home e nelle Impostazioni è possibile scegliere:
- **Volto**: volto olografico con movimento simulato di occhi, sguardo, palpebre, bocca e inclinazione; il profilo grafico segue la preferenza esplicita femminile/maschile/neutra.
- **Boot**: anelli e scansione di avvio animati.
- **Sfera**: nucleo luminoso con orbite e rotazioni ispirate a un reattore ARC.

La scelta viene salvata localmente e inclusa nel backup selettivo. Le animazioni sono procedurali: non rappresentano emozioni reali, non sono ancora sincronizzate con eventi vocali o con un modello AI e non attivano la fotocamera.

## Unico workflow di verifica e build
Il workflow manuale **Prometeo Ultimate - Quality & Build** esegue:
1. compilazione Python e test pytest del backend COSMO;
2. test Kotlin condivisi;
3. compilazione del modulo Desktop;
4. build APK di PROMETEO ULTIMATE ed EVOLUTION;
5. APK rollback dal precedente commit verde, se disponibile;
6. ZIP completo e artifact separati.

Da GitHub: Actions > Prometeo Ultimate - Quality & Build > Run workflow. Con `auto`, il workflow usa la firma persistente se i quattro signing secrets sono configurati; altrimenti genera APK debug.

## Build
Requisiti: JDK 17, Android SDK 35 e Gradle 8.9. Aprire **la radice del repository** in Android Studio.

Da terminale:
```bash
gradle :shared:allTests :androidApp:assembleDebug :evolutionApp:assembleDebug
```

## Continuità dati e aggiornamenti
Gli aggiornamenti normali conservano i dati se applicationId e certificato di firma sono compatibili e il versionCode non diminuisce. Per gli aggiornamenti tra esecuzioni GitHub occorre configurare i secrets `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` e `ANDROID_KEY_PASSWORD`. Senza questi secrets gli APK debug sono destinati a test e non garantiscono aggiornamenti in-place.

In PROMETEO: Impostazioni > Backup, ripristino e downgrade permette di esportare/ripristinare memoria e aprire il catalogo release. Il backup esclude credenziali, frase segreta, hash e endpoint.

## Funzioni non ancora completate
La chat corrente usa risposte locali deterministiche: non è ancora collegata a un modello generativo o LLM offline. Qwen è scaricabile ma runtime llama.cpp, prompt template e inferenza non sono ancora integrati. L'archivio Wiktionary non è ancora decompresso/indicizzato.

Il backend COSMO non è ancora collegato all'app né pubblicato su un dominio HTTPS di produzione. Il gate COSMO nel client è locale e non sostituisce l'autorizzazione server-side. EVOLUTION importa/esporta configurazioni locali, ma non sincronizza automaticamente con COSMO.

Le schede Domotica e Droni non equivalgono a connettori reali: DJI/D-Flight, eWeLink/Sonoff, Google Home e Alexa richiedono API/SDK ufficiali, credenziali e prove su dispositivi. Le funzioni vocali, il tracking dello sguardo tramite fotocamera e un avatar 3D non sono ancora implementati.

Non dichiarare attive funzioni esterne finché non vengono collegate e verificate. Prima della distribuzione reale servono backend protetto, firma release, test su dispositivi e revisione sicurezza.
