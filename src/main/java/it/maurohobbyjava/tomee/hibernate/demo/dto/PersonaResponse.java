package it.maurohobbyjava.tomee.hibernate.demo.dto;

import it.maurohobbyjava.tomee.hibernate.demo.entity.Persona;

public record PersonaResponse(Long id, String nome, String cognome) {

    public static PersonaResponse fromEntity(Persona p) {
        return new PersonaResponse(p.getId(), p.getNome(), p.getCognome());
    }
}