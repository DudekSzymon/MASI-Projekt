package pl.psk.czaspracy.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pl.psk.czaspracy.model.Dzial;
import pl.psk.czaspracy.model.Rola;
import pl.psk.czaspracy.model.Uzytkownik;
import pl.psk.czaspracy.repository.DzialRepository;
import pl.psk.czaspracy.repository.UzytkownikRepository;

/**
 * Przykladowe konta w profilu "dev" (baza H2 tworzona od nowa przy kazdym starcie).
 * Hasla sa szyfrowane przez PasswordEncoder (BCrypt).
 */
@Component
@Profile("dev")
public class DaneTestowe implements CommandLineRunner {

    private final UzytkownikRepository uzytkownicy;
    private final DzialRepository dzialy;
    private final PasswordEncoder passwordEncoder;

    public DaneTestowe(UzytkownikRepository uzytkownicy, DzialRepository dzialy, PasswordEncoder passwordEncoder) {
        this.uzytkownicy = uzytkownicy;
        this.dzialy = dzialy;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (uzytkownicy.count() > 0) {
            return;
        }
        uzytkownicy.save(new Uzytkownik(
                "Adam", "Administrator", "admin@firma.pl", passwordEncoder.encode("admin123"), Rola.ADMINISTRATOR));
        Uzytkownik kierownik = uzytkownicy.save(new Uzytkownik(
                "Katarzyna", "Kierownik", "kierownik@firma.pl", passwordEncoder.encode("kierownik123"), Rola.KIEROWNIK));

        Dzial it = new Dzial("Dział IT");
        it.setKierownik(kierownik);
        dzialy.save(it);

        kierownik.setDzial(it);
        Uzytkownik pracownik = new Uzytkownik(
                "Paweł", "Pracownik", "pracownik@firma.pl", passwordEncoder.encode("pracownik123"), Rola.PRACOWNIK);
        pracownik.setDzial(it);
        uzytkownicy.save(kierownik);
        uzytkownicy.save(pracownik);
    }
}