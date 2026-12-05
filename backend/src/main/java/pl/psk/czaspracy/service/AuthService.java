package pl.psk.czaspracy.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.psk.czaspracy.dto.LogowanieRequest;
import pl.psk.czaspracy.dto.LogowanieResponse;
import pl.psk.czaspracy.dto.UzytkownikDto;
import pl.psk.czaspracy.model.Uzytkownik;
import pl.psk.czaspracy.repository.UzytkownikRepository;
import pl.psk.czaspracy.security.JwtService;

import java.util.Locale;

/** Logowanie uzytkownikow i wydawanie tokenow JWT (UC01). */
@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UzytkownikRepository uzytkownicy;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UzytkownikRepository uzytkownicy, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.uzytkownicy = uzytkownicy;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LogowanieResponse zaloguj(LogowanieRequest dane) {
        if (dane == null || dane.email() == null || dane.email().isBlank()
                || dane.haslo() == null || dane.haslo().isBlank()) {
            throw new BladLogowaniaException("Podaj adres e-mail i hasło.");
        }

        String email = dane.email().trim().toLowerCase(Locale.ROOT);
        Uzytkownik uzytkownik = uzytkownicy.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BladLogowaniaException("Nieprawidłowy adres e-mail lub hasło."));

        if (!passwordEncoder.matches(dane.haslo(), uzytkownik.getHasloHash())) {
            throw new BladLogowaniaException("Nieprawidłowy adres e-mail lub hasło.");
        }

        if (!uzytkownik.isAktywny()) {
            throw new BrakUprawnienException("Konto jest zablokowane.");
        }

        String token = jwtService.wygenerujToken(uzytkownik);
        return new LogowanieResponse(token, UzytkownikDto.z(uzytkownik));
    }
}