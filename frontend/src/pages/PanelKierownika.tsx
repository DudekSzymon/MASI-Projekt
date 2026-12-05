import { useCallback, useEffect, useState } from 'react'
import { api } from '../api'
import { czasTrwania, dzien, godzina, minutyPrzerw, nazwaMiesiaca } from '../format'
import type { CzasPracyDzialuDto, PodsumowanieMiesiacaDto, PracownikCzasDto } from '../typy'

const OPIS_STANU = {
  POZA_PRACA: 'Poza pracą',
  W_PRACY: 'W pracy',
  PRZERWA: 'Przerwa',
} as const

/** Panel kierownika: podglad czasu pracy pracownikow dzialu i szczegolow miesiaca (UC07). */
export default function PanelKierownika() {
  const dzis = new Date()
  const [okres, setOkres] = useState({ rok: dzis.getFullYear(), miesiac: dzis.getMonth() + 1 })
  const [dzialy, setDzialy] = useState<CzasPracyDzialuDto[]>([])
  const [wybrany, setWybrany] = useState<PracownikCzasDto | null>(null)
  const [szczegoly, setSzczegoly] = useState<PodsumowanieMiesiacaDto | null>(null)
  const [ladowanie, setLadowanie] = useState(false)
  const [ladowanieSzczegolow, setLadowanieSzczegolow] = useState(false)
  const [blad, setBlad] = useState<string | null>(null)

  const odswiezDzialy = useCallback(async () => {
    setLadowanie(true)
    setBlad(null)
    try {
      const dane = await api<CzasPracyDzialuDto[]>(
        `/kierownik/czas-pracy?rok=${okres.rok}&miesiac=${okres.miesiac}`,
      )
      setDzialy(dane)
    } catch (e) {
      setBlad((e as Error).message)
    } finally {
      setLadowanie(false)
    }
  }, [okres])

  const pobierzSzczegoly = useCallback(async (pracownikId: number) => {
    setLadowanieSzczegolow(true)
    setBlad(null)
    try {
      const dane = await api<PodsumowanieMiesiacaDto>(
        `/kierownik/pracownicy/${pracownikId}/czas-pracy?rok=${okres.rok}&miesiac=${okres.miesiac}`,
      )
      setSzczegoly(dane)
    } catch (e) {
      setBlad((e as Error).message)
      setSzczegoly(null)
    } finally {
      setLadowanieSzczegolow(false)
    }
  }, [okres])

  useEffect(() => {
    odswiezDzialy()
  }, [odswiezDzialy])

  useEffect(() => {
    if (wybrany) {
      pobierzSzczegoly(wybrany.id)
    } else {
      setSzczegoly(null)
    }
  }, [wybrany, pobierzSzczegoly])

  function zmienMiesiac(o: number) {
    setOkres(({ rok, miesiac }) => {
      const d = new Date(rok, miesiac - 1 + o, 1)
      return { rok: d.getFullYear(), miesiac: d.getMonth() + 1 }
    })
  }

  function wybierzPracownika(pracownik: PracownikCzasDto) {
    setWybrany((aktualny) => (aktualny?.id === pracownik.id ? null : pracownik))
  }

  return (
    <section>
      <h1>Panel kierownika</h1>

      <div className="naglowek-sekcji">
        <h2>{nazwaMiesiaca(okres.rok, okres.miesiac)}</h2>
        <div className="nawigacja-miesiaca">
          <button type="button" onClick={() => zmienMiesiac(-1)} aria-label="Poprzedni miesiąc">‹</button>
          <button type="button" onClick={() => zmienMiesiac(1)} aria-label="Następny miesiąc">›</button>
        </div>
      </div>

      {blad && <p className="blad" role="alert">{blad}</p>}

      {ladowanie && dzialy.length === 0 ? (
        <p className="pusto">Wczytywanie danych działu…</p>
      ) : dzialy.length === 0 ? (
        <p className="pusto">Nie masz przypisanych żadnych działów.</p>
      ) : (
        dzialy.map((dzial) => (
          <div key={dzial.dzialId} className="szczegoly-sekcja">
            <div className="naglowek-sekcji">
              <h2>Dział: {dzial.dzialNazwa}</h2>
            </div>

            {dzial.pracownicy.length === 0 ? (
              <p className="pusto">Brak pracowników w tym dziale.</p>
            ) : (
              <div className="tabela-przewijana">
                <table className="tabela">
                  <thead>
                    <tr>
                      <th>Pracownik</th>
                      <th>Stan</th>
                      <th>Przepracowano</th>
                      <th>Nadgodziny</th>
                    </tr>
                  </thead>
                  <tbody>
                    {dzial.pracownicy.map((p) => (
                      <tr
                        key={p.id}
                        className={`wiersz-klikalny ${wybrany?.id === p.id ? 'wiersz-wybrany' : ''}`}
                        onClick={() => wybierzPracownika(p)}
                      >
                        <td>{p.imie} {p.nazwisko}</td>
                        <td>
                          <span className={`znacznik znacznik-${p.stan.toLowerCase()}`}>
                            {OPIS_STANU[p.stan]}
                          </span>
                        </td>
                        <td>{czasTrwania(p.sumaMinut)}</td>
                        <td className={p.sumaNadgodzinMinut > 0 ? 'nadgodziny' : ''}>
                          {czasTrwania(p.sumaNadgodzinMinut)}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        ))
      )}

      {wybrany && (
        <div className="szczegoly-sekcja">
          <div className="naglowek-sekcji">
            <h2>Szczegóły: {wybrany.imie} {wybrany.nazwisko}</h2>
            <button type="button" className="przycisk-maly" onClick={() => setWybrany(null)}>
              Zamknij szczegóły
            </button>
          </div>

          {ladowanieSzczegolow ? (
            <p className="pusto">Wczytywanie dni pracy…</p>
          ) : szczegoly ? (
            <>
              <div className="podsumowanie">
                <div className="karta"><span>Przepracowano</span><strong>{czasTrwania(szczegoly.sumaMinut)}</strong></div>
                <div className="karta"><span>Nadgodziny</span><strong>{czasTrwania(szczegoly.sumaNadgodzinMinut)}</strong></div>
                <div className="karta"><span>Norma dzienna</span><strong>{szczegoly.normaDziennaGodzin} h</strong></div>
              </div>

              {szczegoly.dni.length === 0 ? (
                <p className="pusto">Brak wpisów w tym miesiącu.</p>
              ) : (
                <div className="tabela-przewijana">
                  <table className="tabela">
                    <thead>
                      <tr><th>Dzień</th><th>Godziny pracy</th><th>Przerwy</th><th>Czas pracy</th><th>Nadgodziny</th></tr>
                    </thead>
                    <tbody>
                      {szczegoly.dni.map((d) => (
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
          ) : null}
        </div>
      )}
    </section>
  )
}
