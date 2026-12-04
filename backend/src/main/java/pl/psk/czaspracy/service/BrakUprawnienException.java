package pl.psk.czaspracy.service;

/** Uzytkownik nie ma roli lub dostepu wymaganego do operacji. Zwracany jako HTTP 403. */
public class BrakUprawnienException extends RuntimeException {

    public BrakUprawnienException(String komunikat) {
        super(komunikat);
    }
}
