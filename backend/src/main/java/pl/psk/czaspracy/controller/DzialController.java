package pl.psk.czaspracy.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.psk.czaspracy.dto.DzialDto;
import pl.psk.czaspracy.dto.ZapiszDzialRequest;
import pl.psk.czaspracy.service.DzialService;

import java.util.List;

/** REST API zarzadzania dzialami (UC11). */
@RestController
@RequestMapping("/api/dzialy")
public class DzialController {

    private final DzialService serwis;
    private final AktualnyUzytkownik aktualny;

    public DzialController(DzialService serwis, AktualnyUzytkownik aktualny) {
        this.serwis = serwis;
        this.aktualny = aktualny;
    }

    @GetMapping
    public List<DzialDto> lista() {
        return serwis.listaDzialow();
    }

    @GetMapping("/{id}")
    public DzialDto pobierz(@PathVariable Long id) {
        return serwis.pobierzDzial(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DzialDto utworz(@RequestBody ZapiszDzialRequest dane) {
        return serwis.utworzDzial(aktualny.id(), dane);
    }

    @PutMapping("/{id}")
    public DzialDto edytuj(@PathVariable Long id, @RequestBody ZapiszDzialRequest dane) {
        return serwis.edytujDzial(aktualny.id(), id, dane);
    }

    @PutMapping("/{dzialId}/pracownicy/{uzytkownikId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void przypiszPracownika(@PathVariable Long dzialId, @PathVariable Long uzytkownikId) {
        serwis.przypiszPracownika(aktualny.id(), dzialId, uzytkownikId);
    }
}