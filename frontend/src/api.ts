// Wspolna funkcja do wywolan REST API backendu.
// TYMCZASOWO: id wybranego uzytkownika idzie w naglowku X-Uzytkownik-Id.
// Po dodaniu logowania w tym miejscu trzeba dolaczac token JWT (naglowek Authorization).

const KLUCZ_UZYTKOWNIKA = 'uzytkownikId'

export function zapamietajUzytkownika(id: number): void {
  try {
    localStorage.setItem(KLUCZ_UZYTKOWNIKA, String(id))
  } catch {
    // brak dostepu do localStorage (np. tryb prywatny) - wybor dziala do odswiezenia strony
  }
}

export function zapamietanyUzytkownik(): number | null {
  try {
    const wartosc = localStorage.getItem(KLUCZ_UZYTKOWNIKA)
    return wartosc ? Number(wartosc) : null
  } catch {
    return null
  }
}

let aktualneId: number | null = zapamietanyUzytkownik()

export function ustawAktualnegoUzytkownika(id: number): void {
  aktualneId = id
  zapamietajUzytkownika(id)
}

export async function api<T>(sciezka: string, opcje: RequestInit = {}): Promise<T> {
  const naglowki: Record<string, string> = { 'Content-Type': 'application/json' }
  if (aktualneId !== null) {
    naglowki['X-Uzytkownik-Id'] = String(aktualneId)
  }
  const odpowiedz = await fetch(`/api${sciezka}`, {
    ...opcje,
    headers: { ...naglowki, ...(opcje.headers as Record<string, string> | undefined) },
  })
  if (!odpowiedz.ok) {
    let komunikat = `Błąd serwera (${odpowiedz.status})`
    try {
      const tresc = await odpowiedz.json()
      if (tresc?.blad) komunikat = tresc.blad
    } catch {
      // odpowiedz bez JSON - zostaje komunikat ogolny
    }
    throw new Error(komunikat)
  }
  if (odpowiedz.status === 204) {
    return undefined as T
  }
  return odpowiedz.json() as Promise<T>
}
