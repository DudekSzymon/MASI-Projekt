package pl.psk.czaspracy.dto;

import java.time.LocalDateTime;

public record NowaSesjaRequest(Long uzytkownikId, LocalDateTime rozpoczecie, LocalDateTime zakonczenie) {
}
