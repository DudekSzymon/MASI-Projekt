// Wspolna funkcja do wywolan REST API backendu z tokenem JWT (naglowek Authorization).

const KLUCZ_TOKENU = 'jwtToken'

function wczytajToken(): string | null {
  try {
    return localStorage.getItem(KLUCZ_TOKENU)
  } catch {
    return null
  }
}

let aktualnyToken: string | null = wczytajToken()

export function pobierzToken(): string | null {
  return aktualnyToken
}

export function ustawToken(token: string | null): void {
  aktualnyToken = token
  try {
    if (token) {
      localStorage.setItem(KLUCZ_TOKENU, token)
    } else {
      localStorage.removeItem(KLUCZ_TOKENU)
    }
  } catch {
    // brak dostepu do localStorage (np. tryb prywatny) - sesja dziala do odswiezenia strony
  }
}

export async function api<T>(sciezka: string, opcje: RequestInit = {}): Promise<T> {
  const naglowki: Record<string, string> = { 'Content-Type': 'application/json' }
  if (aktualnyToken !== null) {
    naglowki['Authorization'] = `Bearer ${aktualnyToken}`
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