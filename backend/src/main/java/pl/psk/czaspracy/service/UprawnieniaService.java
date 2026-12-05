package pl.psk.czaspracy.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.psk.czaspracy.model.Rola;
import pl.psk.czaspracy.model.Uzytkownik;
import pl.psk.czaspracy.repository.UzytkownikRepository;

import java.util.Arrays;

@Service
@Transactional(readOnly = true)
public class UprawnieniaService {

    private final UzytkownikRepository uzytkownicy;

    public UprawnieniaService(UzytkownikRepository uzytkownicy) {
        this.uzytkownicy = uzytkownicy;
    }

    /** Konto zablokowane albo brak jednej z podanych rol konczy sie odpowiedzia 403. */
    public Uzytkownik wymagajRoli(Long uzytkownikId, Rola... role) {
        Uzytkownik u = uzytkownicy.findById(uzytkownikId)
                .orElseThrow(() -> new NieZnalezionoException("Nie ma użytkownika o id " + uzytkownikId));
        if (!u.isAktywny()) {
            throw new BrakUprawnienException("Konto jest zablokowane.");
        }
        if (Arrays.stream(role).noneMatch(r -> r == u.getRola())) {
            throw new BrakUprawnienException("Brak uprawnień do tej operacji.");
        }
        return u;
    }
}
