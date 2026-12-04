package pl.psk.czaspracy.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.psk.czaspracy.dto.KorektaSesjiRequest;
import pl.psk.czaspracy.dto.NowaSesjaRequest;
import pl.psk.czaspracy.dto.SesjaDto;
import pl.psk.czaspracy.model.Rola;
import pl.psk.czaspracy.model.SesjaPracy;
import pl.psk.czaspracy.model.Uzytkownik;
import pl.psk.czaspracy.repository.SesjaPracyRepository;
import pl.psk.czaspracy.repository.UzytkownikRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class KorektaSesjiServiceTest {

    private static final ZoneId STREFA = ZoneId.of("Europe/Warsaw");
    private static final LocalDateTime TERAZ = LocalDateTime.of(2026, 12, 4, 12, 0);
    private static final LocalDateTime RANO = LocalDateTime.of(2026, 12, 3, 8, 0);

    private final SesjaPracyRepository sesje = mock(SesjaPracyRepository.class);
    private final UzytkownikRepository uzytkownicy = mock(UzytkownikRepository.class);
    private final Clock zegar = Clock.fixed(TERAZ.atZone(STREFA).toInstant(), STREFA);
    private final UprawnieniaService uprawnienia = new UprawnieniaService(uzytkownicy);
    private final KorektaSesjiService serwis = new KorektaSesjiService(uprawnienia, sesje, uzytkownicy,
            new SesjaPracyService(sesje, uzytkownicy, zegar), zegar);

    private Uzytkownik pracownik;

    @BeforeEach
    void przygotuj() {
        Uzytkownik admin = new Uzytkownik("Adam", "Admin", "a@firma.pl", "x", Rola.ADMINISTRATOR);
        admin.setId(1L);
        pracownik = new Uzytkownik("Paweł", "Pracownik", "p@firma.pl", "x", Rola.PRACOWNIK);
        pracownik.setId(3L);
        when(uzytkownicy.findById(1L)).thenReturn(Optional.of(admin));
        when(uzytkownicy.findById(3L)).thenReturn(Optional.of(pracownik));
        when(sesje.save(any(SesjaPracy.class))).thenAnswer(w -> w.getArgument(0));
        when(sesje.findByUzytkownikAndRozpoczecieBetweenOrderByRozpoczecie(eq(pracownik), any(), any()))
                .thenReturn(List.of());
    }

    @Test
    void administratorDodajeBrakujacyWpis() {
        SesjaDto wynik = serwis.dodajSesje(1L, new NowaSesjaRequest(3L, RANO, RANO.plusHours(8)));

        assertThat(wynik.czasPracyMinut()).isEqualTo(8 * 60);
        verify(sesje).save(any(SesjaPracy.class));
    }

    @Test
    void pracownikNieMozePoprawiacWpisow() {
        assertThatThrownBy(() -> serwis.dodajSesje(3L, new NowaSesjaRequest(3L, RANO, RANO.plusHours(8))))
                .isInstanceOf(BrakUprawnienException.class);
    }

    @Test
    void nieMoznaWpisacCzasuZPrzyszlosci() {
        assertThatThrownBy(() -> serwis.dodajSesje(1L, new NowaSesjaRequest(3L, TERAZ, TERAZ.plusHours(2))))
                .isInstanceOf(BladBiznesowyException.class);
    }

    @Test
    void wpisNieMozeNachodzicNaInny() {
        SesjaPracy istniejaca = new SesjaPracy(pracownik, RANO);
        istniejaca.zakoncz(RANO.plusHours(8));
        when(sesje.findByUzytkownikAndRozpoczecieBetweenOrderByRozpoczecie(eq(pracownik), any(), any()))
                .thenReturn(List.of(istniejaca));

        assertThatThrownBy(() -> serwis.dodajSesje(1L,
                new NowaSesjaRequest(3L, RANO.plusHours(4), RANO.plusHours(10))))
                .isInstanceOf(BladBiznesowyException.class);
    }

    @Test
    void poprawienieZapomnianegoZakonczenia() {
        SesjaPracy zapomniana = new SesjaPracy(pracownik, RANO);
        when(sesje.findById(7L)).thenReturn(Optional.of(zapomniana));
        when(sesje.findByUzytkownikAndRozpoczecieBetweenOrderByRozpoczecie(eq(pracownik), any(), any()))
                .thenReturn(List.of(zapomniana));

        SesjaDto wynik = serwis.poprawSesje(1L, 7L, new KorektaSesjiRequest(RANO, RANO.plusHours(8)));

        assertThat(wynik.zakonczenie()).isEqualTo(RANO.plusHours(8));
        assertThat(zapomniana.czyTrwa()).isFalse();
    }

    @Test
    void zakonczeniePrzedRozpoczeciemJestOdrzucane() {
        when(sesje.findById(7L)).thenReturn(Optional.of(new SesjaPracy(pracownik, RANO)));

        assertThatThrownBy(() -> serwis.poprawSesje(1L, 7L, new KorektaSesjiRequest(RANO, RANO.minusHours(1))))
                .isInstanceOf(BladBiznesowyException.class);
    }
}
