package pl.psk.czaspracy.dto;

/** Dane logowania uzytkownika (UC01). */
public record LogowanieRequest(String email, String haslo) {
}