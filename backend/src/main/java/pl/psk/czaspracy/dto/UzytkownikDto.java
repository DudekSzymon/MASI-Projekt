package pl.psk.czaspracy.dto;

import pl.psk.czaspracy.model.Dzial;
import pl.psk.czaspracy.model.Rola;
import pl.psk.czaspracy.model.Uzytkownik;

/** Dane uzytkownika zwracane przez API (bez skrotu hasla). */
public record UzytkownikDto(
        Long id,
        String imie,
        String nazwisko,
        String email,
        Rola rola,
        boolean aktywny,
        int normaDzienna,
        Long dzialId,
        String dzialNazwa) {

    public static UzytkownikDto z(Uzytkownik u) {
        Dzial dzial = u.getDzial();
        return new UzytkownikDto(
                u.getId(),
                u.getImie(),
                u.getNazwisko(),
                u.getEmail(),
                u.getRola(),
                u.isAktywny(),
                u.getNormaDzienna(),
                dzial != null ? dzial.getId() : null,
                dzial != null ? dzial.getNazwa() : null);
    }
}