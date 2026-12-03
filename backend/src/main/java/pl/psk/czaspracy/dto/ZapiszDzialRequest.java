package pl.psk.czaspracy.dto;

/** Dane do utworzenia lub edycji dzialu. Pole kierownikId jest opcjonalne. */
public record ZapiszDzialRequest(String nazwa, Long kierownikId) {
}