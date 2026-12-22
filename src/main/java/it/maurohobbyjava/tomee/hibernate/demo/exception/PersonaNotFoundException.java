package it.maurohobbyjava.tomee.hibernate.demo.exception;

public class PersonaNotFoundException extends RuntimeException {

    private final Long id;

    public PersonaNotFoundException(Long id) {
        super("Persona non trovata con id: " + id);
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}