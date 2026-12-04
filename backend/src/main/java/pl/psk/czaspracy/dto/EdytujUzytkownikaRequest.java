package pl.psk.czaspracy.dto;

import pl.psk.czaspracy.model.Rola;

/** Dane do edycji konta uzytkownika, jego roli, normy dziennej i dzialu. */
public record EdytujUzytkownikaRequest(
        String imie,
        String nazwisko,
        String email,
        Rola rola,
        Integer normaDzienna,
        Long dzialId) {
}