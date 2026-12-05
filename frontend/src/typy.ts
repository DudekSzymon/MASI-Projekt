// Typy odpowiedzi REST API (odpowiadaja klasom z pakietu dto w backendzie).

export type Rola = 'PRACOWNIK' | 'KIEROWNIK' | 'ADMINISTRATOR'
export type StanPracy = 'POZA_PRACA' | 'W_PRACY' | 'PRZERWA'

export interface StatusSerwera {
  aplikacja: string
  status: string
  czasSerwera: string
}

export interface UzytkownikDto {
  id: number
  imie: string
  nazwisko: string
  email: string
  rola: Rola
  aktywny: boolean
  normaDzienna: number
  dzialId: number | null
  dzialNazwa: string | null
}

export interface LogowanieResponse {
  token: string
  uzytkownik: UzytkownikDto
}

export interface PrzerwaDto {
  rozpoczecie: string
  zakonczenie: string | null
}

export interface SesjaDto {
  id: number
  rozpoczecie: string
  zakonczenie: string | null
  czasPracyMinut: number
  przerwy: PrzerwaDto[]
}

export interface StatusPracyDto {
  stan: StanPracy
  sesja: SesjaDto | null
}

export interface DzienDto {
  data: string
  czasPracyMinut: number
  nadgodzinyMinut: number
  sesje: SesjaDto[]
}

export interface PodsumowanieMiesiacaDto {
  rok: number
  miesiac: number
  normaDziennaGodzin: number
  dni: DzienDto[]
  sumaMinut: number
  sumaNadgodzinMinut: number
}

export interface PracownikCzasDto {
  id: number
  imie: string
  nazwisko: string
  stan: StanPracy
  sumaMinut: number
  sumaNadgodzinMinut: number
}

export interface CzasPracyDzialuDto {
  dzialId: number
  dzialNazwa: string
  rok: number
  miesiac: number
  pracownicy: PracownikCzasDto[]
}

export interface DzialDto {
  id: number
  nazwa: string
  kierownikId: number | null
  kierownikImieNazwisko: string | null
}
