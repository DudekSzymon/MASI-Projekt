package pl.psk.czaspracy.service;

public class BrakUprawnienException extends RuntimeException {

    public BrakUprawnienException(String komunikat) {
        super(komunikat);
    }
}
