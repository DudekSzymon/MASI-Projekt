import { createContext, useContext } from 'react'
import type { UzytkownikDto } from '../typy'

export interface KontekstUzytkownika {
  /** Aktualnie wybrany (tymczasowo zamiast logowania) uzytkownik. */
  uzytkownik: UzytkownikDto | null
  uzytkownicy: UzytkownikDto[]
  wybierz: (id: number) => void
  blad: string | null
}

export const UzytkownikContext = createContext<KontekstUzytkownika | null>(null)

export function useAktualnyUzytkownik(): KontekstUzytkownika {
  const kontekst = useContext(UzytkownikContext)
  if (!kontekst) {
    throw new Error('useAktualnyUzytkownik musi byc uzyty wewnatrz UzytkownikProvider')
  }
  return kontekst
}
