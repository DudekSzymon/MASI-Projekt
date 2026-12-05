# Changelog

Historia zmian projektu „System rejestracji czasu pracy”. Najnowsze zmiany na górze.

## [KM2] – oddany 2026-12-05

### Dokumentacja KM2 – wersja końcowa (Szymon Dudek, 2026-12-05)
- Data oddania 05.12.2026. Do zespołu dołączył Bartłomiej Sobieraj (wnioski urlopowe i raport CSV w KM3).
- Logowanie JWT i panele kierownika i administratora opisane jako gotowe: diagram warstw (pakiet `security`, `AuthController`, `AuthService`), diagram komponentów (komponent „Logowanie (JWT)” bez oznaczenia „planowany”), sekwencja z tokenem JWT, rozdział 13 i tabela API z `POST /api/auth/login`, 45 testów.

### Panele kierownika i administratora w React (Bartosz Fijołek, 2026-12-05)
- `PanelKierownika` (UC07): podgląd czasu pracy pracowników działu z aktualnym stanem, sumami czasu i nadgodzin, przełączaniem miesięcy oraz widokiem szczegółowym dni po kliknięciu pracownika.
- `PanelAdministratora` (UC10–UC12): zarządzanie kontami użytkowników (dodawanie, edycja, blokowanie/odblokowanie), działami (dodawanie, edycja, przypisywanie pracowników) oraz poprawa i dodawanie brakujących wpisów czasu pracy.
- Dopisane brakujące typy DTO (`CzasPracyDzialuDto`, `PracownikCzasDto`, `DzialDto`) w `typy.ts` oraz style zakładek, znaczników stanu i formularzy w `index.css`.

### Logowanie i uprawnienia (Bartłomiej Łukasiewicz, 2026-12-04)
- Spring Security i tokeny JWT (`JwtService`, `JwtFilter`, `SecurityConfig`), szyfrowanie haseł przez `PasswordEncoder` (BCrypt).
- Endpoint `POST /api/auth/login` (`AuthController`, `AuthService`) z blokadą logowania dla zablokowanych kont.
- `AktualnyUzytkownik` pobiera id użytkownika z `SecurityContext` zamiast tymczasowego nagłówka `X-Uzytkownik-Id`.
- Sprawdzanie roli `ADMINISTRATOR` w `UzytkownikService` i `DzialService`.
- Frontend: strona logowania (`Logowanie.tsx`), wysyłanie tokenu `Authorization: Bearer` w `api.ts`, obsługa logowania w `UzytkownikProvider` i przycisk „Wyloguj”.
- Testy: 45 (wszystkie przechodzą – dodane testy logowania, uprawnień i zabezpieczeń HTTP 401/403).

### Panel pracownika w React (Szymon Dudek, 2026-12-04)
- `PanelPracownika`: przyciski „Rozpocznij pracę”, „Przerwa”, „Wróć z przerwy”, „Zakończ pracę”, bieżący stan z licznikiem, podsumowanie miesiąca i tabela dni z nadgodzinami, przełączanie miesięcy. Układ dla telefonu.
- Tymczasowy wybór użytkownika „Zalogowany jako” w nagłówku (`UzytkownikProvider`), do czasu logowania JWT. Menu zależne od roli.
- `api.ts` z obsługą komunikatów błędów `{"blad"}`, typy odpowiedzi (`typy.ts`), formatowanie czasu (`format.ts`).
- `docs/ZADANIA.md`: zadania dla Bartłomieja (logowanie JWT) i Bartosza (panele kierownika i administratora).

### Podgląd działu i korekty wpisów (Szymon Dudek, 2026-12-04)
- UC07: `GET /api/kierownik/czas-pracy` (stan i sumy z miesiąca dla pracowników działu) oraz szczegóły pracownika. Kierownik widzi tylko swój dział.
- UC12: `/api/admin/sesje` – administrator dodaje brakujące i poprawia błędne wpisy. Blokada wpisów z przyszłości i nachodzących na siebie.
- `UprawnieniaService`: sprawdzanie roli po stronie serwera, odpowiedź 403.
- Testy: 33 (wszystkie przechodzą).
- Dokumentacja KM2: zaktualizowane diagramy klas, warstw i komponentów, stan implementacji i tabela API.

### Scalenie do `main` (2026-12-04)
- PR #1 (szkielet, rejestracja czasu pracy, KM2) i PR #2 (konta i działy) scalone do `main`.

### Konta i działy (Bartłomiej Łukasiewicz, PR #2, 2026-12-03)
- REST API kont użytkowników (`UzytkownikController`, `UzytkownikService`) i działów (`DzialController`, `DzialService`).
- Obiekty DTO żądań i odpowiedzi, testy serwisów.

### Dokumentacja KM2 (Szymon Dudek, 2026-11-21)
- `docs/km2/`: sprawozdanie z częścią z KM1, diagramem klas zgodnym z kodem oraz nowymi diagramami warstw, komponentów, sekwencji („Rozpocznij pracę”) i aktywności („Dzień pracy pracownika”).
- Do uzupełnienia: data oddania, stan implementacji po scaleniu pracy całego zespołu.

### Rejestracja czasu pracy (Szymon Dudek, 2026-11-21)
- `SesjaPracyService` i `SesjaPracyController`: `/api/sesje` start, przerwa/start, przerwa/stop, stop, status, moje.
- Czas zdarzeń z zegara serwera, blokada drugiej rozpoczętej pracy, nadgodziny ponad dzienną normę.
- Obsługa błędów 409/404, tymczasowe rozpoznawanie użytkownika nagłówkiem `X-Uzytkownik-Id`.
- Dane testowe w profilu `dev`, 14 testów automatycznych.

### Szkielet projektu (Szymon Dudek, 2026-11-21)
- Backend Spring Boot 3.5 (Java 21): encje z diagramu klas, repozytoria JPA, `/api/status`, profil `dev` z H2.
- Frontend React 19 + TypeScript (Vite): routing, proxy do backendu, puste panele.
- `docker-compose.yml` z PostgreSQL 16.

## [KM1] – oddany 2026-11-21

- Dokumentacja analizy i projektu systemu (`docs/km1/`): temat, cel i zakres, założenia i technologie, aktorzy, diagram przypadków użycia, wymagania funkcjonalne i niefunkcjonalne, wstępny diagram klas.
- Założenie repozytorium GitHub, README, `.gitignore`.
