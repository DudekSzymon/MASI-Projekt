package pl.psk.czaspracy.dto;

import pl.psk.czaspracy.model.Rola;

/** Dane do utworzenia nowego konta uzytkownika. */
public record UtworzUzytkownikaRequest(
        String imie,
        String nazwisko,
        String email,
        String haslo,
        Rola rola,
        Integer normaDzienna,
        Long dzialId) {
}