import { useState, type FormEvent } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { useAktualnyUzytkownik } from '../uzytkownik/kontekst'

/** Ekran logowania adresem e-mail i haslem (UC01). */
export default function Logowanie() {
  const { uzytkownik, zaloguj } = useAktualnyUzytkownik()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [haslo, setHaslo] = useState('')
  const [blad, setBlad] = useState<string | null>(null)
  const [wTrakcie, setWTrakcie] = useState(false)

  if (uzytkownik) {
    const cel = uzytkownik.rola === 'ADMINISTRATOR' ? '/administrator' : '/pracownik'
    return <Navigate to={cel} replace />
  }

  async function wyslij(e: FormEvent) {
    e.preventDefault()
    setWTrakcie(true)
    setBlad(null)
    try {
      const zalogowany = await zaloguj(email, haslo)
      const cel = zalogowany.rola === 'ADMINISTRATOR' ? '/administrator' : '/pracownik'
      navigate(cel, { replace: true })
    } catch (err) {
      setBlad((err as Error).message)
    } finally {
      setWTrakcie(false)
    }
  }

  return (
    <section className="logowanie-sekcja">
      <h1>Logowanie</h1>
      <p className="logowanie-opis">Użyj adresu e-mail i hasła swojego konta. Konto zakłada administrator.</p>
      <form className="karta formularz-logowania" onSubmit={wyslij}>
        <label className="pole">
          <span>Adres e-mail</span>
          <input
            type="email"
            required
            autoComplete="username"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="np. pracownik@firma.pl"
          />
        </label>
        <label className="pole">
          <span>Hasło</span>
          <input
            type="password"
            required
            autoComplete="current-password"
            value={haslo}
            onChange={(e) => setHaslo(e.target.value)}
          />
        </label>
        {blad && <p className="blad" role="alert">{blad}</p>}
        <button type="submit" className="przycisk-glowny" disabled={wTrakcie}>
          {wTrakcie ? 'Logowanie...' : 'Zaloguj się'}
        </button>
      </form>
    </section>
  )
}