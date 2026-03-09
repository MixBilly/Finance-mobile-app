# Viglio Finance Mobile App

Prototipo Android (Compose) per una app di finanza personale e investimenti con focus iniziale sulla UI.

## UI completa (v1)
- Hero card con patrimonio totale e variazione mensile
- Quick actions (Trasferisci, Risparmia, Investi, Budget)
- Riepilogo flussi mensili (entrate/uscite/cashflow)
- Sezione investimenti con performance
- Sezione obiettivi con progress bar
- Insight AI in evidenza
- Top app bar + bottom navigation multi-tab

## Implementazione app (fase iniziale)
È stata avviata una base architetturale MVVM + UseCase + Repository:
- Layer dominio: `AccountSummary`, `Investment`, `Goal`, `Transaction`, `FinanceDashboardState`
- Layer data: `FinanceRepository` + `FakeFinanceRepository`
- Use case: `GetDashboardStateUseCase`
- Presentation: `FinanceDashboardViewModel` con `StateFlow` (`loading`, `data`, `error`)

La UI è ora collegata allo stato applicativo del ViewModel (non più hardcoded nella schermata), pronta per sostituire il repository fake con API reali o Room.

## Stack
- Kotlin + Jetpack Compose
- Material 3
- Target Android 16 (API 36)

## Build APK in questo ambiente
Per generare l'APK serve:
1. Java 17 (già configurato in `gradle.properties`)
2. Android SDK installato e raggiungibile da `ANDROID_SDK_ROOT` o `local.properties`
3. Accesso rete ai repository Gradle/Google Maven

Comando rapido:

```bash
./scripts/build-apk.sh
```

Output atteso:
- `app/build/outputs/apk/debug/app-debug.apk`

> Nota: nel container corrente, le richieste HTTP verso `services.gradle.org`, `repo1.maven.org` e `dl.google.com` rispondono `403 Forbidden`, quindi non è possibile scaricare dipendenze/plugin mancanti e completare la build APK finché la rete resta bloccata.

## Build APK su GitHub Actions
È disponibile un workflow pronto in `.github/workflows/android.yml` che compila una debug APK nel cloud e la pubblica come artifact scaricabile.

Trigger supportati:
- `push`
- `pull_request`
- `workflow_dispatch` (manuale)

Artifact prodotto:
- `app-debug-apk` contenente `app/build/outputs/apk/debug/app-debug.apk`

## Prossimi step
1. Sostituire `DemoFinanceData` con repository reali (Room + API)
2. Aggiungere autenticazione e onboarding
3. Introdurre ViewModel, use case e gestione stato per ogni tab
4. Implementare notifiche smart e motore obiettivi personalizzati
