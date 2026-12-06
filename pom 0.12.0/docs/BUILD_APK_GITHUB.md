# Generare gli APK PROMETEO da GitHub Actions

## Avvio
Il workflow `Build Android APKs` è manuale e non parte a ogni modifica.
1. Aprire il repository GitHub e selezionare **Actions**.
2. Scegliere **Build Android APKs**.
3. Premere **Run workflow** sul branch `main`.
4. Il workflow esegue i test condivisi, compila PROMETEO ed EVOLUTION, costruisce il pacchetto rollback dal commit stabile precedente e pubblica gli artifact.
5. Se la firma persistente è configurata, crea anche una GitHub Release con gli APK aggiornabili e il rollback.

## Artifact
- `prometeo-ultimate-apk` — APK PROMETEO ULTIMATE.
- `prometeo-evolution-apk` — APK PROMETEO EVOLUTION.
- `prometeo-rollback-apk` — codice stabile precedente, confezionato con versionCode superiore.
- `prometeo-complete-package` — ZIP con sorgenti e APK della stessa esecuzione.

## Aggiornamenti senza perdita dati
ApplicationId PROMETEO: `it.prometeo.ultimate`.
ApplicationId EVOLUTION: `it.prometeo.evolution`.

Android conserva i dati durante l'aggiornamento se applicationId e certificato di firma sono compatibili e il versionCode non diminuisce. Il workflow assegna un versionCode basato sul timestamp di compilazione; il pacchetto rollback usa un timestamp successivo a quello dell'APK principale. Per mantenere la stessa firma tra esecuzioni occorre configurare i quattro GitHub Actions Secrets descritti in `INSTALLAZIONE_AGGIORNAMENTI_DOWNGRADE.md`.

Senza i secrets, il workflow produce APK debug di test e avvisa che non sono garantiti aggiornamenti installabili tra run diverse. La build rimane utilizzabile per verifiche, ma non deve essere considerata un canale stabile di aggiornamento.

## Downgrade
La release include `Prometeo-Rollback.apk`, costruito dal commit stabile precedente con versionCode progressivo e la stessa firma persistente. Nell'app: Impostazioni > Backup, ripristino e downgrade > Apri versioni e pacchetti rollback. Non disinstallare l'app per effettuare il rollback.

## Versioni
Il versionName e il versionCode sono calcolati a partire dal numero di esecuzione GitHub. La dashboard mostra il versionName effettivo installato.

Il progetto non contiene un Gradle Wrapper: il workflow installa Gradle 8.9 e JDK 17. Una build verde dimostra il superamento dei controlli automatici e la compilazione, non il corretto funzionamento su ogni dispositivo fisico.
