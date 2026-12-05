package pl.psk.czaspracy.dto;

import pl.psk.czaspracy.dto.StatusPracyDto.StanPracy;

import java.util.List;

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
