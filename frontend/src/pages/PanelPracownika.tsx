import { useCallback, useEffect, useState } from 'react'
import { api } from '../api'
import { czasTrwania, dzien, godzina, minutyPrzerw, nazwaMiesiaca } from '../format'
import type { PodsumowanieMiesiacaDto, StatusPracyDto } from '../typy'
import { useAktualnyUzytkownik } from '../uzytkownik/kontekst'

const OPIS_STANU = {
  POZA_PRACA: 'Poza pracą',
  W_PRACY: 'W pracy',
  PRZERWA: 'Przerwa',
} as const

/** Panel pracownika: rejestracja czasu pracy (UC02-UC04) i podglad swojego czasu pracy (UC05). */
export default function PanelPracownika() {
  const { uzytkownik } = useAktualnyUzytkownik()
  const dzis = new Date()
  const [okres, setOkres] = useState({ rok: dzis.getFullYear(), miesiac: dzis.getMonth() + 1 })
  const [status, setStatus] = useState<StatusPracyDto | null>(null)
  const [podsumowanie, setPodsumowanie] = useState<PodsumowanieMiesiacaDto | null>(null)
  const [blad, setBlad] = useState<string | null>(null)
  const [wTrakcie, setWTrakcie] = useState(false)
  const [, setTik] = useState(0)

  const odswiez = useCallback(async () => {
    try {
      const [s, p] = await Promise.all([
        api<StatusPracyDto>('/sesje/status'),
        api<PodsumowanieMiesiacaDto>(`/sesje/moje?rok=${okres.rok}&miesiac=${okres.miesiac}`),
      ])
      setStatus(s)
      setPodsumowanie(p)
    } catch (e) {
      setBlad((e as Error).message)
    }
  }, [okres])

  useEffect(() => {
    if (uzytkownik) odswiez()
  }, [uzytkownik, odswiez])

  // licznik trwajacej pracy odswiezany co 20 sekund
  useEffect(() => {
    const zegar = setInterval(() => setTik((t) => t + 1), 20000)
    return () => clearInterval(zegar)
  }, [])

  async function wykonaj(sciezka: string) {
    setWTrakcie(true)
    setBlad(null)
    try {
      await api(sciezka, { method: 'POST' })
      await odswiez()
    } catch (e) {
      setBlad((e as Error).message)
    } finally {
      setWTrakcie(false)
    }
  }

  function zmienMiesiac(o: number) {
    setOkres(({ rok, miesiac }) => {
      const d = new Date(rok, miesiac - 1 + o, 1)
      return { rok: d.getFullYear(), miesiac: d.getMonth() + 1 }
    })
  }

  if (!uzytkownik) return <p>Wybierz użytkownika w nagłówku strony.</p>

  const stan = status?.stan ?? 'POZA_PRACA'
  const sesja = status?.sesja ?? null
  const minutyTeraz = sesja
    ? Math.max(0, Math.round((Date.now() - new Date(sesja.rozpoczecie).getTime()) / 60000) - minutyPrzerw(sesja.przerwy))
    : 0

  const licznik = `${Math.floor(minutyTeraz / 60)}:${String(minutyTeraz % 60).padStart(2, '0')}`
  const dataDzis = dzis.toLocaleDateString('pl-PL', { weekday: 'long', day: 'numeric', month: 'long' })

  return (
    <section>
      <div className="tytul-strony">
        <h1>Mój czas pracy</h1>
        <span className="data-dzis">{dataDzis}</span>
      </div>

      <div className={`karta status status-${stan.toLowerCase()}`}>
        <div>
          <div className="status-etykieta">{OPIS_STANU[stan]}</div>
          <div className="licznik" aria-label={`Przepracowano ${czasTrwania(minutyTeraz)}`}>{licznik}</div>
          {sesja ? (
            <div className="status-opis">
              Od {godzina(sesja.rozpoczecie)}
              {sesja.przerwy.length > 0 && `, przerwy ${czasTrwania(minutyPrzerw(sesja.przerwy))}`}
            </div>
          ) : (
            <div className="status-opis">Nie masz rozpoczętej pracy.</div>
          )}
        </div>
        <div className="przyciski">
          {stan === 'POZA_PRACA' && (
            <button className="duzy start" disabled={wTrakcie} onClick={() => wykonaj('/sesje/start')}>
              Rozpocznij pracę
            </button>
          )}
          {stan === 'W_PRACY' && (
            <button className="duzy przerwa" disabled={wTrakcie} onClick={() => wykonaj('/sesje/przerwa/start')}>
              Przerwa
            </button>
          )}
          {stan === 'PRZERWA' && (
            <button className="duzy przerwa" disabled={wTrakcie} onClick={() => wykonaj('/sesje/przerwa/stop')}>
              Wróć z przerwy
            </button>
          )}
          {stan !== 'POZA_PRACA' && (
            <button className="duzy stop" disabled={wTrakcie} onClick={() => wykonaj('/sesje/stop')}>
              Zakończ pracę
            </button>
          )}
        </div>
      </div>

      {blad && <p className="blad" role="alert">{blad}</p>}

      <div className="naglowek-sekcji">
        <h2>{podsumowanie ? nazwaMiesiaca(podsumowanie.rok, podsumowanie.miesiac) : 'Miesiąc'}</h2>
        <div className="nawigacja-miesiaca">
          <button onClick={() => zmienMiesiac(-1)} aria-label="Poprzedni miesiąc">‹</button>
          <button onClick={() => zmienMiesiac(1)} aria-label="Następny miesiąc">›</button>
        </div>
      </div>

      {podsumowanie && (
        <>
          <div className="podsumowanie">
            <div className="karta"><span>Przepracowano</span><strong>{czasTrwania(podsumowanie.sumaMinut)}</strong></div>
            <div className="karta"><span>Nadgodziny</span><strong>{czasTrwania(podsumowanie.sumaNadgodzinMinut)}</strong></div>
            <div className="karta"><span>Norma dzienna</span><strong>{podsumowanie.normaDziennaGodzin} h</strong></div>
          </div>

          {podsumowanie.dni.length === 0 ? (
            <p className="pusto">Brak wpisów w tym miesiącu.</p>
          ) : (
            <div className="tabela-przewijana">
              <table className="tabela">
                <thead>
                  <tr><th>Dzień</th><th>Godziny pracy</th><th>Przerwy</th><th>Czas pracy</th><th>Nadgodziny</th></tr>
                </thead>
                <tbody>
                  {podsumowanie.dni.map((d) => (
                    <tr key={d.data}>
                      <td>{dzien(d.data)}</td>
                      <td>{d.sesje.map((s) => `${godzina(s.rozpoczecie)}–${godzina(s.zakonczenie)}`).join(', ')}</td>
                      <td>{czasTrwania(d.sesje.reduce((m, s) => m + minutyPrzerw(s.przerwy), 0))}</td>
                      <td>{czasTrwania(d.czasPracyMinut)}</td>
                      <td className={d.nadgodzinyMinut > 0 ? 'nadgodziny' : ''}>{czasTrwania(d.nadgodzinyMinut)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </>
      )}
    </section>
  )
}
