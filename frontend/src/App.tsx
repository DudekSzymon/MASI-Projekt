import { Navigate, NavLink, Route, Routes, useNavigate } from 'react-router-dom'
import StronaStartowa from './pages/StronaStartowa'
import Logowanie from './pages/Logowanie'
import PanelPracownika from './pages/PanelPracownika'
import PanelKierownika from './pages/PanelKierownika'
import PanelAdministratora from './pages/PanelAdministratora'
import { useAktualnyUzytkownik } from './uzytkownik/kontekst'

const NAZWY_ROL = { PRACOWNIK: 'pracownik', KIEROWNIK: 'kierownik', ADMINISTRATOR: 'administrator' } as const

export default function App() {
  const { uzytkownik, wyloguj } = useAktualnyUzytkownik()
  const navigate = useNavigate()
  const rola = uzytkownik?.rola

  function obsluzWylogowanie() {
    wyloguj()
    navigate('/logowanie')
  }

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
        <div className="uzytkownik-panel">
          {uzytkownik ? (
            <>
              <span>
                {uzytkownik.imie} {uzytkownik.nazwisko} ({NAZWY_ROL[uzytkownik.rola]})
              </span>
              <button type="button" className="przycisk-wyloguj" onClick={obsluzWylogowanie}>
                Wyloguj
              </button>
            </>
          ) : (
            <NavLink to="/logowanie">Zaloguj się</NavLink>
          )}
        </div>
      </header>
      <main className="tresc">
        <Routes>
          <Route path="/" element={<StronaStartowa />} />
          <Route path="/logowanie" element={<Logowanie />} />
          <Route
            path="/pracownik"
            element={uzytkownik ? <PanelPracownika key={uzytkownik.id} /> : <Navigate to="/logowanie" replace />}
          />
          <Route
            path="/kierownik"
            element={rola === 'KIEROWNIK' ? <PanelKierownika /> : <Navigate to={uzytkownik ? '/' : '/logowanie'} replace />}
          />
          <Route
            path="/administrator"
            element={rola === 'ADMINISTRATOR' ? <PanelAdministratora /> : <Navigate to={uzytkownik ? '/' : '/logowanie'} replace />}
          />
        </Routes>
      </main>
    </>
  )
}