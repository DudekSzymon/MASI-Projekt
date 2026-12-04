package pl.psk.czaspracy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.psk.czaspracy.model.Dzial;
import pl.psk.czaspracy.model.Uzytkownik;

import java.util.List;
import java.util.Optional;

public interface DzialRepository extends JpaRepository<Dzial, Long> {

    Optional<Dzial> findByNazwaIgnoreCase(String nazwa);

    /** Dzialy, ktorymi kieruje dany uzytkownik. */
    List<Dzial> findByKierownik(Uzytkownik kierownik);
}