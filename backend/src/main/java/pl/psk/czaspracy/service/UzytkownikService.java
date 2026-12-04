package pl.psk.czaspracy.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.psk.czaspracy.dto.EdytujUzytkownikaRequest;
import pl.psk.czaspracy.dto.UtworzUzytkownikaRequest;
import pl.psk.czaspracy.dto.UzytkownikDto;
import pl.psk.czaspracy.model.Dzial;
import pl.psk.czaspracy.model.Rola;
import pl.psk.czaspracy.model.Uzytkownik;
import pl.psk.czaspracy.repository.DzialRepository;
import pl.psk.czaspracy.repository.UzytkownikRepository;

import java.util.List;
import java.util.Locale;

/** Logika zarzadzania kontami uzytkownikow i rolami (UC10). */
@Service
@Transactional
public class UzytkownikService {

    private final UzytkownikRepository uzytkownicy;
    private final DzialRepository dzialy;

    public UzytkownikService(UzytkownikRepository uzytkownicy, DzialRepository dzialy) {
        this.uzytkownicy = uzytkownicy;
        this.dzialy = dzialy;
    }

    @Transactional(readOnly = true)
    public List<UzytkownikDto> listaUzytkownikow() {
        return uzytkownicy.findAll(Sort.by("nazwisko", "imie")).stream()
                .map(UzytkownikDto::z)
                .toList();
    }

    @Transactional(readOnly = true)
    public UzytkownikDto pobierzUzytkownika(Long id) {
        return UzytkownikDto.z(znajdzUzytkownika(id));
    }

    public UzytkownikDto utworzUzytkownika(UtworzUzytkownikaRequest dane) {
        if (dane == null) {
            throw new BladBiznesowyException("Brak danych użytkownika.");
        }
        String imie = wymaganyTekst(dane.imie(), "Imię nie może być puste.");
        String nazwisko = wymaganyTekst(dane.nazwisko(), "Nazwisko nie może być puste.");
        String email = sprawdzEmail(dane.email());
        String haslo = sprawdzHaslo(dane.haslo());

        if (uzytkownicy.findByEmailIgnoreCase(email).isPresent()) {
            throw new BladBiznesowyException("Użytkownik o adresie e-mail \"" + email + "\" już istnieje.");
        }

        Rola rola = dane.rola() != null ? dane.rola() : Rola.PRACOWNIK;
        // Prefiks {noop} tymczasowy - zostanie zastapiony skrotem BCrypt po dodaniu Spring Security.
        Uzytkownik uzytkownik = new Uzytkownik(imie, nazwisko, email, "{noop}" + haslo, rola);

        if (dane.normaDzienna() != null) {
            uzytkownik.setNormaDzienna(sprawdzNorme(dane.normaDzienna()));
        }
        if (dane.dzialId() != null) {
            uzytkownik.setDzial(znajdzDzial(dane.dzialId()));
        }

        return UzytkownikDto.z(uzytkownicy.save(uzytkownik));
    }

    public UzytkownikDto edytujUzytkownika(Long id, EdytujUzytkownikaRequest dane) {
        if (dane == null) {
            throw new BladBiznesowyException("Brak danych użytkownika.");
        }
        Uzytkownik uzytkownik = znajdzUzytkownika(id);
        String imie = wymaganyTekst(dane.imie(), "Imię nie może być puste.");
        String nazwisko = wymaganyTekst(dane.nazwisko(), "Nazwisko nie może być puste.");
        String email = sprawdzEmail(dane.email());

        uzytkownicy.findByEmailIgnoreCase(email)
                .filter(inny -> !inny.getId().equals(id))
                .ifPresent(inny -> {
                    throw new BladBiznesowyException("Użytkownik o adresie e-mail \"" + email + "\" już istnieje.");
                });

        uzytkownik.setImie(imie);
        uzytkownik.setNazwisko(nazwisko);
        uzytkownik.setEmail(email);

        if (dane.rola() != null) {
            uzytkownik.setRola(dane.rola());
        }
        if (dane.normaDzienna() != null) {
            uzytkownik.setNormaDzienna(sprawdzNorme(dane.normaDzienna()));
        }
        uzytkownik.setDzial(dane.dzialId() != null ? znajdzDzial(dane.dzialId()) : null);

        return UzytkownikDto.z(uzytkownik);
    }

    public UzytkownikDto zablokujKonto(Long id) {
        Uzytkownik uzytkownik = znajdzUzytkownika(id);
        uzytkownik.dezaktywuj();
        return UzytkownikDto.z(uzytkownik);
    }

    public UzytkownikDto odblokujKonto(Long id) {
        Uzytkownik uzytkownik = znajdzUzytkownika(id);
        uzytkownik.setAktywny(true);
        return UzytkownikDto.z(uzytkownik);
    }

    private Uzytkownik znajdzUzytkownika(Long id) {
        return uzytkownicy.findById(id)
                .orElseThrow(() -> new NieZnalezionoException("Nie ma użytkownika o id " + id));
    }

    private Dzial znajdzDzial(Long id) {
        return dzialy.findById(id)
                .orElseThrow(() -> new NieZnalezionoException("Nie ma działu o id " + id));
    }

    private String wymaganyTekst(String wartosc, String komunikat) {
        if (wartosc == null || wartosc.isBlank()) {
            throw new BladBiznesowyException(komunikat);
        }
        return wartosc.trim();
    }

    private String sprawdzEmail(String email) {
        String wyczyszczony = wymaganyTekst(email, "Adres e-mail nie może być pusty.").toLowerCase(Locale.ROOT);
        if (!wyczyszczony.contains("@") || wyczyszczony.startsWith("@") || wyczyszczony.endsWith("@")) {
            throw new BladBiznesowyException("Niepoprawny adres e-mail.");
        }
        return wyczyszczony;
    }

    private String sprawdzHaslo(String haslo) {
        if (haslo == null || haslo.isBlank() || haslo.length() < 6) {
            throw new BladBiznesowyException("Hasło musi mieć co najmniej 6 znaków.");
        }
        return haslo;
    }

    private int sprawdzNorme(int norma) {
        if (norma < 1 || norma > 24) {
            throw new BladBiznesowyException("Dzienna norma czasu pracy musi wynosić od 1 do 24 godzin.");
        }
        return norma;
    }
}