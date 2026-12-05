# Zadania do KM2

Co zostało do zrobienia, żeby na KM2 pokazać działającą aplikację. Backend dla wszystkich zadań jest gotowy (poza logowaniem). Każdy robi swoją część na osobnej gałęzi, ze swojego konta GitHub, i zakłada pull request do `main`.

Uruchomienie do pracy:

```
cd backend && mvnw spring-boot:run -Dspring-boot.run.profiles=dev
cd frontend && npm install && npm run dev      # http://localhost:5173
```

Konta testowe (profil dev): `admin@firma.pl` / `admin123`, `kierownik@firma.pl` / `kierownik123`, `pracownik@firma.pl` / `pracownik123`. Hasła są na razie zapisane z prefiksem `{noop}` (bez szyfrowania).

Na razie zamiast logowania w nagłówku strony jest lista „Zalogowany jako”, a frontend wysyła nagłówek `X-Uzytkownik-Id`. Wzór gotowego widoku: `frontend/src/pages/PanelPracownika.tsx`.

---

## Bartłomiej – logowanie (UC01), gałąź `feature/logowanie`

1. **Zależności** w `backend/pom.xml`: `spring-boot-starter-security` oraz biblioteka JWT (np. `io.jsonwebtoken:jjwt-api`, `jjwt-impl`, `jjwt-jackson`).
2. **Hasła:** bean `PasswordEncoder` (`PasswordEncoderFactories.createDelegatingPasswordEncoder()` obsłuży istniejące `{noop}` i nowe `{bcrypt}`). W `UzytkownikService.utworzUzytkownika` zapisywać skrót hasła. W `DaneTestowe` można przejść na BCrypt.
3. **Endpoint** `POST /api/auth/login` z `{email, haslo}` → `{token, uzytkownik: UzytkownikDto}`. Zablokowane konto nie może się zalogować (wymaganie z KM1).
4. **Filtr JWT** (`OncePerRequestFilter`): odczyt `Authorization: Bearer <token>`, ustawienie użytkownika w `SecurityContext`. Wszystko poza `/api/auth/**` i `/api/status` wymaga tokenu.
5. **`controller/AktualnyUzytkownik`:** zamiast nagłówka `X-Uzytkownik-Id` brać id z `SecurityContext`. To jedyna klasa, którą trzeba zmienić – kontrolery i serwisy zostają bez zmian.
6. **Uprawnienia w swoich endpointach:** w `UzytkownikService` i `DzialService` wywołać `uprawnienia.wymagajRoli(aktualny.id(), Rola.ADMINISTRATOR)` dla operacji zmieniających dane (teraz każdy może zakładać konta).
7. **Frontend:** strona `Logowanie.tsx` (formularz e-mail i hasło), zapis tokenu, w `src/api.ts` dodać nagłówek `Authorization` zamiast `X-Uzytkownik-Id`, w `UzytkownikProvider` brać użytkownika z odpowiedzi logowania zamiast listy „Zalogowany jako”, przycisk „Wyloguj”.
8. **Testy:** logowanie poprawne, złe hasło, zablokowane konto, żądanie bez tokenu → 401.

## Bartosz – panele kierownika i administratora, gałąź `feature/panele`

### Panel kierownika (UC07) – `frontend/src/pages/PanelKierownika.tsx`
- `GET /api/kierownik/czas-pracy?rok=&miesiac=` → lista działów, w każdym pracownicy: `imie`, `nazwisko`, `stan` (POZA_PRACA / W_PRACY / PRZERWA), `sumaMinut`, `sumaNadgodzinMinut`.
- Tabela pracowników z kolorowym stanem i sumami, przełączanie miesiąca (jak w panelu pracownika).
- Kliknięcie pracownika → `GET /api/kierownik/pracownicy/{id}/czas-pracy?rok=&miesiac=` → tabela dni (ten sam format co `/api/sesje/moje`, można użyć tabeli z `PanelPracownika`).

### Panel administratora (UC10–UC12) – `frontend/src/pages/PanelAdministratora.tsx`
- **Konta:** `GET /api/uzytkownicy`, `POST /api/uzytkownicy` (`imie, nazwisko, email, haslo, rola, normaDzienna, dzialId`), `PUT /api/uzytkownicy/{id}`, `POST /api/uzytkownicy/{id}/zablokuj` i `/odblokuj`. Dokładne pola w `backend/.../dto/UtworzUzytkownikaRequest.java` i `EdytujUzytkownikaRequest.java`.
- **Działy:** `GET /api/dzialy`, `POST /api/dzialy` (`nazwa, kierownikId`), `PUT /api/dzialy/{id}`, `PUT /api/dzialy/{dzialId}/pracownicy/{uzytkownikId}`.
- **Poprawa wpisów:** wybór pracownika i miesiąca → `GET /api/admin/uzytkownicy/{id}/sesje?rok=&miesiac=`. Edycja godzin wpisu `PUT /api/admin/sesje/{id}` z `{rozpoczecie, zakonczenie}` (format `2026-12-03T08:00:00`). Dodanie brakującego wpisu `POST /api/admin/sesje` z `{uzytkownikId, rozpoczecie, zakonczenie}`.
- Błędy z API przychodzą jako `{"blad": "..."}` – funkcja `api()` z `src/api.ts` zamienia je na wyjątek z tym komunikatem, wystarczy go wyświetlić.

Typy odpowiedzi są w `frontend/src/typy.ts`, formatowanie czasu w `frontend/src/format.ts`. Brakujące typy (np. `CzasPracyDzialuDto`, `DzialDto`) dopisać tam.

---

Po zrobieniu swojej części dopisz krótką notkę w `docs/CHANGELOG.md`. Szymon zaktualizuje rozdział „Stan implementacji” w sprawozdaniu KM2.
