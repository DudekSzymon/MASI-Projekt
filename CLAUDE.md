# CLAUDE.md – kontekst projektu

Projekt zaliczeniowy z przedmiotu **Modelowanie i analiza systemów informatycznych** (MASI), Politechnika Świętokrzyska, studia niestacjonarne, grupa **1IZ22B**, rok 2026/2027, prowadzący mgr inż. Marcin Bonar. Temat: **System rejestracji czasu pracy**. Zasady zaliczenia: `Masi_Projekt_Harmonogram_Zasady_Zaliczenia.pdf` (lokalnie, poza Gitem).

## Zespół i podział prac

| Osoba | GitHub | Zakres |
|---|---|---|
| Szymon Dudek | DudekSzymon (właściciel repo) | backend: sesje pracy, przerwy, nadgodziny, podgląd działu, korekty wpisów, raporty, dokumentacja |
| Bartosz Fijołek | bartoszfijolek | frontend: panele pracownika, kierownika, administratora |
| Bartłomiej Łukasiewicz | BartekELL1994 | logowanie (Spring Security + JWT), konta, działy, wnioski urlopowe |

Prowadzący ocenia wkład po historii Gita, więc każdy commituje swoją część ze swojego konta. W repo jest też konto `bdb157` z prawem zapisu – nieznane, użytkownik miał sprawdzić, kto to.

## Stan (aktualizuj po każdym etapie)

- Na `main`: szkielet, UC02–UC05 (sesje pracy), UC07 (podgląd działu), UC10–UC11 (konta i działy, Bartłomiej), UC12 (korekty), panel pracownika w React z tymczasowym wyborem użytkownika, dokumentacja KM2. 33 testy.
- Brakuje do MVP: logowanie JWT (Bartłomiej), panele kierownika i administratora w React (Bartosz). Szczegółowe zadania: `docs/ZADANIA.md`. Nie robić ich z konta Szymona bez wyraźnej prośby (ocena indywidualnego wkładu po historii Gita). Endpointy `/api/uzytkownicy` i `/api/dzialy` nie sprawdzają jeszcze roli – dodać `UprawnieniaService.wymagajRoli(..., ADMINISTRATOR)` razem z logowaniem.
- KM3: wnioski urlopowe (UC06, UC08), raport CSV (UC09), Docker Compose całości, metryki, graf zależności.
- Data oddania KM2 w `docs/km2/dokumentacja_km2.html` – żółte pole do uzupełnienia, gdy będzie znany termin.

## Kamienie milowe

- **KM1** (analiza i projekt): oddany 21.11.2026. Źródła: `docs/km1/`.
- **KM2** (MVP + diagramy sekwencji, aktywności, warstw, komponentów, diagram klas wg kodu): w trakcie, termin do ustalenia. Źródła: `docs/km2/`. PDF musi zawierać też zaktualizowaną część z KM1.
- **KM3** (finał): metryki kodu, graf zależności, kluczowe fragmenty kodu, wnioski, ZIP z kodem.
- PDF na Moodle **2 dni przed** terminem. Nazwa pliku: `1IZ22B_MASI_PRO_KM_<nr>_Dudek_Fijolek_Lukasiewicz.pdf`.
- Dokumentacja musi być **zgodna z kodem** (wymóg regulaminu). Diagramy rysować do tego, co jest zaimplementowane, a planowane elementy oznaczać jako planowane.

## Zakres systemu (z KM1, uproszczony – nie rozszerzać bez potrzeby)

Aktorzy: Pracownik, Kierownik (dziedziczy po Pracowniku), Administrator. 12 przypadków użycia UC01–UC12: logowanie, start/przerwa/stop pracy, podgląd swojego czasu, wniosek o urlop, podgląd działu, rozpatrzenie wniosku, raport miesięczny CSV, konta, działy, poprawa wpisu. Poza zakresem: wynagrodzenia, czytniki kart.

