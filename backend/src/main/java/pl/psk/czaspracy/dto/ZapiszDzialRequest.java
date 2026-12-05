package pl.psk.czaspracy.dto;

/** kierownikId moze byc null (dzial bez kierownika). */
public record ZapiszDzialRequest(String nazwa, Long kierownikId) {
}