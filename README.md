# tomee-hibernate-demo

Demo REST API in **Jakarta EE 10** eseguita su **Apache TomEE 10.3.0 (Plume)** con **Hibernate ORM 6.6.4.Final** forzato come provider JPA per la persistence unit `appPU`, database **H2 2.3.232** in-memory e logging SQL + binding parametri tramite `java.util.logging` (JUL).

## Stack Tecnologico
- **Java:** JDK 21 (`zulu21`)
- **Application Server:** Apache TomEE 10.3.0 Plume
- **JPA Provider:** Hibernate ORM `6.6.4.Final` (forzato via `persistence.xml` su `appPU` al posto del default EclipseLink)
- **Database:** H2 `2.3.232` (DataSource JTA `jdbc/h2MemDS`)
- **JTA Platform:** `org.apache.openejb.hibernate.OpenEJBJtaPlatform2`
- **Build:** Maven (`war`)

## Struttura Principale
- `src/main/resources/META-INF/persistence.xml`: configurazione `appPU` con provider `org.hibernate.jpa.HibernatePersistenceProvider`.
- `SchemaBootstrap`: singleton EJB di avvio che verifica/crea la tabella `PERSONE`.
- `PersoneBootstrap`: singleton EJB che popola i dati iniziali.
- `Persona`: entity JPA con `@DynamicUpdate` (aggiorna solo le colonne effettivamente modificate).
- `PersonaResource`: endpoint JAX-RS CRUD (`/resources/persone`).
- `GlobalExceptionMapper`: gestione centralizzata delle eccezioni REST (es. `404 Not Found` per `PersonaNotFoundException`, `400 Bad Request` per errori di validazione/JSON).

## Endpoint REST

Base URL locale:
`http://localhost:8080/tomee-hibernate-demo/resources/persone`

| Metodo | Percorso | Descrizione | Codici HTTP tipici |
|---|---|---|---|
| `GET` | `/resources/persone` | Restituisce l'elenco ordinato per `id` | `200 OK` |
| `GET` | `/resources/persone/{id}` | Restituisce la singola `Persona` | `200 OK`, `404 Not Found` |
| `POST` | `/resources/persone` | Crea una nuova `Persona` (con Bean Validation) | `201 Created`, `400 Bad Request` |
| `PUT` | `/resources/persone/{id}` | Aggiorna una `Persona` esistente (`@DynamicUpdate`) | `200 OK`, `400 Bad Request`, `404 Not Found` |
| `DELETE` | `/resources/persone/{id}` | Elimina una `Persona` per `id` | `204 No Content`, `404 Not Found` |

## Esempi di Test (`curl` su Windows `cmd.exe`)

### Lettura (`GET`)
```cmd
curl -i http://localhost:8080/tomee-hibernate-demo/resources/persone
curl -i http://localhost:8080/tomee-hibernate-demo/resources/persone/1