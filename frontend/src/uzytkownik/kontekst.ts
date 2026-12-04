import { createContext, useContext } from 'react'
import type { UzytkownikDto } from '../typy'

export interface KontekstUzytkownika {
  uzytkownik: UzytkownikDto | null
  zaloguj: (email: string, haslo: string) => Promise<UzytkownikDto>
  wyloguj: () => void
}

export const UzytkownikContext = createContext<KontekstUzytkownika | null>(null)

export function useAktualnyUzytkownik(): KontekstUzytkownika {
  const kontekst = useContext(UzytkownikContext)
  if (!kontekst) {
    throw new Error('useAktualnyUzytkownik musi byc uzyty wewnatrz UzytkownikProvider')
  }
  return kontekst
}