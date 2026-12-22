package it.maurohobbyjava.tomee.hibernate.demo.resources;

import it.maurohobbyjava.tomee.hibernate.demo.entity.Persona;
import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/persone")
@RequestScoped
public class PersonaResource {

    @PersistenceContext(unitName = "appPU")
    private EntityManager em;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Persona> elenco() {
        return em.createQuery("SELECT p FROM Persona p ORDER BY p.id", Persona.class)
                .getResultList();
    }
}