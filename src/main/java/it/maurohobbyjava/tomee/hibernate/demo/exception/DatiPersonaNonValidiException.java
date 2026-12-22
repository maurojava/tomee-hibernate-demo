package it.maurohobbyjava.tomee.hibernate.demo.exception;

public class DatiPersonaNonValidiException extends RuntimeException {

    public DatiPersonaNonValidiException(String message) {
        super(message);
    }
}