package pl.psk.czaspracy.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.psk.czaspracy.service.BladBiznesowyException;
import pl.psk.czaspracy.service.BladLogowaniaException;
import pl.psk.czaspracy.service.BrakUprawnienException;
import pl.psk.czaspracy.service.NieZnalezionoException;

import java.util.Map;

/** Zamienia wyjatki z serwisow na odpowiedzi HTTP z czytelnym komunikatem. */
@RestControllerAdvice
public class ObslugaBledow {

    @ExceptionHandler(BladLogowaniaException.class)
    public ResponseEntity<Object> bladLogowania(BladLogowaniaException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("blad", e.getMessage()));
    }

    @ExceptionHandler(BladBiznesowyException.class)
    public ResponseEntity<Object> bladBiznesowy(BladBiznesowyException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("blad", e.getMessage()));
    }

    @ExceptionHandler(BrakUprawnienException.class)
    public ResponseEntity<Object> brakUprawnien(BrakUprawnienException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("blad", e.getMessage()));
    }

    @ExceptionHandler(NieZnalezionoException.class)
    public ResponseEntity<Object> nieZnaleziono(NieZnalezionoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("blad", e.getMessage()));
    }
}