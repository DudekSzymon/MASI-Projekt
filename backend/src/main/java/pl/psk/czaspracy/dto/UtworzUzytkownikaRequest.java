package pl.psk.czaspracy.dto;

import pl.psk.czaspracy.model.Rola;

public record UtworzUzytkownikaRequest(
        String imie,
        String nazwisko,
        String email,
        String haslo,
        Rola rola,
        Integer normaDzienna,
        Long dzialId) {
}