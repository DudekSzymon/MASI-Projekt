package pl.psk.czaspracy.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pl.psk.czaspracy.model.Rola;
import pl.psk.czaspracy.model.Uzytkownik;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;

/** Tworzenie i sprawdzanie podpisanych tokenow JWT. */
@Service
public class JwtService {

    private final SecretKey klucz;
    private final long waznoscMinut;
    private final Clock zegar;

    public JwtService(@Value("${jwt.sekret}") String sekret,
                      @Value("${jwt.waznosc-minut:480}") long waznoscMinut,
                      Clock zegar) {
        this.klucz = Keys.hmacShaKeyFor(sekret.getBytes(StandardCharsets.UTF_8));
        this.waznoscMinut = waznoscMinut;
        this.zegar = zegar;
    }

    public String wygenerujToken(Uzytkownik uzytkownik) {
        Instant teraz = Instant.now(zegar);
        Instant wygasa = teraz.plus(waznoscMinut, ChronoUnit.MINUTES);
        return Jwts.builder()
                .subject(String.valueOf(uzytkownik.getId()))
                .claim("email", uzytkownik.getEmail())
                .claim("rola", uzytkownik.getRola().name())
                .issuedAt(Date.from(teraz))
                .expiration(Date.from(wygasa))
                .signWith(klucz)
                .compact();
    }

    public Optional<DaneTokenu> odczytajToken(String token) {
        try {
            Claims dane = Jwts.parser()
                    .verifyWith(klucz)
                    .clock(() -> Date.from(Instant.now(zegar)))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Long id = Long.valueOf(dane.getSubject());
            Rola rola = Rola.valueOf(dane.get("rola", String.class));
            return Optional.of(new DaneTokenu(id, rola));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public record DaneTokenu(Long uzytkownikId, Rola rola) {
    }
}