package it.maurohobbyjava.tomee.hibernate.demo.resources;

import it.maurohobbyjava.tomee.hibernate.demo.dto.PersonaRequest;
import it.maurohobbyjava.tomee.hibernate.demo.dto.PersonaResponse;
import it.maurohobbyjava.tomee.hibernate.demo.entity.Persona;
import it.maurohobbyjava.tomee.hibernate.demo.exception.PersonaNotFoundException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;

@Path("/persone")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class PersonaResource {

    @PersistenceContext(unitName = "appPU")
    private EntityManager em;

    @GET
    public List<PersonaResponse> elenco() {
        return em.createQuery("SELECT p FROM Persona p ORDER BY p.id", Persona.class)
                .getResultList()
                .stream()
                .map(PersonaResponse::fromEntity)
                .toList();
    }

    @GET
    @Path("/{id}")
    public PersonaResponse trovaPerId(@PathParam("id") Long id) {
        Persona p = em.find(Persona.class, id);
        if (p == null) {
            throw new PersonaNotFoundException(id);
        }
        return PersonaResponse.fromEntity(p);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response crea(@Valid PersonaRequest req, @Context UriInfo uriInfo) {
        Persona nuova = new Persona(req.nome(), req.cognome());
        em.persist(nuova);
        em.flush();

        URI location = uriInfo.getAbsolutePathBuilder()
                .path(String.valueOf(nuova.getId()))
                .build();
        return Response.created(location)
                .entity(PersonaResponse.fromEntity(nuova))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public PersonaResponse aggiorna(@PathParam("id") Long id, @Valid PersonaRequest req) {
        Persona esistente = em.find(Persona.class, id);
        if (esistente == null) {
            throw new PersonaNotFoundException(id);
        }
        esistente.setNome(req.nome());
        esistente.setCognome(req.cognome());
        em.flush();
        return PersonaResponse.fromEntity(esistente);
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response elimina(@PathParam("id") Long id) {
        Persona esistente = em.find(Persona.class, id);
        if (esistente == null) {
            throw new PersonaNotFoundException(id);
        }
        em.remove(esistente);
        return Response.noContent().build();
    }
}