MVP na KM2: logowanie, rejestracja czasu pracy, podgląd czasu i nadgodzin, podgląd działu, konta i działy, poprawa wpisów. Wnioski urlopowe i raport CSV: KM3.

## Technologie i struktura

- `backend/` – Java 21, Spring Boot 3.5.16, Spring Data JPA, Lombok, PostgreSQL / H2. Pakiet `pl.psk.czaspracy`: `model` (encje), `repository`, `service`, `controller`, `dto`, `config`.
- `frontend/` – React 19 + TypeScript, Vite, React Router. Widoki w `src/pages`, wywołania API w `src/api.ts`, proxy `/api` → `localhost:8080`.
- `docker-compose.yml` – tylko PostgreSQL (backend i frontend do dodania w KM3).
- `docs/km1/`, `docs/km2/` – sprawozdania (HTML → PDF) i generatory diagramów SVG (`diagrams/generate.py`, km2 importuje helpery z km1).

## Polecenia

```
cd backend && mvnw test                                          # testy (JUnit 5, Mockito)
cd backend && mvnw spring-boot:run -Dspring-boot.run.profiles=dev # backend na H2 z danymi testowymi
cd frontend && npm install && npm run dev                        # http://localhost:5173
cd frontend && npm run build && npm run lint
powershell -ExecutionPolicy Bypass -File docs\km2\build_pdf.ps1  # diagramy + PDF KM2 (Edge headless)
```

Maven nie jest zainstalowany globalnie: używać `mvnw` (wrapper). Docker Desktop zwykle wyłączony, więc do uruchamiania używać profilu `dev`.

## Ważne szczegóły implementacji

- **Tymczasowe uwierzytelnianie:** `controller/AktualnyUzytkownik` czyta id z nagłówka `X-Uzytkownik-Id`. Po dodaniu JWT zmienić tylko tę klasę.
- Czas zdarzeń zawsze z beana `Clock` (`config/ZegarConfig`, strefa Europe/Warsaw), nigdy z klienta. W testach `Clock.fixed`.
- Logika czasu pracy w encjach (`SesjaPracy.czasPracy()`, `nadgodziny()`), reguły (jedna trwająca praca, konto aktywne) w `SesjaPracyService`.
- Błędy: `BladBiznesowyException` → 409, `NieZnalezionoException` → 404 (`ObslugaBledow`), odpowiedź `{"blad": "..."}`.
- Dane testowe (profil dev, `config/DaneTestowe`): admin id 1, kierownik id 2, pracownik id 3; hasła z prefiksem `{noop}`.
- Nazewnictwo kodu po polsku bez znaków diakrytycznych w identyfikatorach.

## Zasady pracy z repozytorium

- `main` = działająca wersja. Zmiany przez gałęzie `feature/...` i pull requesty.
- Nie commitować plików z katalogu głównego typu `*.pdf` ani `diagrams/` (lokalne kopie użytkownika).
- Commity dodawać jawnie po ścieżkach (nie `git add -A`).

## Styl dokumentacji (wymagania użytkownika)

- Wygląd jak sprawozdanie Szymona: Times New Roman 12 pt, interlinia 1,5, wyjustowane, nagłówek „POLITECHNIKA ŚWIĘTOKRZYSKA” z tabelką metryczki, numerowane rozdziały, podpisy „Rysunek N.” / „Tabela N.” kursywą.
- **Prosty język, krótkie zdania. Bez długich myślników (–, —) i średników w treści.** Bez zdań typu „przedstawia tabela 12”.
- Wymagania jako zwykłe listy punktowe. Układ i objętość zbliżone do sprawozdań kolegów z roku wyżej (mniej rozbudowane).
- Każdy diagram ma pod sobą krótki opis (wymóg regulaminu: diagramy „opisane”).
- Diagramy generowane skryptami Python do SVG (bez pobierania narzędzi typu PlantUML).
- Podgląd PDF: render stron przez `Windows.Data.Pdf` (PowerShell), bo brak poppler.
