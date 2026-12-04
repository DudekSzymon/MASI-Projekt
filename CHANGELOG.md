# Changelog

Historia zmian projektu „System rejestracji czasu pracy”. Najnowsze zmiany na górze.

## [W trakcie] – KM2

### Konta i działy (Bartłomiej Łukasiewicz, gałąź `feature/konta-i-dzialy`, 2026-12-03)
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
