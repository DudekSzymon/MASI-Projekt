package pl.psk.czaspracy.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.psk.czaspracy.dto.LogowanieRequest;
import pl.psk.czaspracy.dto.LogowanieResponse;
import pl.psk.czaspracy.service.AuthService;

/** REST API logowania uzytkownikow (UC01). */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService serwis;

    public AuthController(AuthService serwis) {
        this.serwis = serwis;
    }

    @PostMapping("/login")
    public LogowanieResponse zaloguj(@RequestBody LogowanieRequest dane) {
        return serwis.zaloguj(dane);
    }
}