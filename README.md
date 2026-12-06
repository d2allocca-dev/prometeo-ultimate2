# PROMETEO ULTIMATE — progetto principale

Questa è la radice ufficiale del progetto Gradle. Aprire **questa cartella** in Android Studio.

## Moduli
- `:androidApp` — PROMETEO ULTIMATE.
- `:evolutionApp` — PROMETEO EVOLUTION, app separata.
- `:shared` — logica e dati comuni.
- `:desktopApp` — modulo desktop di supporto.

I sorgenti di prodotto sono in `pom 0.12.0/`; la radice Gradle li include direttamente.

## Unico workflow di verifica e build

Il repository usa un solo workflow manuale: **Prometeo Ultimate - Quality & Build**.

1. Aprire [Actions / Prometeo Ultimate](https://github.com/d2allocca-dev/prometeo-ultimate2/actions/workflows/prometeo.yml).
2. Selezionare il branch `main`.
3. Lasciare `build_type = auto` (release se la firma persistente è configurata, altrimenti debug).
4. Premere **Run workflow**.

Il workflow esegue i test Python del backend COSMO, i test Kotlin condivisi, la compilazione del modulo Desktop, la build di PROMETEO ed EVOLUTION, il pacchetto rollback quando è disponibile un precedente commit verde e il pacchetto ZIP completo. È manuale: non parte a ogni modifica.

## Build locale
Requisiti: JDK 17, Android SDK 35 e Gradle 8.9.

```bash
gradle :shared:allTests :androidApp:assembleDebug :evolutionApp:assembleDebug
```

## Aggiornamenti e conservazione dati
ApplicationId PROMETEO: `it.prometeo.ultimate`.
ApplicationId EVOLUTION: `it.prometeo.evolution`.

Android conserva i dati durante un aggiornamento compatibile se applicationId e firma digitale coincidono e il versionCode non diminuisce. Per rendere le build GitHub aggiornabili tra esecuzioni diverse, configurare i quattro Actions Secrets descritti in `pom 0.12.0/docs/INSTALLAZIONE_AGGIORNAMENTI_DOWNGRADE.md`. Senza secrets vengono prodotti APK debug di test e non è garantita la firma stabile.

Nell'app PROMETEO sono disponibili backup/ripristino selettivo e accesso alle release rollback. Il backup include note, attività, chat, ORACLE e preferenze non sensibili; esclude credenziali, endpoint e hash di accesso.

## Stato reale delle funzioni
La dashboard consente di scegliere volto olografico, Boot e Sfera ARC; la preferenza e il genere esplicitamente scelto vengono salvati. Le animazioni sono procedurali e locali, non sono ancora sincronizzate con voce o inferenza AI.

La chat corrente usa funzioni locali deterministiche. Il modello Qwen è scaricabile ma il runtime llama.cpp Android non è ancora collegato. L'archivio Wiktionary è scaricabile ma non ancora indicizzato per le risposte della chat. L'accesso COSMO nell'app è ancora un gate locale: il backend separato non è collegato al client. Non sono ancora attive sincronizzazione multi-dispositivo né integrazioni DJI/D-Flight, eWeLink/Sonoff, Google Home o Alexa.

Una build verde dimostra il superamento dei controlli automatici e la compilazione, non il corretto funzionamento su ogni dispositivo fisico o l'attivazione di servizi esterni.

Non inserire password, token, chiavi API o chiavi di firma nel repository o negli APK.
