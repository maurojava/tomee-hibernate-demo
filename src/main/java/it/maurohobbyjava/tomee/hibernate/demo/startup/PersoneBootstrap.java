package it.maurohobbyjava.tomee.hibernate.demo.startup;

import it.maurohobbyjava.tomee.hibernate.demo.entity.Persona;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.DependsOn;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.logging.Logger;

@Singleton
@Startup
@DependsOn("SchemaBootstrap")
public class PersoneBootstrap {

    private static final Logger LOG = Logger.getLogger(PersoneBootstrap.class.getName());

    @PersistenceContext(unitName = "appPU")
    private EntityManager em;

    @PostConstruct
    public void seed() {
        Long count = em.createQuery("SELECT COUNT(p) FROM Persona p", Long.class)
                .getSingleResult();

        if (count == 0L) {
            List.of(
                new Persona("Mariolino", "Rossi"),
                new Persona("Giulia", "Bianchi"),
                new Persona("Luca", "Verdi")
            ).forEach(em::persist);
            LOG.info("Inserite 3 righe iniziali in PERSONE.");
        }
    }
}