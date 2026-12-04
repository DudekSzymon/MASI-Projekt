package pl.psk.czaspracy.dto;

import java.time.LocalDateTime;

/** Brakujaca sesja dodawana przez administratora (UC12). */
public record NowaSesjaRequest(Long uzytkownikId, LocalDateTime rozpoczecie, LocalDateTime zakonczenie) {
}
