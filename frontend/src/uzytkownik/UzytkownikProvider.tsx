import { useEffect, useMemo, useState, type ReactNode } from 'react'
import { api, ustawAktualnegoUzytkownika, zapamietanyUzytkownik } from '../api'
import type { UzytkownikDto } from '../typy'
import { UzytkownikContext } from './kontekst'

/**
 * TYMCZASOWO zamiast logowania: lista kont z /api/uzytkownicy i wybor, kim jestesmy.
 * Po dodaniu logowania JWT ten komponent bedzie trzymal dane zalogowanego uzytkownika z tokenu.
 */
export default function UzytkownikProvider({ children }: { children: ReactNode }) {
  const [uzytkownicy, setUzytkownicy] = useState<UzytkownikDto[]>([])
  const [wybraneId, setWybraneId] = useState<number | null>(zapamietanyUzytkownik())
  const [blad, setBlad] = useState<string | null>(null)

  useEffect(() => {
    api<UzytkownikDto[]>('/uzytkownicy')
      .then((lista) => {
        const aktywni = lista.filter((u) => u.aktywny)
        setUzytkownicy(aktywni)
        setWybraneId((obecne) => {
          if (obecne !== null && aktywni.some((u) => u.id === obecne)) return obecne
          const domyslny = aktywni.find((u) => u.rola === 'PRACOWNIK') ?? aktywni[0]
          if (domyslny) ustawAktualnegoUzytkownika(domyslny.id)
          return domyslny?.id ?? null
        })
      })
      .catch((e: Error) => setBlad(e.message))
  }, [])

  const wartosc = useMemo(() => ({
    uzytkownik: uzytkownicy.find((u) => u.id === wybraneId) ?? null,
    uzytkownicy,
    wybierz: (id: number) => {
      ustawAktualnegoUzytkownika(id)
      setWybraneId(id)
    },
    blad,
  }), [uzytkownicy, wybraneId, blad])

  return <UzytkownikContext.Provider value={wartosc}>{children}</UzytkownikContext.Provider>
}
