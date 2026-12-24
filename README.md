# tomee-hibernate-demo

Demo REST API in **Jakarta EE 10** eseguita su **Apache TomEE 10.3.0 (Plume)** con **Hibernate ORM 6.6.4.Final** forzato come provider JPA per la persistence unit `appPU`, database **H2 2.3.232** in-memory e logging SQL + binding parametri tramite `java.util.logging` (JUL).

## Stack Tecnologico
- **Java:** JDK 21 (`zulu21` in sviluppo, `tomee:10.3.0-jre21-alpine-plume` nel container)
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
```

## Deploy con Docker Compose (TomEE 10.3.0 Plume + Java 21)

Il servizio monta direttamente il `.war` generato da NetBeans in `target/` e si aggancia alla rete esterna di Nginx Proxy Manager (`proxy-net`).

### Prerequisiti
- Artefatto compilato con **Java 21** in `target/tomee-hibernate-demo.war` (es. *Clean and Build* in NetBeans).
- Rete esterna `proxy-net` già esistente sull'host (`docker network ls` per verificarla; se manca, `docker network create proxy-net`).
- File `.env` locale (opzionale, se decommenti `DB_URL`, `DB_USER`, `DB_PASSWORD`).

### `docker-compose.yml`
```yaml
services:
  tomee-hibernate-demo:
    image: tomee:10.3.0-jre21-alpine-plume
    container_name: tomee-hibernate-demo
    restart: unless-stopped
    volumes:
      - ./target/tomee-hibernate-demo.war:/usr/local/tomee/webapps/tomee-hibernate-demo.war:ro
    environment:
      JAVA_OPTS: "-Xmx320m -XX:MaxMetaspaceSize=160m"
      TZ: Europe/Rome
      APP_ERROR_VERBOSE: "false"
      #DB_URL: ${DB_URL:-jdbc:mariadb://mariadb:3306/persone_db}
      #DB_USER: ${DB_USER:-app_user}
      #DB_PASSWORD: ${DB_PASSWORD:?DB_PASSWORD obbligatoria}
    mem_limit: 640m
    mem_reservation: 200m
    networks:
      - proxy-net
      - db-net

networks:
  proxy-net:
    external: true
  db-net: {}
```

### Comandi operativi
```cmd
docker compose config
docker compose up -d --force-recreate
docker exec tomee-hibernate-demo java -version
docker stats --no-stream tomee-hibernate-demo
docker logs --tail 50 tomee-hibernate-demo
```