package pl.psk.czaspracy.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.psk.czaspracy.dto.EdytujUzytkownikaRequest;
import pl.psk.czaspracy.dto.UtworzUzytkownikaRequest;
import pl.psk.czaspracy.dto.UzytkownikDto;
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

class UzytkownikServiceTest {

    private final UzytkownikRepository uzytkownicy = mock(UzytkownikRepository.class);
    private final DzialRepository dzialy = mock(DzialRepository.class);
    private final UzytkownikService serwis = new UzytkownikService(uzytkownicy, dzialy);

    @BeforeEach
    void przygotuj() {
        when(uzytkownicy.save(any(Uzytkownik.class))).thenAnswer(wywolanie -> wywolanie.getArgument(0));
    }

    @Test
    void tworzyKontoZDomyslnaRolaPracownikINorma8() {
        when(uzytkownicy.findByEmailIgnoreCase("jan@firma.pl")).thenReturn(Optional.empty());

        UzytkownikDto wynik = serwis.utworzUzytkownika(
                new UtworzUzytkownikaRequest("Jan", "Kowalski", "JAN@firma.pl", "tajne123", null, null, null));

        assertThat(wynik.email()).isEqualTo("jan@firma.pl");
        assertThat(wynik.rola()).isEqualTo(Rola.PRACOWNIK);
        assertThat(wynik.normaDzienna()).isEqualTo(8);
        assertThat(wynik.aktywny()).isTrue();
        verify(uzytkownicy).save(any(Uzytkownik.class));
    }

    @Test
    void nieMoznaUtworzycKontaZIstniejacymEmailem() {
        Uzytkownik istniejacy = new Uzytkownik("Jan", "Kowalski", "jan@firma.pl", "x", Rola.PRACOWNIK);
        when(uzytkownicy.findByEmailIgnoreCase("jan@firma.pl")).thenReturn(Optional.of(istniejacy));

        assertThatThrownBy(() -> serwis.utworzUzytkownika(
                new UtworzUzytkownikaRequest("Anna", "Nowak", "jan@firma.pl", "tajne123", Rola.PRACOWNIK, 8, null)))
                .isInstanceOf(BladBiznesowyException.class);
        verify(uzytkownicy, never()).save(any());
    }

    @Test
    void nieMoznaUtworzycKontaZeZbytKrotkimHaslem() {
        assertThatThrownBy(() -> serwis.utworzUzytkownika(
                new UtworzUzytkownikaRequest("Jan", "Kowalski", "jan@firma.pl", "123", Rola.PRACOWNIK, 8, null)))
                .isInstanceOf(BladBiznesowyException.class);
        verify(uzytkownicy, never()).save(any());
    }

    @Test
    void edytujeDaneRoleIDzialUzytkownika() {
        Uzytkownik uzytkownik = new Uzytkownik("Jan", "Kowalski", "jan@firma.pl", "x", Rola.PRACOWNIK);
        uzytkownik.setId(5L);
        Dzial it = new Dzial("Dział IT");
        it.setId(1L);

        when(uzytkownicy.findById(5L)).thenReturn(Optional.of(uzytkownik));
        when(uzytkownicy.findByEmailIgnoreCase("jan.nowy@firma.pl")).thenReturn(Optional.empty());
        when(dzialy.findById(1L)).thenReturn(Optional.of(it));

        UzytkownikDto wynik = serwis.edytujUzytkownika(5L,
                new EdytujUzytkownikaRequest("Jan", "Nowak", "jan.nowy@firma.pl", Rola.KIEROWNIK, 7, 1L));

        assertThat(wynik.nazwisko()).isEqualTo("Nowak");
        assertThat(wynik.rola()).isEqualTo(Rola.KIEROWNIK);
        assertThat(wynik.normaDzienna()).isEqualTo(7);
        assertThat(wynik.dzialId()).isEqualTo(1L);
    }

    @Test
    void blokujeIOdblokowujeKonto() {
        Uzytkownik uzytkownik = new Uzytkownik("Jan", "Kowalski", "jan@firma.pl", "x", Rola.PRACOWNIK);
        uzytkownik.setId(5L);
        when(uzytkownicy.findById(5L)).thenReturn(Optional.of(uzytkownik));

        assertThat(serwis.zablokujKonto(5L).aktywny()).isFalse();
        assertThat(serwis.odblokujKonto(5L).aktywny()).isTrue();
    }
}