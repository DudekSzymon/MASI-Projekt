package pl.psk.czaspracy.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.psk.czaspracy.dto.CzasPracyDzialuDto;
import pl.psk.czaspracy.dto.CzasPracyDzialuDto.PracownikCzasDto;
import pl.psk.czaspracy.dto.PodsumowanieMiesiacaDto;
import pl.psk.czaspracy.model.Dzial;
import pl.psk.czaspracy.model.Rola;
import pl.psk.czaspracy.model.Uzytkownik;
import pl.psk.czaspracy.repository.DzialRepository;
import pl.psk.czaspracy.repository.UzytkownikRepository;

import java.util.Comparator;
import java.util.List;

/** Podglad czasu pracy dzialu przez kierownika (UC07). Kierownik widzi tylko swoje dzialy. */
@Service
@Transactional(readOnly = true)
public class CzasPracyDzialuService {

    private final UprawnieniaService uprawnienia;
    private final DzialRepository dzialy;
    private final UzytkownikRepository uzytkownicy;
    private final SesjaPracyService sesje;

    public CzasPracyDzialuService(UprawnieniaService uprawnienia, DzialRepository dzialy,
                                  UzytkownikRepository uzytkownicy, SesjaPracyService sesje) {
        this.uprawnienia = uprawnienia;
        this.dzialy = dzialy;
        this.uzytkownicy = uzytkownicy;
        this.sesje = sesje;
    }

    /** Lista pracownikow kazdego dzialu kierownika z ich biezacym stanem i sumami z miesiaca. */
    public List<CzasPracyDzialuDto> czasPracyDzialow(Long kierownikId, int rok, int miesiac) {
        Uzytkownik kierownik = uprawnienia.wymagajRoli(kierownikId, Rola.KIEROWNIK);
        List<Dzial> mojeDzialy = dzialy.findByKierownik(kierownik);
        if (mojeDzialy.isEmpty()) {
            throw new BladBiznesowyException("Nie kierujesz żadnym działem.");
        }
        return mojeDzialy.stream().map(dzial -> {
            List<PracownikCzasDto> pracownicy = uzytkownicy.findByDzial(dzial).stream()
                    .sorted(Comparator.comparing(Uzytkownik::getNazwisko))
                    .map(p -> {
                        PodsumowanieMiesiacaDto miesiacPracy = sesje.podsumowanieMiesiaca(p.getId(), rok, miesiac);
                        return new PracownikCzasDto(p.getId(), p.getImie(), p.getNazwisko(),
                                sesje.status(p.getId()).stan(),
                                miesiacPracy.sumaMinut(), miesiacPracy.sumaNadgodzinMinut());
                    })
                    .toList();
            return new CzasPracyDzialuDto(dzial.getId(), dzial.getNazwa(), rok, miesiac, pracownicy);
        }).toList();
    }

    /** Szczegoly czasu pracy jednego pracownika. Tylko dla pracownikow z dzialu kierownika. */
    public PodsumowanieMiesiacaDto czasPracyPracownika(Long kierownikId, Long pracownikId, int rok, int miesiac) {
        Uzytkownik kierownik = uprawnienia.wymagajRoli(kierownikId, Rola.KIEROWNIK);
        Uzytkownik pracownik = uzytkownicy.findById(pracownikId)
                .orElseThrow(() -> new NieZnalezionoException("Nie ma użytkownika o id " + pracownikId));
        boolean zMojegoDzialu = pracownik.getDzial() != null
                && dzialy.findByKierownik(kierownik).stream()
                        .anyMatch(d -> d.getId().equals(pracownik.getDzial().getId()));
        if (!zMojegoDzialu) {
            throw new BrakUprawnienException("Ten pracownik nie należy do Twojego działu.");
        }
        return sesje.podsumowanieMiesiaca(pracownikId, rok, miesiac);
    }
}
