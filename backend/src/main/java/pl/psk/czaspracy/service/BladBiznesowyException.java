package pl.psk.czaspracy.service;

public class BladBiznesowyException extends RuntimeException {

    public BladBiznesowyException(String komunikat) {
        super(komunikat);
    }
}
