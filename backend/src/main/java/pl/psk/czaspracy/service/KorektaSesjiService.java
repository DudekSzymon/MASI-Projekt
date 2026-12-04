package pl.psk.czaspracy.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.psk.czaspracy.dto.KorektaSesjiRequest;
import pl.psk.czaspracy.dto.NowaSesjaRequest;
import pl.psk.czaspracy.dto.PodsumowanieMiesiacaDto;
import pl.psk.czaspracy.dto.SesjaDto;
import pl.psk.czaspracy.model.Rola;
import pl.psk.czaspracy.model.SesjaPracy;
import pl.psk.czaspracy.model.Uzytkownik;
import pl.psk.czaspracy.repository.SesjaPracyRepository;
import pl.psk.czaspracy.repository.UzytkownikRepository;

import java.time.Clock;
import java.time.LocalDateTime;

/** Poprawianie blednych i dodawanie brakujacych wpisow czasu pracy przez administratora (UC12). */
@Service
@Transactional
public class KorektaSesjiService {

    private final UprawnieniaService uprawnienia;
    private final SesjaPracyRepository sesje;
    private final UzytkownikRepository uzytkownicy;
    private final SesjaPracyService sesjaPracyService;
    private final Clock zegar;

    public KorektaSesjiService(UprawnieniaService uprawnienia, SesjaPracyRepository sesje,
                               UzytkownikRepository uzytkownicy, SesjaPracyService sesjaPracyService, Clock zegar) {
        this.uprawnienia = uprawnienia;
        this.sesje = sesje;
        this.uzytkownicy = uzytkownicy;
        this.sesjaPracyService = sesjaPracyService;
        this.zegar = zegar;
    }

    /** Wpisy pracownika z miesiaca, zeby administrator mogl wybrac ten do poprawy. */
    @Transactional(readOnly = true)
    public PodsumowanieMiesiacaDto sesjePracownika(Long adminId, Long uzytkownikId, int rok, int miesiac) {
        uprawnienia.wymagajRoli(adminId, Rola.ADMINISTRATOR);
        return sesjaPracyService.podsumowanieMiesiaca(uzytkownikId, rok, miesiac);
    }

    public SesjaDto poprawSesje(Long adminId, Long sesjaId, KorektaSesjiRequest dane) {
        uprawnienia.wymagajRoli(adminId, Rola.ADMINISTRATOR);
        SesjaPracy sesja = sesje.findById(sesjaId)
                .orElseThrow(() -> new NieZnalezionoException("Nie ma wpisu czasu pracy o id " + sesjaId));
        sprawdzPrzedzial(sesja.getUzytkownik(), dane.rozpoczecie(), dane.zakonczenie(), sesja);
        wykonaj(() -> sesja.zmienCzas(dane.rozpoczecie(), dane.zakonczenie()));
        return SesjaDto.z(sesja);
    }

    public SesjaDto dodajSesje(Long adminId, NowaSesjaRequest dane) {
        uprawnienia.wymagajRoli(adminId, Rola.ADMINISTRATOR);
        if (dane.uzytkownikId() == null) {
            throw new BladBiznesowyException("Wybierz pracownika.");
        }
        Uzytkownik pracownik = uzytkownicy.findById(dane.uzytkownikId())
                .orElseThrow(() -> new NieZnalezionoException("Nie ma użytkownika o id " + dane.uzytkownikId()));
        sprawdzPrzedzial(pracownik, dane.rozpoczecie(), dane.zakonczenie(), null);
        SesjaPracy sesja = new SesjaPracy(pracownik, dane.rozpoczecie());
        wykonaj(() -> sesja.zmienCzas(dane.rozpoczecie(), dane.zakonczenie()));
        return SesjaDto.z(sesje.save(sesja));
    }

    /** Godziny musza byc podane, nie moga byc z przyszlosci ani nachodzic na inne wpisy pracownika. */
    private void sprawdzPrzedzial(Uzytkownik pracownik, LocalDateTime od, LocalDateTime doCzasu, SesjaPracy pomijana) {
        if (od == null || doCzasu == null) {
            throw new BladBiznesowyException("Podaj godzinę rozpoczęcia i zakończenia pracy.");
        }
        if (doCzasu.isAfter(LocalDateTime.now(zegar))) {
            throw new BladBiznesowyException("Nie można wpisać czasu pracy z przyszłości.");
        }
        boolean nakladaSie = sesje.findByUzytkownikAndRozpoczecieBetweenOrderByRozpoczecie(
                        pracownik, od.minusDays(1), doCzasu).stream()
                .filter(s -> s != pomijana)
                .anyMatch(s -> s.nakladaSieNa(od, doCzasu));
        if (nakladaSie) {
            throw new BladBiznesowyException("Podane godziny nachodzą na inny wpis tego pracownika.");
        }
    }

    private void wykonaj(Runnable operacja) {
        try {
            operacja.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new BladBiznesowyException(e.getMessage());
        }
    }
}
