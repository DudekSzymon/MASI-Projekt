package pl.psk.czaspracy.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.psk.czaspracy.dto.DzialDto;
import pl.psk.czaspracy.dto.ZapiszDzialRequest;
import pl.psk.czaspracy.model.Dzial;
import pl.psk.czaspracy.model.Rola;
import pl.psk.czaspracy.model.Uzytkownik;
import pl.psk.czaspracy.repository.DzialRepository;
import pl.psk.czaspracy.repository.UzytkownikRepository;

import java.util.List;

/** Logika zarzadzania dzialami i przypisywania pracownikow (UC11). */
@Service
@Transactional
public class DzialService {

    private final DzialRepository dzialy;
    private final UzytkownikRepository uzytkownicy;
    private final UprawnieniaService uprawnienia;

    public DzialService(DzialRepository dzialy, UzytkownikRepository uzytkownicy, UprawnieniaService uprawnienia) {
        this.dzialy = dzialy;
        this.uzytkownicy = uzytkownicy;
        this.uprawnienia = uprawnienia;
    }

    @Transactional(readOnly = true)
    public List<DzialDto> listaDzialow() {
        return dzialy.findAll(Sort.by("nazwa")).stream()
                .map(DzialDto::z)
                .toList();
    }

    @Transactional(readOnly = true)
    public DzialDto pobierzDzial(Long id) {
        return DzialDto.z(znajdzDzial(id));
    }

    public DzialDto utworzDzial(Long adminId, ZapiszDzialRequest dane) {
        uprawnienia.wymagajRoli(adminId, Rola.ADMINISTRATOR);
        String nazwa = sprawdzNazwe(dane != null ? dane.nazwa() : null);
        if (dzialy.findByNazwaIgnoreCase(nazwa).isPresent()) {
            throw new BladBiznesowyException("Dział o nazwie \"" + nazwa + "\" już istnieje.");
        }

        Dzial dzial = new Dzial(nazwa);
        if (dane.kierownikId() != null) {
            Uzytkownik kierownik = znajdzKierownika(dane.kierownikId());
            dzial.setKierownik(kierownik);
            dzial = dzialy.save(dzial);
            kierownik.setDzial(dzial);
        } else {
            dzial = dzialy.save(dzial);
        }
        return DzialDto.z(dzial);
    }

    public DzialDto edytujDzial(Long adminId, Long id, ZapiszDzialRequest dane) {
        uprawnienia.wymagajRoli(adminId, Rola.ADMINISTRATOR);
        Dzial dzial = znajdzDzial(id);
        String nazwa = sprawdzNazwe(dane != null ? dane.nazwa() : null);

        dzialy.findByNazwaIgnoreCase(nazwa)
                .filter(inny -> !inny.getId().equals(id))
                .ifPresent(inny -> {
                    throw new BladBiznesowyException("Dział o nazwie \"" + nazwa + "\" już istnieje.");
                });

        dzial.setNazwa(nazwa);
        if (dane.kierownikId() != null) {
            Uzytkownik kierownik = znajdzKierownika(dane.kierownikId());
            dzial.setKierownik(kierownik);
            kierownik.setDzial(dzial);
        } else {
            dzial.setKierownik(null);
        }
        return DzialDto.z(dzial);
    }

    public void przypiszPracownika(Long adminId, Long dzialId, Long uzytkownikId) {
        uprawnienia.wymagajRoli(adminId, Rola.ADMINISTRATOR);
        Dzial dzial = znajdzDzial(dzialId);
        Uzytkownik pracownik = uzytkownicy.findById(uzytkownikId)
                .orElseThrow(() -> new NieZnalezionoException("Nie ma użytkownika o id " + uzytkownikId));
        pracownik.setDzial(dzial);
    }

    private Dzial znajdzDzial(Long id) {
        return dzialy.findById(id)
                .orElseThrow(() -> new NieZnalezionoException("Nie ma działu o id " + id));
    }

    private Uzytkownik znajdzKierownika(Long kierownikId) {
        Uzytkownik u = uzytkownicy.findById(kierownikId)
                .orElseThrow(() -> new NieZnalezionoException("Nie ma użytkownika o id " + kierownikId));
        if (!u.isAktywny()) {
            throw new BladBiznesowyException("Konto wybranego kierownika jest zablokowane.");
        }
        if (u.getRola() != Rola.KIEROWNIK) {
            throw new BladBiznesowyException("Kierownikiem działu może być tylko użytkownik z rolą KIEROWNIK.");
        }
        return u;
    }

    private String sprawdzNazwe(String nazwa) {
        if (nazwa == null || nazwa.isBlank()) {
            throw new BladBiznesowyException("Nazwa działu nie może być pusta.");
        }
        return nazwa.trim();
    }
}