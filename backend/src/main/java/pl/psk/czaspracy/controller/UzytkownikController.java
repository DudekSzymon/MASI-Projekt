package pl.psk.czaspracy.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.psk.czaspracy.dto.EdytujUzytkownikaRequest;
import pl.psk.czaspracy.dto.UtworzUzytkownikaRequest;
import pl.psk.czaspracy.dto.UzytkownikDto;
import pl.psk.czaspracy.service.UzytkownikService;

import java.util.List;

/** REST API zarzadzania kontami uzytkownikow (UC10). */
@RestController
@RequestMapping("/api/uzytkownicy")
public class UzytkownikController {

    private final UzytkownikService serwis;
    private final AktualnyUzytkownik aktualny;

    public UzytkownikController(UzytkownikService serwis, AktualnyUzytkownik aktualny) {
        this.serwis = serwis;
        this.aktualny = aktualny;
    }

    @GetMapping
    public List<UzytkownikDto> lista() {
        return serwis.listaUzytkownikow();
    }

    @GetMapping("/{id}")
    public UzytkownikDto pobierz(@PathVariable Long id) {
        return serwis.pobierzUzytkownika(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UzytkownikDto utworz(@RequestBody UtworzUzytkownikaRequest dane) {
        return serwis.utworzUzytkownika(aktualny.id(), dane);
    }

    @PutMapping("/{id}")
    public UzytkownikDto edytuj(@PathVariable Long id, @RequestBody EdytujUzytkownikaRequest dane) {
        return serwis.edytujUzytkownika(aktualny.id(), id, dane);
    }

    @PostMapping("/{id}/zablokuj")
    public UzytkownikDto zablokuj(@PathVariable Long id) {
        return serwis.zablokujKonto(aktualny.id(), id);
    }

    @PostMapping("/{id}/odblokuj")
    public UzytkownikDto odblokuj(@PathVariable Long id) {
        return serwis.odblokujKonto(aktualny.id(), id);
    }
}