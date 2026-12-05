package pl.psk.czaspracy.dto;

/** Odpowiedz po poprawnym logowaniu: token JWT i dane zalogowanego uzytkownika. */
public record LogowanieResponse(String token, UzytkownikDto uzytkownik) {
}