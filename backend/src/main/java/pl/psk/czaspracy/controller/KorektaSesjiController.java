package pl.psk.czaspracy.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.psk.czaspracy.dto.KorektaSesjiRequest;
import pl.psk.czaspracy.dto.NowaSesjaRequest;
import pl.psk.czaspracy.dto.PodsumowanieMiesiacaDto;
import pl.psk.czaspracy.dto.SesjaDto;
import pl.psk.czaspracy.service.KorektaSesjiService;

import java.time.LocalDate;

/** REST API poprawiania wpisow czasu pracy przez administratora (UC12). */
@RestController
@RequestMapping("/api/admin")
public class KorektaSesjiController {

    private final KorektaSesjiService serwis;
    private final AktualnyUzytkownik aktualny;

    public KorektaSesjiController(KorektaSesjiService serwis, AktualnyUzytkownik aktualny) {
        this.serwis = serwis;
        this.aktualny = aktualny;
    }

    @GetMapping("/uzytkownicy/{uzytkownikId}/sesje")
    public PodsumowanieMiesiacaDto sesjePracownika(@PathVariable Long uzytkownikId,
                                                   @RequestParam(required = false) Integer rok,
                                                   @RequestParam(required = false) Integer miesiac) {
        LocalDate dzis = LocalDate.now();
        return serwis.sesjePracownika(aktualny.id(), uzytkownikId,
                rok != null ? rok : dzis.getYear(), miesiac != null ? miesiac : dzis.getMonthValue());
    }

    @PutMapping("/sesje/{sesjaId}")
    public SesjaDto poprawSesje(@PathVariable Long sesjaId, @RequestBody KorektaSesjiRequest dane) {
        return serwis.poprawSesje(aktualny.id(), sesjaId, dane);
    }

    @PostMapping("/sesje")
    @ResponseStatus(HttpStatus.CREATED)
    public SesjaDto dodajSesje(@RequestBody NowaSesjaRequest dane) {
        return serwis.dodajSesje(aktualny.id(), dane);
    }
}
