package pl.psk.czaspracy.service;

public class NieZnalezionoException extends RuntimeException {

    public NieZnalezionoException(String komunikat) {
        super(komunikat);
    }
}
