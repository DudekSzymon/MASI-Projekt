import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { api } from '../api'
import { czasTrwania, dzien, godzina, minutyPrzerw, nazwaMiesiaca } from '../format'
import type { DzialDto, PodsumowanieMiesiacaDto, Rola, SesjaDto, UzytkownikDto } from '../typy'

type Zakladka = 'konta' | 'dzialy' | 'korekty'

const NAZWY_ROL: Record<Rola, string> = {
  PRACOWNIK: 'Pracownik',
  KIEROWNIK: 'Kierownik',
  ADMINISTRATOR: 'Administrator',
}

/** "2026-12-03T08:00:00" -> "2026-12-03T08:00" dla pola datetime-local */
function doInputDatetime(iso: string | null): string {
  if (!iso) return ''
  return iso.slice(0, 16)
}

/** "2026-12-03T08:00" -> "2026-12-03T08:00:00" dla backendu (LocalDateTime) */
function doIsoSekundy(wartosc: string): string {
  return wartosc.length === 16 ? `${wartosc}:00` : wartosc
}

/** Panel administratora: zarzadzanie kontami (UC10), dzialami (UC11) i korektami wpisow (UC12). */
export default function PanelAdministratora() {
  const [zakladka, setZakladka] = useState<Zakladka>('konta')
  const [uzytkownicy, setUzytkownicy] = useState<UzytkownikDto[]>([])
  const [dzialy, setDzialy] = useState<DzialDto[]>([])
  const [blad, setBlad] = useState<string | null>(null)
  const [komunikat, setKomunikat] = useState<string | null>(null)
  const [wTrakcie, setWTrakcie] = useState(false)

  // --- Stan zakladki Konta (UC10) ---
  const [edytowanyUzytkownikId, setEdytowanyUzytkownikId] = useState<number | null>(null)
  const [imie, setImie] = useState('')
  const [nazwisko, setNazwisko] = useState('')
  const [email, setEmail] = useState('')
  const [haslo, setHaslo] = useState('')
  const [rola, setRola] = useState<Rola>('PRACOWNIK')
  const [normaDzienna, setNormaDzienna] = useState('8')
  const [dzialId, setDzialId] = useState('')

  // --- Stan zakladki Dzialy (UC11) ---
  const [edytowanyDzialId, setEdytowanyDzialId] = useState<number | null>(null)
  const [nazwaDzialu, setNazwaDzialu] = useState('')
  const [kierownikId, setKierownikId] = useState('')
  const [przypiszDzialId, setPrzypiszDzialId] = useState('')
  const [przypiszUzytkownikId, setPrzypiszUzytkownikId] = useState('')

  // --- Stan zakladki Poprawa wpisow (UC12) ---
  const dzis = new Date()
  const [okres, setOkres] = useState({ rok: dzis.getFullYear(), miesiac: dzis.getMonth() + 1 })
  const [wybranyPracownikId, setWybranyPracownikId] = useState('')
  const [podsumowanie, setPodsumowanie] = useState<PodsumowanieMiesiacaDto | null>(null)
  const [noweRozpoczecie, setNoweRozpoczecie] = useState('')
  const [noweZakonczenie, setNoweZakonczenie] = useState('')
  const [edytowanaSesja, setEdytowanaSesja] = useState<SesjaDto | null>(null)
  const [edycjaRozpoczecie, setEdycjaRozpoczecie] = useState('')
  const [edycjaZakonczenie, setEdycjaZakonczenie] = useState('')

  const odswiezPodstawowe = useCallback(async () => {
    try {
      const [u, d] = await Promise.all([
        api<UzytkownikDto[]>('/uzytkownicy'),
        api<DzialDto[]>('/dzialy'),
      ])
      setUzytkownicy(u)
      setDzialy(d)
    } catch (e) {
      setBlad((e as Error).message)
    }
  }, [])

  const odswiezSesje = useCallback(async () => {
    if (!wybranyPracownikId) {
      setPodsumowanie(null)
      return
    }
    try {
      const dane = await api<PodsumowanieMiesiacaDto>(
        `/admin/uzytkownicy/${wybranyPracownikId}/sesje?rok=${okres.rok}&miesiac=${okres.miesiac}`,
      )
      setPodsumowanie(dane)
    } catch (e) {
      setBlad((e as Error).message)
      setPodsumowanie(null)
    }
  }, [wybranyPracownikId, okres])

  useEffect(() => {
    odswiezPodstawowe()
  }, [odswiezPodstawowe])

  useEffect(() => {
    if (zakladka === 'korekty') {
      odswiezSesje()
    }
  }, [zakladka, odswiezSesje])

  function zmienZakladke(nowa: Zakladka) {
    setZakladka(nowa)
    setBlad(null)
    setKomunikat(null)
  }

  // --- Obsluga kont (UC10) ---
  function wyczyscFormularzKonta() {
    setEdytowanyUzytkownikId(null)
    setImie('')
    setNazwisko('')
    setEmail('')
    setHaslo('')
    setRola('PRACOWNIK')
    setNormaDzienna('8')
    setDzialId('')
  }

  function rozpocznijEdycjeKonta(u: UzytkownikDto) {
    setBlad(null)
    setKomunikat(null)
    setEdytowanyUzytkownikId(u.id)
    setImie(u.imie)
    setNazwisko(u.nazwisko)
    setEmail(u.email)
    setHaslo('')
    setRola(u.rola)
    setNormaDzienna(String(u.normaDzienna))
    setDzialId(u.dzialId ? String(u.dzialId) : '')
  }

  async function zapiszKonto(e: FormEvent) {
    e.preventDefault()
    setWTrakcie(true)
    setBlad(null)
    setKomunikat(null)
    try {
      const wspolne = {
        imie: imie.trim(),
        nazwisko: nazwisko.trim(),
        email: email.trim(),
        rola,
        normaDzienna: Number(normaDzienna),
        dzialId: dzialId ? Number(dzialId) : null,
      }
      if (edytowanyUzytkownikId !== null) {
        await api<UzytkownikDto>(`/uzytkownicy/${edytowanyUzytkownikId}`, {
          method: 'PUT',
          body: JSON.stringify(wspolne),
        })
        setKomunikat('Zapisano zmiany konta.')
      } else {
        await api<UzytkownikDto>('/uzytkownicy', {
          method: 'POST',
          body: JSON.stringify({ ...wspolne, haslo }),
        })
        setKomunikat('Utworzono nowe konto użytkownika.')
      }
      wyczyscFormularzKonta()
      await odswiezPodstawowe()
    } catch (err) {
      setBlad((err as Error).message)
    } finally {
      setWTrakcie(false)
    }
  }

  async function przelaczBlokadeKonta(u: UzytkownikDto) {
    setWTrakcie(true)
    setBlad(null)
    setKomunikat(null)
    try {
      const akcja = u.aktywny ? 'zablokuj' : 'odblokuj'
      await api<UzytkownikDto>(`/uzytkownicy/${u.id}/${akcja}`, { method: 'POST' })
      setKomunikat(u.aktywny ? `Zablokowano konto ${u.email}.` : `Odblokowano konto ${u.email}.`)
      await odswiezPodstawowe()
    } catch (err) {
      setBlad((err as Error).message)
    } finally {
      setWTrakcie(false)
    }
  }

  // --- Obsluga dzialow (UC11) ---
  function wyczyscFormularzDzialu() {
    setEdytowanyDzialId(null)
    setNazwaDzialu('')
    setKierownikId('')
  }

  function rozpocznijEdycjeDzialu(d: DzialDto) {
    setBlad(null)
    setKomunikat(null)
    setEdytowanyDzialId(d.id)
    setNazwaDzialu(d.nazwa)
    setKierownikId(d.kierownikId ? String(d.kierownikId) : '')
  }

  async function zapiszDzial(e: FormEvent) {
    e.preventDefault()
    setWTrakcie(true)
    setBlad(null)
    setKomunikat(null)
    try {
      const dane = {
        nazwa: nazwaDzialu.trim(),
        kierownikId: kierownikId ? Number(kierownikId) : null,
      }
      if (edytowanyDzialId !== null) {
        await api<DzialDto>(`/dzialy/${edytowanyDzialId}`, {
          method: 'PUT',
          body: JSON.stringify(dane),
        })
        setKomunikat('Zapisano zmiany działu.')
      } else {
        await api<DzialDto>('/dzialy', {
          method: 'POST',
          body: JSON.stringify(dane),
        })
        setKomunikat('Utworzono nowy dział.')
      }
      wyczyscFormularzDzialu()
      await odswiezPodstawowe()
    } catch (err) {
      setBlad((err as Error).message)
    } finally {
      setWTrakcie(false)
    }
  }

  async function przypiszPracownikaDoDzialu(e: FormEvent) {
    e.preventDefault()
    if (!przypiszDzialId || !przypiszUzytkownikId) return
    setWTrakcie(true)
    setBlad(null)
    setKomunikat(null)
    try {
      await api<void>(`/dzialy/${przypiszDzialId}/pracownicy/${przypiszUzytkownikId}`, {
        method: 'PUT',
      })
      setKomunikat('Przypisano pracownika do działu.')
      setPrzypiszDzialId('')
      setPrzypiszUzytkownikId('')
      await odswiezPodstawowe()
    } catch (err) {
      setBlad((err as Error).message)
    } finally {
      setWTrakcie(false)
    }
  }

  // --- Obsluga korekt wpisow (UC12) ---
  function zmienMiesiac(o: number) {
    setOkres(({ rok, miesiac }) => {
      const d = new Date(rok, miesiac - 1 + o, 1)
      return { rok: d.getFullYear(), miesiac: d.getMonth() + 1 }
    })
    setEdytowanaSesja(null)
  }

  async function dodajBrakujacyWpis(e: FormEvent) {
    e.preventDefault()
    if (!wybranyPracownikId) return
    setWTrakcie(true)
    setBlad(null)
    setKomunikat(null)
    try {
      await api<SesjaDto>('/admin/sesje', {
        method: 'POST',
        body: JSON.stringify({
          uzytkownikId: Number(wybranyPracownikId),
          rozpoczecie: doIsoSekundy(noweRozpoczecie),
          zakonczenie: doIsoSekundy(noweZakonczenie),
        }),
      })
      setKomunikat('Dodano brakujący wpis czasu pracy.')
      setNoweRozpoczecie('')
      setNoweZakonczenie('')
      await odswiezSesje()
    } catch (err) {
      setBlad((err as Error).message)
    } finally {
      setWTrakcie(false)
    }
  }

  function rozpocznijPopraweSesji(s: SesjaDto) {
    setBlad(null)
    setKomunikat(null)
    setEdytowanaSesja(s)
    setEdycjaRozpoczecie(doInputDatetime(s.rozpoczecie))
    setEdycjaZakonczenie(doInputDatetime(s.zakonczenie))
  }

  async function zapiszPopraweSesji(e: FormEvent) {
    e.preventDefault()
    if (!edytowanaSesja) return
    setWTrakcie(true)
    setBlad(null)
    setKomunikat(null)
    try {
      await api<SesjaDto>(`/admin/sesje/${edytowanaSesja.id}`, {
        method: 'PUT',
        body: JSON.stringify({
          rozpoczecie: doIsoSekundy(edycjaRozpoczecie),
          zakonczenie: doIsoSekundy(edycjaZakonczenie),
        }),
      })
      setKomunikat('Poprawiono godziny wpisu.')
      setEdytowanaSesja(null)
      await odswiezSesje()
    } catch (err) {
      setBlad((err as Error).message)
    } finally {
      setWTrakcie(false)
    }
  }

  const sesjeMiesiaca = podsumowanie
    ? podsumowanie.dni.flatMap((d) => d.sesje.map((s) => ({ data: d.data, sesja: s })))
    : []

  return (
    <section>
      <h1>Panel administratora</h1>

      <div className="zakladki" role="tablist">
        <button
          type="button"
          role="tab"
          aria-selected={zakladka === 'konta'}
          className={`zakladka ${zakladka === 'konta' ? 'aktywna' : ''}`}
          onClick={() => zmienZakladke('konta')}
        >
          Konta użytkowników
        </button>
        <button
          type="button"
          role="tab"
          aria-selected={zakladka === 'dzialy'}
          className={`zakladka ${zakladka === 'dzialy' ? 'aktywna' : ''}`}
          onClick={() => zmienZakladke('dzialy')}
        >
          Działy
        </button>
        <button
          type="button"
          role="tab"
          aria-selected={zakladka === 'korekty'}
          className={`zakladka ${zakladka === 'korekty' ? 'aktywna' : ''}`}
          onClick={() => zmienZakladke('korekty')}
        >
          Poprawa wpisów
        </button>
      </div>

      {blad && <p className="blad" role="alert">{blad}</p>}
      {komunikat && <p className="komunikat-sukces" role="status">{komunikat}</p>}

      {zakladka === 'konta' && (
        <div>
          <form className="karta formularz-karta" onSubmit={zapiszKonto}>
            <h3>{edytowanyUzytkownikId !== null ? 'Edytuj konto' : 'Nowe konto użytkownika'}</h3>
            <div className="formularz-siatka">
              <label className="pole">
                Imię
                <input type="text" value={imie} onChange={(e) => setImie(e.target.value)} required />
              </label>
              <label className="pole">
                Nazwisko
                <input type="text" value={nazwisko} onChange={(e) => setNazwisko(e.target.value)} required />
              </label>
              <label className="pole">
                E-mail
                <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
              </label>
              {edytowanyUzytkownikId === null && (
                <label className="pole">
                  Hasło
                  <input type="password" value={haslo} onChange={(e) => setHaslo(e.target.value)} required />
                </label>
              )}
              <label className="pole">
                Rola
                <select value={rola} onChange={(e) => setRola(e.target.value as Rola)}>
                  <option value="PRACOWNIK">Pracownik</option>
                  <option value="KIEROWNIK">Kierownik</option>
                  <option value="ADMINISTRATOR">Administrator</option>
                </select>
              </label>
              <label className="pole">
                Norma dzienna (h)
                <input
                  type="number"
                  min={1}
                  max={24}
                  value={normaDzienna}
                  onChange={(e) => setNormaDzienna(e.target.value)}
                  required
                />
              </label>
              <label className="pole">
                Dział
                <select value={dzialId} onChange={(e) => setDzialId(e.target.value)}>
                  <option value="">Brak</option>
                  {dzialy.map((d) => (
                    <option key={d.id} value={d.id}>{d.nazwa}</option>
                  ))}
                </select>
              </label>
            </div>
            <div className="akcje">
              <button type="submit" className="przycisk-glowny" disabled={wTrakcie}>
                {edytowanyUzytkownikId !== null ? 'Zapisz zmiany' : 'Dodaj konto'}
              </button>
              {edytowanyUzytkownikId !== null && (
                <button type="button" className="przycisk-drugi" onClick={wyczyscFormularzKonta}>
                  Anuluj
                </button>
              )}
            </div>
          </form>

          {uzytkownicy.length === 0 ? (
            <p className="pusto">Brak użytkowników w systemie.</p>
          ) : (
            <div className="tabela-przewijana">
              <table className="tabela">
                <thead>
                  <tr>
                    <th>Imię i nazwisko</th>
                    <th>E-mail</th>
                    <th>Rola</th>
                    <th>Norma</th>
                    <th>Dział</th>
                    <th>Status</th>
                    <th>Akcje</th>
                  </tr>
                </thead>
                <tbody>
                  {uzytkownicy.map((u) => (
                    <tr key={u.id}>
                      <td>{u.imie} {u.nazwisko}</td>
                      <td>{u.email}</td>
                      <td>{NAZWY_ROL[u.rola]}</td>
                      <td>{u.normaDzienna} h</td>
                      <td>{u.dzialNazwa ?? '—'}</td>
                      <td>
                        <span className={`znacznik ${u.aktywny ? 'znacznik-aktywny' : 'znacznik-zablokowany'}`}>
                          {u.aktywny ? 'Aktywny' : 'Zablokowany'}
                        </span>
                      </td>
                      <td>
                        <div className="akcje">
                          <button type="button" className="przycisk-maly" onClick={() => rozpocznijEdycjeKonta(u)}>
                            Edytuj
                          </button>
                          <button
                            type="button"
                            className={`przycisk-maly ${u.aktywny ? 'przycisk-niebezpieczny' : 'przycisk-zielony'}`}
                            disabled={wTrakcie}
                            onClick={() => przelaczBlokadeKonta(u)}
                          >
                            {u.aktywny ? 'Zablokuj' : 'Odblokuj'}
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {zakladka === 'dzialy' && (
        <div>
          <form className="karta formularz-karta" onSubmit={zapiszDzial}>
            <h3>{edytowanyDzialId !== null ? 'Edytuj dział' : 'Nowy dział'}</h3>
            <div className="formularz-siatka">
              <label className="pole">
                Nazwa działu
                <input
                  type="text"
                  value={nazwaDzialu}
                  onChange={(e) => setNazwaDzialu(e.target.value)}
                  required
                />
              </label>
              <label className="pole">
                Kierownik
                <select value={kierownikId} onChange={(e) => setKierownikId(e.target.value)}>
                  <option value="">Brak</option>
                  {uzytkownicy.map((u) => (
                    <option key={u.id} value={u.id}>
                      {u.imie} {u.nazwisko} ({NAZWY_ROL[u.rola]})
                    </option>
                  ))}
                </select>
              </label>
            </div>
            <div className="akcje">
              <button type="submit" className="przycisk-glowny" disabled={wTrakcie}>
                {edytowanyDzialId !== null ? 'Zapisz zmiany' : 'Dodaj dział'}
              </button>
              {edytowanyDzialId !== null && (
                <button type="button" className="przycisk-drugi" onClick={wyczyscFormularzDzialu}>
                  Anuluj
                </button>
              )}
            </div>
          </form>

          <form className="karta formularz-karta" onSubmit={przypiszPracownikaDoDzialu}>
            <h3>Przypisz pracownika do działu</h3>
            <div className="formularz-siatka">
              <label className="pole">
                Dział
                <select
                  value={przypiszDzialId}
                  onChange={(e) => setPrzypiszDzialId(e.target.value)}
                  required
                >
                  <option value="">Wybierz dział…</option>
                  {dzialy.map((d) => (
                    <option key={d.id} value={d.id}>{d.nazwa}</option>
                  ))}
                </select>
              </label>
              <label className="pole">
                Pracownik
                <select
                  value={przypiszUzytkownikId}
                  onChange={(e) => setPrzypiszUzytkownikId(e.target.value)}
                  required
                >
                  <option value="">Wybierz pracownika…</option>
                  {uzytkownicy.map((u) => (
                    <option key={u.id} value={u.id}>
                      {u.imie} {u.nazwisko} {u.dzialNazwa ? `(obecnie: ${u.dzialNazwa})` : '(bez działu)'}
                    </option>
                  ))}
                </select>
              </label>
            </div>
            <button type="submit" className="przycisk-glowny" disabled={wTrakcie}>
              Przypisz
            </button>
          </form>

          {dzialy.length === 0 ? (
            <p className="pusto">Brak działów w systemie.</p>
          ) : (
            <div className="tabela-przewijana">
              <table className="tabela">
                <thead>
                  <tr>
                    <th>Nazwa</th>
                    <th>Kierownik</th>
                    <th>Akcje</th>
                  </tr>
                </thead>
                <tbody>
                  {dzialy.map((d) => (
                    <tr key={d.id}>
                      <td>{d.nazwa}</td>
                      <td>{d.kierownikImieNazwisko ?? '—'}</td>
                      <td>
                        <button type="button" className="przycisk-maly" onClick={() => rozpocznijEdycjeDzialu(d)}>
                          Edytuj
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {zakladka === 'korekty' && (
        <div>
          <div className="filtry">
            <label className="pole">
              Pracownik
              <select
                value={wybranyPracownikId}
                onChange={(e) => {
                  setWybranyPracownikId(e.target.value)
                  setEdytowanaSesja(null)
                }}
              >
                <option value="">Wybierz pracownika…</option>
                {uzytkownicy.map((u) => (
                  <option key={u.id} value={u.id}>
                    {u.imie} {u.nazwisko} ({u.email})
                  </option>
                ))}
              </select>
            </label>
          </div>

          {wybranyPracownikId && (
            <>
              <div className="naglowek-sekcji">
                <h2>{nazwaMiesiaca(okres.rok, okres.miesiac)}</h2>
                <div className="nawigacja-miesiaca">
                  <button type="button" onClick={() => zmienMiesiac(-1)} aria-label="Poprzedni miesiąc">‹</button>
                  <button type="button" onClick={() => zmienMiesiac(1)} aria-label="Następny miesiąc">›</button>
                </div>
              </div>

              <form className="karta formularz-karta" onSubmit={dodajBrakujacyWpis}>
                <h3>Dodaj brakujący wpis</h3>
                <div className="formularz-siatka">
                  <label className="pole">
                    Rozpoczęcie
                    <input
                      type="datetime-local"
                      value={noweRozpoczecie}
                      onChange={(e) => setNoweRozpoczecie(e.target.value)}
                      required
                    />
                  </label>
                  <label className="pole">
                    Zakończenie
                    <input
                      type="datetime-local"
                      value={noweZakonczenie}
                      onChange={(e) => setNoweZakonczenie(e.target.value)}
                      required
                    />
                  </label>
                </div>
                <button type="submit" className="przycisk-glowny" disabled={wTrakcie}>
                  Dodaj wpis
                </button>
              </form>

              {edytowanaSesja && (
                <form className="karta formularz-karta" onSubmit={zapiszPopraweSesji}>
                  <h3>Popraw wpis #{edytowanaSesja.id}</h3>
                  <div className="formularz-siatka">
                    <label className="pole">
                      Rozpoczęcie
                      <input
                        type="datetime-local"
                        value={edycjaRozpoczecie}
                        onChange={(e) => setEdycjaRozpoczecie(e.target.value)}
                        required
                      />
                    </label>
                    <label className="pole">
                      Zakończenie
                      <input
                        type="datetime-local"
                        value={edycjaZakonczenie}
                        onChange={(e) => setEdycjaZakonczenie(e.target.value)}
                        required
                      />
                    </label>
                  </div>
                  <div className="akcje">
                    <button type="submit" className="przycisk-glowny" disabled={wTrakcie}>
                      Zapisz korektę
                    </button>
                    <button type="button" className="przycisk-drugi" onClick={() => setEdytowanaSesja(null)}>
                      Anuluj
                    </button>
                  </div>
                </form>
              )}

              {podsumowanie && (
                <>
                  <div className="podsumowanie">
                    <div className="karta"><span>Przepracowano</span><strong>{czasTrwania(podsumowanie.sumaMinut)}</strong></div>
                    <div className="karta"><span>Nadgodziny</span><strong>{czasTrwania(podsumowanie.sumaNadgodzinMinut)}</strong></div>
                    <div className="karta"><span>Norma dzienna</span><strong>{podsumowanie.normaDziennaGodzin} h</strong></div>
                  </div>

                  {sesjeMiesiaca.length === 0 ? (
                    <p className="pusto">Brak wpisów w tym miesiącu.</p>
                  ) : (
                    <div className="tabela-przewijana">
                      <table className="tabela">
                        <thead>
                          <tr>
                            <th>Dzień</th>
                            <th>Rozpoczęcie</th>
                            <th>Zakończenie</th>
                            <th>Przerwy</th>
                            <th>Czas pracy</th>
                            <th>Akcje</th>
                          </tr>
                        </thead>
                        <tbody>
                          {sesjeMiesiaca.map(({ data, sesja }) => (
                            <tr key={sesja.id}>
                              <td>{dzien(data)}</td>
                              <td>{godzina(sesja.rozpoczecie)}</td>
                              <td>{godzina(sesja.zakonczenie)}</td>
                              <td>{czasTrwania(minutyPrzerw(sesja.przerwy))}</td>
                              <td>{czasTrwania(sesja.czasPracyMinut)}</td>
                              <td>
                                <button
                                  type="button"
                                  className="przycisk-maly"
                                  onClick={() => rozpocznijPopraweSesji(sesja)}
                                >
                                  Popraw
                                </button>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </>
              )}
            </>
          )}
        </div>
      )}
    </section>
  )
}
