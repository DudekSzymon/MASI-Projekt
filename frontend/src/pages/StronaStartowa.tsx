import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'
import type { StatusSerwera } from '../typy'
import { useAktualnyUzytkownik } from '../uzytkownik/kontekst'

/** Strona startowa: stan polaczenia z backendem i skrot do logowania lub panelu uzytkownika. */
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
      <h1>System rejestracji czasu pracy</h1>
      {status && (
        <p className="ok">
          Backend działa. Czas serwera: {new Date(status.czasSerwera).toLocaleString('pl-PL')}
        </p>
      )}
      {blad && <p className="blad">Brak połączenia z backendem. {blad}</p>}
      {!status && !blad && <p>Sprawdzanie połączenia z backendem...</p>}
      {uzytkownik ? (
        <p>
          Witaj, {uzytkownik.imie}. <Link to={panel}>Przejdź do swojego panelu</Link>
        </p>
      ) : (
        <p>
          <Link to="/logowanie">Zaloguj się</Link>, aby korzystać z systemu.
        </p>
      )}
    </section>
  )
}