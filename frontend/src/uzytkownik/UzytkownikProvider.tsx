import { useCallback, useMemo, useState, type ReactNode } from 'react'
import { api, pobierzToken, ustawToken } from '../api'
import type { LogowanieResponse, UzytkownikDto } from '../typy'
import { UzytkownikContext } from './kontekst'

const KLUCZ_UZYTKOWNIKA = 'zalogowanyUzytkownik'

function wczytajUzytkownika(): UzytkownikDto | null {
  if (!pobierzToken()) return null
  try {
    const zapisany = localStorage.getItem(KLUCZ_UZYTKOWNIKA)
    return zapisany ? (JSON.parse(zapisany) as UzytkownikDto) : null
  } catch {
    return null
  }
}

/** Przechowuje dane zalogowanego uzytkownika oraz obsluguje logowanie i wylogowanie (JWT). */
export default function UzytkownikProvider({ children }: { children: ReactNode }) {
  const [uzytkownik, setUzytkownik] = useState<UzytkownikDto | null>(wczytajUzytkownika)

  const zaloguj = useCallback(async (email: string, haslo: string): Promise<UzytkownikDto> => {
    const odpowiedz = await api<LogowanieResponse>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, haslo }),
    })
    ustawToken(odpowiedz.token)
    try {
      localStorage.setItem(KLUCZ_UZYTKOWNIKA, JSON.stringify(odpowiedz.uzytkownik))
    } catch {
      // brak dostepu do localStorage - sesja dziala do odswiezenia strony
    }
    setUzytkownik(odpowiedz.uzytkownik)
    return odpowiedz.uzytkownik
  }, [])

  const wyloguj = useCallback(() => {
    ustawToken(null)
    try {
      localStorage.removeItem(KLUCZ_UZYTKOWNIKA)
    } catch {
      // brak dostepu do localStorage
    }
    setUzytkownik(null)
  }, [])

  const wartosc = useMemo(() => ({
    uzytkownik,
    zaloguj,
    wyloguj,
  }), [uzytkownik, zaloguj, wyloguj])

  return <UzytkownikContext.Provider value={wartosc}>{children}</UzytkownikContext.Provider>
}