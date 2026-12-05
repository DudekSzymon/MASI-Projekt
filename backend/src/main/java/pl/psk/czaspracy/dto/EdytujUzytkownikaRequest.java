package pl.psk.czaspracy.dto;

import pl.psk.czaspracy.model.Rola;

public record EdytujUzytkownikaRequest(
        String imie,
        String nazwisko,
        String email,
        Rola rola,
        Integer normaDzienna,
        Long dzialId) {
}