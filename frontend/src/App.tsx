import { NavLink, Route, Routes } from 'react-router-dom'
import StronaStartowa from './pages/StronaStartowa'
import PanelPracownika from './pages/PanelPracownika'
import PanelKierownika from './pages/PanelKierownika'
import PanelAdministratora from './pages/PanelAdministratora'
import { useAktualnyUzytkownik } from './uzytkownik/kontekst'

const NAZWY_ROL = { PRACOWNIK: 'pracownik', KIEROWNIK: 'kierownik', ADMINISTRATOR: 'administrator' } as const

export default function App() {
  const { uzytkownik, uzytkownicy, wybierz } = useAktualnyUzytkownik()
  const rola = uzytkownik?.rola

  return (
    <>
      <header className="naglowek">
        <strong>Rejestracja czasu pracy</strong>
        <nav>
          <NavLink to="/" end>Start</NavLink>
          {(rola === 'PRACOWNIK' || rola === 'KIEROWNIK') && <NavLink to="/pracownik">Mój czas pracy</NavLink>}
          {rola === 'KIEROWNIK' && <NavLink to="/kierownik">Mój dział</NavLink>}
          {rola === 'ADMINISTRATOR' && <NavLink to="/administrator">Administracja</NavLink>}
        </nav>
        {/* TYMCZASOWO zamiast logowania (JWT w przygotowaniu) */}
        <label className="wybor-uzytkownika">
          <span>Zalogowany jako:</span>
          <select value={uzytkownik?.id ?? ''} onChange={(e) => wybierz(Number(e.target.value))}>
            {uzytkownicy.length === 0 && <option value="">brak kont</option>}
            {uzytkownicy.map((u) => (
              <option key={u.id} value={u.id}>
                {u.imie} {u.nazwisko} ({NAZWY_ROL[u.rola]})
              </option>
            ))}
          </select>
        </label>
      </header>
      <main className="tresc">
        <Routes>
          <Route path="/" element={<StronaStartowa />} />
          <Route path="/pracownik" element={<PanelPracownika key={uzytkownik?.id ?? 0} />} />
          <Route path="/kierownik" element={<PanelKierownika />} />
          <Route path="/administrator" element={<PanelAdministratora />} />
        </Routes>
      </main>
    </>
  )
}
