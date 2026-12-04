package pl.psk.czaspracy.controller;

import org.springframework.web.bind.annotation.*;
import pl.psk.czaspracy.dto.CzasPracyDzialuDto;
import pl.psk.czaspracy.dto.PodsumowanieMiesiacaDto;
import pl.psk.czaspracy.service.CzasPracyDzialuService;

import java.time.LocalDate;
import java.util.List;

/** REST API podgladu czasu pracy dzialu przez kierownika (UC07). */
@RestController
@RequestMapping("/api/kierownik")
public class KierownikController {

    private final CzasPracyDzialuService serwis;
    private final AktualnyUzytkownik aktualny;

    public KierownikController(CzasPracyDzialuService serwis, AktualnyUzytkownik aktualny) {
        this.serwis = serwis;
        this.aktualny = aktualny;
    }

    /** Pracownicy dzialow kierownika: biezacy stan oraz godziny i nadgodziny z miesiaca. */
    @GetMapping("/czas-pracy")
    public List<CzasPracyDzialuDto> czasPracyDzialu(@RequestParam(required = false) Integer rok,
                                                    @RequestParam(required = false) Integer miesiac) {
        LocalDate dzis = LocalDate.now();
        return serwis.czasPracyDzialow(aktualny.id(),
                rok != null ? rok : dzis.getYear(), miesiac != null ? miesiac : dzis.getMonthValue());
    }

    /** Czas pracy jednego pracownika z dzialu, z podzialem na dni. */
    @GetMapping("/pracownicy/{pracownikId}/czas-pracy")
    public PodsumowanieMiesiacaDto czasPracyPracownika(@PathVariable Long pracownikId,
                                                       @RequestParam(required = false) Integer rok,
                                                       @RequestParam(required = false) Integer miesiac) {
        LocalDate dzis = LocalDate.now();
        return serwis.czasPracyPracownika(aktualny.id(), pracownikId,
                rok != null ? rok : dzis.getYear(), miesiac != null ? miesiac : dzis.getMonthValue());
    }
}
