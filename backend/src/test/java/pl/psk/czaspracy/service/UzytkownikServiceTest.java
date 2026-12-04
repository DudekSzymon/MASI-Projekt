package pl.psk.czaspracy.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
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
    private final UprawnieniaService uprawnienia = new UprawnieniaService(uzytkownicy);
    private final PasswordEncoder passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
    private final UzytkownikService serwis = new UzytkownikService(uzytkownicy, dzialy, uprawnienia, passwordEncoder);

    @BeforeEach
    void przygotuj() {
        Uzytkownik admin = new Uzytkownik("Adam", "Admin", "a@firma.pl", "x", Rola.ADMINISTRATOR);
        admin.setId(1L);
        Uzytkownik pracownik = new Uzytkownik("Paweł", "Pracownik", "p@firma.pl", "x", Rola.PRACOWNIK);
        pracownik.setId(2L);
        when(uzytkownicy.findById(1L)).thenReturn(Optional.of(admin));
        when(uzytkownicy.findById(2L)).thenReturn(Optional.of(pracownik));
        when(uzytkownicy.save(any(Uzytkownik.class))).thenAnswer(wywolanie -> wywolanie.getArgument(0));
    }

    @Test
    void tworzyKontoZDomyslnaRolaPracownikINorma8ISzyfrujeHaslo() {
        when(uzytkownicy.findByEmailIgnoreCase("jan@firma.pl")).thenReturn(Optional.empty());

        UzytkownikDto wynik = serwis.utworzUzytkownika(1L,
                new UtworzUzytkownikaRequest("Jan", "Kowalski", "JAN@firma.pl", "tajne123", null, null, null));

        assertThat(wynik.email()).isEqualTo("jan@firma.pl");
        assertThat(wynik.rola()).isEqualTo(Rola.PRACOWNIK);
        assertThat(wynik.normaDzienna()).isEqualTo(8);
        assertThat(wynik.aktywny()).isTrue();

        ArgumentCaptor<Uzytkownik> zapisany = ArgumentCaptor.forClass(Uzytkownik.class);
        verify(uzytkownicy).save(zapisany.capture());
        assertThat(zapisany.getValue().getHasloHash()).startsWith("{bcrypt}");
        assertThat(passwordEncoder.matches("tajne123", zapisany.getValue().getHasloHash())).isTrue();
    }

    @Test
    void nieMoznaUtworzycKontaZIstniejacymEmailem() {
        Uzytkownik istniejacy = new Uzytkownik("Jan", "Kowalski", "jan@firma.pl", "x", Rola.PRACOWNIK);
        when(uzytkownicy.findByEmailIgnoreCase("jan@firma.pl")).thenReturn(Optional.of(istniejacy));

        assertThatThrownBy(() -> serwis.utworzUzytkownika(1L,
                new UtworzUzytkownikaRequest("Anna", "Nowak", "jan@firma.pl", "tajne123", Rola.PRACOWNIK, 8, null)))
                .isInstanceOf(BladBiznesowyException.class);
        verify(uzytkownicy, never()).save(any());
    }

    @Test
    void nieMoznaUtworzycKontaZeZbytKrotkimHaslem() {
        assertThatThrownBy(() -> serwis.utworzUzytkownika(1L,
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

        UzytkownikDto wynik = serwis.edytujUzytkownika(1L, 5L,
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

        assertThat(serwis.zablokujKonto(1L, 5L).aktywny()).isFalse();
        assertThat(serwis.odblokujKonto(1L, 5L).aktywny()).isTrue();
    }

    @Test
    void pracownikNieMozeTworzycKonta() {
        assertThatThrownBy(() -> serwis.utworzUzytkownika(2L,
                new UtworzUzytkownikaRequest("Jan", "Kowalski", "jan@firma.pl", "tajne123", Rola.PRACOWNIK, 8, null)))
                .isInstanceOf(BrakUprawnienException.class);
        verify(uzytkownicy, never()).save(any());
    }
}