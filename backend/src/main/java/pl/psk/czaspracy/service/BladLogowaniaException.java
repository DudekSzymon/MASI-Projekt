package pl.psk.czaspracy.service;

public class BladLogowaniaException extends RuntimeException {

    public BladLogowaniaException(String komunikat) {
        super(komunikat);
    }
}