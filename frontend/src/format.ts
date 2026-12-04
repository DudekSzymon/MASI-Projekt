// Formatowanie czasu i dat do wyswietlenia (strefa przegladarki, jezyk polski).

/** 455 -> "7 h 35 min" */
export function czasTrwania(minuty: number): string {
  const h = Math.floor(minuty / 60)
  const m = minuty % 60
  if (h === 0) return `${m} min`
  return `${h} h ${String(m).padStart(2, '0')} min`
}

/** "2026-12-04T08:05:00" -> "08:05" */
export function godzina(dataCzas: string | null): string {
  if (!dataCzas) return '…'
  return new Date(dataCzas).toLocaleTimeString('pl-PL', { hour: '2-digit', minute: '2-digit' })
}

/** "2026-12-04" -> "pt., 4 gru" */
export function dzien(data: string): string {
  return new Date(`${data}T12:00:00`).toLocaleDateString('pl-PL', {
    weekday: 'short', day: 'numeric', month: 'short',
  })
}

/** rok i miesiac -> "grudzień 2026" */
export function nazwaMiesiaca(rok: number, miesiac: number): string {
  return new Date(rok, miesiac - 1, 1).toLocaleDateString('pl-PL', { month: 'long', year: 'numeric' })
}

/** Laczny czas przerw w minutach (trwajaca przerwa liczona do teraz). */
export function minutyPrzerw(przerwy: { rozpoczecie: string; zakonczenie: string | null }[]): number {
  return przerwy.reduce((suma, p) => {
    const koniec = p.zakonczenie ? new Date(p.zakonczenie) : new Date()
    return suma + Math.max(0, Math.round((koniec.getTime() - new Date(p.rozpoczecie).getTime()) / 60000))
  }, 0)
}
