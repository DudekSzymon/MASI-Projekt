package pl.psk.czaspracy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.psk.czaspracy.model.Dzial;

import java.util.Optional;

public interface DzialRepository extends JpaRepository<Dzial, Long> {

    Optional<Dzial> findByNazwaIgnoreCase(String nazwa);
}