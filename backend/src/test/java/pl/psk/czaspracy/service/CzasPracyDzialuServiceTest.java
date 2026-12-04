package pl.psk.czaspracy.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.psk.czaspracy.dto.CzasPracyDzialuDto;
import pl.psk.czaspracy.dto.StatusPracyDto.StanPracy;
import pl.psk.czaspracy.model.Dzial;
import pl.psk.czaspracy.model.Rola;
import pl.psk.czaspracy.model.SesjaPracy;
import pl.psk.czaspracy.model.Uzytkownik;
import pl.psk.czaspracy.repository.DzialRepository;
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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CzasPracyDzialuServiceTest {

    private static final ZoneId STREFA = ZoneId.of("Europe/Warsaw");
    private static final LocalDateTime TERAZ = LocalDateTime.of(2026, 12, 4, 12, 0);

    private final SesjaPracyRepository sesje = mock(SesjaPracyRepository.class);
    private final UzytkownikRepository uzytkownicy = mock(UzytkownikRepository.class);
    private final DzialRepository dzialy = mock(DzialRepository.class);
    private final Clock zegar = Clock.fixed(TERAZ.atZone(STREFA).toInstant(), STREFA);
    private final CzasPracyDzialuService serwis = new CzasPracyDzialuService(
            new UprawnieniaService(uzytkownicy), dzialy, uzytkownicy, new SesjaPracyService(sesje, uzytkownicy, zegar));

    private Uzytkownik kierownik;
    private Uzytkownik pracownik;
    private Uzytkownik obcy;
    private Dzial it;

    @BeforeEach
    void przygotuj() {
        kierownik = uzytkownik(2L, "Kowalska", Rola.KIEROWNIK);
        pracownik = uzytkownik(3L, "Nowak", Rola.PRACOWNIK);
        obcy = uzytkownik(4L, "Zieliński", Rola.PRACOWNIK);
        it = new Dzial("IT");
        it.setId(10L);
        it.setKierownik(kierownik);
        pracownik.setDzial(it);
        Dzial inny = new Dzial("Księgowość");
        inny.setId(11L);
        obcy.setDzial(inny);
        when(dzialy.findByKierownik(kierownik)).thenReturn(List.of(it));
        when(uzytkownicy.findByDzial(it)).thenReturn(List.of(pracownik));
        when(sesje.findByUzytkownikAndRozpoczecieBetweenOrderByRozpoczecie(any(), any(), any())).thenReturn(List.of());
        when(sesje.findByUzytkownikAndZakonczenieIsNull(any())).thenReturn(Optional.empty());
    }

    private Uzytkownik uzytkownik(Long id, String nazwisko, Rola rola) {
        Uzytkownik u = new Uzytkownik("Jan", nazwisko, nazwisko + "@firma.pl", "x", rola);
        u.setId(id);
        when(uzytkownicy.findById(id)).thenReturn(Optional.of(u));
        return u;
    }

    @Test
    void kierownikWidziPracownikowSwojegoDzialuZSumami() {
        SesjaPracy sesja = new SesjaPracy(pracownik, LocalDateTime.of(2026, 12, 2, 7, 0));
        sesja.zakoncz(LocalDateTime.of(2026, 12, 2, 17, 0));   // 10 h
        when(sesje.findByUzytkownikAndRozpoczecieBetweenOrderByRozpoczecie(eq(pracownik), any(), any()))
                .thenReturn(List.of(sesja));
        when(sesje.findByUzytkownikAndZakonczenieIsNull(pracownik))
                .thenReturn(Optional.of(new SesjaPracy(pracownik, TERAZ.minusHours(1))));

        List<CzasPracyDzialuDto> wynik = serwis.czasPracyDzialow(2L, 2026, 12);

        assertThat(wynik).hasSize(1);
        CzasPracyDzialuDto.PracownikCzasDto p = wynik.get(0).pracownicy().get(0);
        assertThat(p.nazwisko()).isEqualTo("Nowak");
        assertThat(p.stan()).isEqualTo(StanPracy.W_PRACY);
        assertThat(p.sumaNadgodzinMinut()).isEqualTo(120);
    }

    @Test
    void pracownikNieMaDostepuDoPodgladuDzialu() {
        assertThatThrownBy(() -> serwis.czasPracyDzialow(3L, 2026, 12)).isInstanceOf(BrakUprawnienException.class);
    }

    @Test
    void kierownikNieWidziPracownikaZInnegoDzialu() {
        assertThatThrownBy(() -> serwis.czasPracyPracownika(2L, 4L, 2026, 12))
                .isInstanceOf(BrakUprawnienException.class);
    }

    @Test
    void kierownikWidziSzczegolySwojegoPracownika() {
        assertThat(serwis.czasPracyPracownika(2L, 3L, 2026, 12).miesiac()).isEqualTo(12);
    }
}
