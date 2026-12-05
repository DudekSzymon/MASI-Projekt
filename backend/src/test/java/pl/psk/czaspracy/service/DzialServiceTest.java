package pl.psk.czaspracy.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.psk.czaspracy.dto.DzialDto;
import pl.psk.czaspracy.dto.ZapiszDzialRequest;
import pl.psk.czaspracy.model.Dzial;
import pl.psk.czaspracy.model.Rola;
import pl.psk.czaspracy.model.Uzytkownik;
import pl.psk.czaspracy.repository.DzialRepository;
import pl.psk.czaspracy.repository.UzytkownikRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DzialServiceTest {

    private final DzialRepository dzialy = mock(DzialRepository.class);
    private final UzytkownikRepository uzytkownicy = mock(UzytkownikRepository.class);
    private final UprawnieniaService uprawnienia = new UprawnieniaService(uzytkownicy);
    private final DzialService serwis = new DzialService(dzialy, uzytkownicy, uprawnienia);

    private Uzytkownik admin;
    private Uzytkownik kierownik;
    private Uzytkownik pracownik;

    @BeforeEach
    void przygotuj() {
        admin = new Uzytkownik("Adam", "Admin", "a@firma.pl", "x", Rola.ADMINISTRATOR);
        admin.setId(99L);
        kierownik = new Uzytkownik("Katarzyna", "Kierownik", "k@firma.pl", "x", Rola.KIEROWNIK);
        kierownik.setId(1L);
        pracownik = new Uzytkownik("Paweł", "Pracownik", "p@firma.pl", "x", Rola.PRACOWNIK);
        pracownik.setId(2L);
        when(uzytkownicy.findById(99L)).thenReturn(Optional.of(admin));
        when(uzytkownicy.findById(1L)).thenReturn(Optional.of(kierownik));
        when(uzytkownicy.findById(2L)).thenReturn(Optional.of(pracownik));
        when(dzialy.save(any(Dzial.class))).thenAnswer(wywolanie -> wywolanie.getArgument(0));
    }

    @Test
    void tworzyDzialZPrzypisanymKierownikiem() {
        when(dzialy.findByNazwaIgnoreCase("Dział HR")).thenReturn(Optional.empty());

        DzialDto wynik = serwis.utworzDzial(99L, new ZapiszDzialRequest("Dział HR", 1L));

        assertThat(wynik.nazwa()).isEqualTo("Dział HR");
        assertThat(wynik.kierownikId()).isEqualTo(1L);
        assertThat(kierownik.getDzial()).isNotNull();
        assertThat(kierownik.getDzial().getNazwa()).isEqualTo("Dział HR");
        verify(dzialy).save(any(Dzial.class));
    }

    @Test
    void nieMoznaUtworzycDwochDzialowOTejSamejNazwie() {
        when(dzialy.findByNazwaIgnoreCase("Dział IT")).thenReturn(Optional.of(new Dzial("Dział IT")));

        assertThatThrownBy(() -> serwis.utworzDzial(99L, new ZapiszDzialRequest("Dział IT", null)))
                .isInstanceOf(BladBiznesowyException.class);
        verify(dzialy, never()).save(any());
    }

    @Test
    void kierownikiemDzialuNieMozeBycZwyklyPracownik() {
        when(dzialy.findByNazwaIgnoreCase("Dział Sprzedaży")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> serwis.utworzDzial(99L, new ZapiszDzialRequest("Dział Sprzedaży", 2L)))
                .isInstanceOf(BladBiznesowyException.class);
        verify(dzialy, never()).save(any());
    }

    @Test
    void przypisujePracownikaDoDzialu() {
        Dzial dzial = new Dzial("Dział IT");
        dzial.setId(10L);
        when(dzialy.findById(10L)).thenReturn(Optional.of(dzial));

        serwis.przypiszPracownika(99L, 10L, 2L);

        assertThat(pracownik.getDzial()).isEqualTo(dzial);
    }

    @Test
    void pracownikNieMozeTworzycDzialu() {
        assertThatThrownBy(() -> serwis.utworzDzial(2L, new ZapiszDzialRequest("Dział HR", null)))
                .isInstanceOf(BrakUprawnienException.class);
        verify(dzialy, never()).save(any());
    }
}