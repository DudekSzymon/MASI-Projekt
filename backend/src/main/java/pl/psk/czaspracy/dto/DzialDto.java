package pl.psk.czaspracy.dto;

import pl.psk.czaspracy.model.Dzial;
import pl.psk.czaspracy.model.Uzytkownik;

/** Dane dzialu zwracane przez API. */
public record DzialDto(
        Long id,
        String nazwa,
        Long kierownikId,
        String kierownikImieNazwisko) {

    public static DzialDto z(Dzial dzial) {
        Uzytkownik k = dzial.getKierownik();
        return new DzialDto(
                dzial.getId(),
                dzial.getNazwa(),
                k != null ? k.getId() : null,
                k != null ? k.getImie() + " " + k.getNazwisko() : null);
    }
}