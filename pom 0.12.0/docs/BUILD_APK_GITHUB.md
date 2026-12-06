# Generare gli APK PROMETEO da GitHub Actions

## Repository e sorgenti
- Repository: `d2allocca-dev/prometeo-ultimate2`.
- Branch principale: `main`.
- Aprire in Android Studio la radice del repository, dove si trovano `settings.gradle.kts` e `build.gradle.kts`.
- Non aprire `pom 0.12.0/` come progetto Gradle autonomo.

## Avvio della build
Il workflow `Build Android APKs` è manuale: non parte a ogni modifica.
1. Aprire il repository GitHub e selezionare **Actions**.
2. Scegliere **Build Android APKs**.
3. Premere **Run workflow** sul branch `main`.
4. Attendere che risultino verdi i test condivisi e la compilazione di entrambe le app.
5. Aprire la singola esecuzione e scaricare gli artifact.

## Artifact
- `prometeo-ultimate-debug` — APK PROMETEO ULTIMATE.
- `prometeo-evolution-debug` — APK PROMETEO EVOLUTION.
- `prometeo-complete-package` — ZIP con sorgenti e APK della stessa esecuzione.

## Versioni sorgente
- PROMETEO ULTIMATE: 0.12.2, versionCode 11.
- PROMETEO EVOLUTION: 1.0.2, versionCode 3.

Verificare che l'esecuzione riporti il commit più recente di `main`. Un artifact generato da un commit precedente non contiene le modifiche successive.

## Limiti
Queste sono APK debug per test, non release firmate per la distribuzione. Una build verde dimostra compilazione e test automatizzati, non il corretto funzionamento su ogni dispositivo né la sicurezza del sistema. Dopo l'installazione verificare la versione Android e le schermate sul dispositivo reale.

Il progetto non contiene un Gradle Wrapper: il workflow installa Gradle 8.9 sul runner e usa JDK 17. Non inserire password, frasi segrete, chiavi API o chiavi di firma nel repository.
