package pl.psk.czaspracy.dto;

import pl.psk.czaspracy.dto.StatusPracyDto.StanPracy;

import java.util.List;

/** Czas pracy pracownikow jednego dzialu w wybranym miesiacu (UC07). */
public record CzasPracyDzialuDto(
        Long dzialId,
        String dzialNazwa,
        int rok,
        int miesiac,
        List<PracownikCzasDto> pracownicy) {

    public record PracownikCzasDto(
            Long id,
            String imie,
            String nazwisko,
            StanPracy stan,
            long sumaMinut,
            long sumaNadgodzinMinut) {
    }
}
