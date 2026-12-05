import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'
import type { StatusSerwera } from '../typy'
import { useAktualnyUzytkownik } from '../uzytkownik/kontekst'

/** Strona startowa: krotki opis systemu, skrot do logowania lub panelu i stan polaczenia z backendem. */
export default function StronaStartowa() {
  const { uzytkownik } = useAktualnyUzytkownik()
  const [status, setStatus] = useState<StatusSerwera | null>(null)
  const [blad, setBlad] = useState<string | null>(null)

  useEffect(() => {
    api<StatusSerwera>('/status').then(setStatus).catch((e: Error) => setBlad(e.message))
  }, [])

  const panel = uzytkownik?.rola === 'ADMINISTRATOR' ? '/administrator' : '/pracownik'

  return (
    <section>
      <h1>{uzytkownik ? `Dzień dobry, ${uzytkownik.imie}` : 'Rejestracja czasu pracy'}</h1>
      <p className="start-wstep">
        Zapisuj rozpoczęcie i zakończenie pracy jednym kliknięciem. System sam liczy przepracowane
        godziny, przerwy i nadgodziny.
      </p>
      {uzytkownik ? (
        <Link to={panel} className="przycisk-glowny">
          Przejdź do swojego panelu
        </Link>
      ) : (
        <Link to="/logowanie" className="przycisk-glowny">
          Zaloguj się
        </Link>
      )}

      <div className="stan-serwera">
        {status && <>Serwer działa · {new Date(status.czasSerwera).toLocaleString('pl-PL')}</>}
        {blad && <span className="blad">Brak połączenia z serwerem. {blad}</span>}
        {!status && !blad && 'Sprawdzanie połączenia z serwerem…'}
      </div>
    </section>
  )
}
