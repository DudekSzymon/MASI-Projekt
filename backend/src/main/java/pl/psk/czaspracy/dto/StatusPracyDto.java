package pl.psk.czaspracy.dto;

public record StatusPracyDto(StanPracy stan, SesjaDto sesja) {

    public enum StanPracy {
        POZA_PRACA,
        W_PRACY,
        PRZERWA
    }
}
