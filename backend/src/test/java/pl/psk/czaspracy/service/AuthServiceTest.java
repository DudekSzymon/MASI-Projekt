package pl.psk.czaspracy.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.psk.czaspracy.dto.LogowanieRequest;
import pl.psk.czaspracy.dto.LogowanieResponse;
import pl.psk.czaspracy.model.Rola;
import pl.psk.czaspracy.model.Uzytkownik;
import pl.psk.czaspracy.repository.UzytkownikRepository;
import pl.psk.czaspracy.security.JwtService;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private final UzytkownikRepository uzytkownicy = mock(UzytkownikRepository.class);
    private final PasswordEncoder passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
    private final Clock zegar = Clock.fixed(Instant.parse("2026-12-04T10:00:00Z"), ZoneId.of("Europe/Warsaw"));
    private final JwtService jwtService = new JwtService(
            "testowy-sekret-jwt-minimum-trzydziesci-dwa-bajty-2026", 60, zegar);
    private final AuthService serwis = new AuthService(uzytkownicy, passwordEncoder, jwtService);

    private Uzytkownik pracownik;

    @BeforeEach
    void przygotuj() {
        pracownik = new Uzytkownik(
                "Paweł", "Pracownik", "pracownik@firma.pl", passwordEncoder.encode("tajne123"), Rola.PRACOWNIK);
        pracownik.setId(3L);
        when(uzytkownicy.findByEmailIgnoreCase("pracownik@firma.pl")).thenReturn(Optional.of(pracownik));
    }

    @Test
    void logujePoprawnieIZwracaWaznyToken() {
        LogowanieResponse wynik = serwis.zaloguj(new LogowanieRequest("PRACOWNIK@firma.pl", "tajne123"));

        assertThat(wynik.token()).isNotBlank();
        assertThat(wynik.uzytkownik().id()).isEqualTo(3L);
        assertThat(wynik.uzytkownik().rola()).isEqualTo(Rola.PRACOWNIK);

        var dane = jwtService.odczytajToken(wynik.token());
        assertThat(dane).isPresent();
        assertThat(dane.get().uzytkownikId()).isEqualTo(3L);
        assertThat(dane.get().rola()).isEqualTo(Rola.PRACOWNIK);
    }

    @Test
    void odrzucaNiepoprawneHaslo() {
        assertThatThrownBy(() -> serwis.zaloguj(new LogowanieRequest("pracownik@firma.pl", "zlehaslo")))
                .isInstanceOf(BladLogowaniaException.class);
    }

    @Test
    void odrzucaNieistniejacyEmail() {
        when(uzytkownicy.findByEmailIgnoreCase("brak@firma.pl")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> serwis.zaloguj(new LogowanieRequest("brak@firma.pl", "tajne123")))
                .isInstanceOf(BladLogowaniaException.class);
    }

    @Test
    void odrzucaZablokowaneKonto() {
        pracownik.dezaktywuj();

        assertThatThrownBy(() -> serwis.zaloguj(new LogowanieRequest("pracownik@firma.pl", "tajne123")))
                .isInstanceOf(BrakUprawnienException.class);
    }
}