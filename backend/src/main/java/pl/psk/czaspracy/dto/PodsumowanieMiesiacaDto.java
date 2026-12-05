package pl.psk.czaspracy.dto;

import java.time.LocalDate;
import java.util.List;

public record PodsumowanieMiesiacaDto(
        int rok,
        int miesiac,
        int normaDziennaGodzin,
        List<DzienDto> dni,
        long sumaMinut,
        long sumaNadgodzinMinut) {

    public record DzienDto(LocalDate data, long czasPracyMinut, long nadgodzinyMinut, List<SesjaDto> sesje) {
    }
}
