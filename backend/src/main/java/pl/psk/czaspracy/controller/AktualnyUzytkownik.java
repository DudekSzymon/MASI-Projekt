package pl.psk.czaspracy.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import pl.psk.czaspracy.service.BladLogowaniaException;

/** Ustala id zalogowanego uzytkownika na podstawie tokenu JWT zapisanego w SecurityContext. */
@Component
public class AktualnyUzytkownik {

    public Long id() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof Long id)) {
            throw new BladLogowaniaException("Brak zalogowanego użytkownika.");
        }
        return id;
    }
}