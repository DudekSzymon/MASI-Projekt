package pl.psk.czaspracy.service;

/** Niepoprawne dane logowania lub brak aktywnej sesji. Zwracany jako HTTP 401. */
public class BladLogowaniaException extends RuntimeException {

    public BladLogowaniaException(String komunikat) {
        super(komunikat);
    }
}