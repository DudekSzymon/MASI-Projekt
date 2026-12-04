package pl.psk.czaspracy.dto;

import java.time.LocalDateTime;

/** Nowe godziny poprawianej sesji (UC12). */
public record KorektaSesjiRequest(LocalDateTime rozpoczecie, LocalDateTime zakonczenie) {
}
