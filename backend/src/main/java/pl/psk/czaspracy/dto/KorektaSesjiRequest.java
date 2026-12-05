package pl.psk.czaspracy.dto;

import java.time.LocalDateTime;

public record KorektaSesjiRequest(LocalDateTime rozpoczecie, LocalDateTime zakonczenie) {
}
