# Punktator

Prosty licznik punktów na Androida (Kotlin, Jetpack Compose, Material 3).

## Funkcje

- dowolna liczba graczy z własnymi nazwami,
- przyciski +0,5 / +1 / +2 / +5 oraz -0,5 / -1,
- własna wartość (dodawanie lub odejmowanie, do 2 miejsc po przecinku),
- cofanie ostatniej operacji (przycisk pokazuje, co zostanie cofnięte),
- ranking końcowy z remisami (ex aequo),
- stan gry jest zapisywany na telefonie: przetrwa obrót ekranu i zamknięcie aplikacji,
- przy zakończeniu gry z punktami (także przyciskiem „wstecz”) aplikacja prosi o potwierdzenie.

## Budowanie

### Lokalnie

```
./gradlew testDebugUnitTest   # testy jednostkowe
./gradlew assembleDebug       # APK: app/build/outputs/apk/debug/app-debug.apk
```

### GitHub Actions

1. Wrzuć zawartość tego katalogu do repozytorium.
2. Wejdź w **Actions** i wybierz **Build Android APK**.
3. Kliknij **Run workflow** albo poczekaj na automatyczny build po commicie.
4. Po zakończeniu otwórz wykonanie workflow i pobierz artefakt **punktator-apk**.
5. Rozpakuj ZIP i zainstaluj `app-debug.apk`.

## Struktura kodu

| Plik | Zawartość |
| --- | --- |
| `Model.kt` | `Player`, `Change`, `GameState`, `Screen` |
| `Points.kt` | parsowanie i formatowanie punktów (setne części w `Long`), miejsca w rankingu |
| `GameLogic.kt` | czysta logika gry (funkcje na `GameState`), pokryta testami |
| `GameViewModel.kt` | trzyma stan i zapisuje go po każdej zmianie |
| `GameStorage.kt` | zapis/odczyt stanu (SharedPreferences, JSON) |
| `Theme.kt`, `*Screen.kt`, `CustomPointsDialog.kt` | interfejs |
