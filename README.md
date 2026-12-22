# tomee-hibernate-demo

Demo di un servizio REST CRUD in **Jakarta EE 10** eseguito su **Apache TomEE Plume 10.3.0**, utilizzando **Hibernate ORM 6.6.4.Final** come provider JPA al posto del provider predefinito del server (EclipseLink), con database **H2 in-memory**, transazioni **JTA** e DTO realizzati con **`record` Java 21**.

## Stack Tecnologico

- **Java:** 21 (Azul Zulu 21)
- **Server:** Apache TomEE Plume 10.3.0 (Apache Tomcat 10.1.61)
- **Specifiche:** Jakarta EE 10 (JAX-RS / CXF-RS, JPA, EJB Singleton, CDI / OpenWebBeans, JTA, JSON-B / Johnzon)
- **JPA Provider:** Hibernate ORM `6.6.4.Final` (configurato su `appPU` tramite `org.hibernate.jpa.HibernatePersistenceProvider`)
- **Database:** H2 `2.3.232` (in-memory)

## Architettura del Progetto

1. **Bootstrap all'avvio (`@Singleton @Startup`):**
   - `SchemaBootstrap`: verifica/inizializza la tabella `PERSONE` su `appPU`.
   - `PersoneBootstrap`: utilizza `@DependsOn` su `SchemaBootstrap` per assicurarsi che lo schema esista prima di eseguire il seeding di 3 record iniziali (`Mario Rossi`, `Giulia Bianchi`, `Luca Verdi`).
2. **Persistenza e Transazioni:**
   - La persistence unit `appPU` è gestita via **JTA** con `OpenEJBJtaPlatform2`.
   - Le operazioni di scrittura (`POST` e `PUT`) su `PersonaResource` sono annotate con `@Transactional` per delegare apertura e commit della transazione al container.
   - Gli aggiornamenti sfruttano il *dirty checking* di JPA/Hibernate (con supporto opzionale a `@DynamicUpdate`).
3. **API REST & DTO:**
   - `JakartaRestConfiguration` espone l'applicazione sotto il path `/resources`.
   - `PersonaResource` utilizza **DTO Java 21 `record`** (`PersonaRequest` e `PersonaResponse`) per disaccoppiare il contratto JSON dall'entità JPA `Persona`.
   - La serializzazione/deserializzazione JSON è gestita da **JSON-B** (`TomEEJsonbProvider` / Johnzon).

## Prerequisiti e Configurazione Server

- **JDK 21** installato e configurato.
- **Apache TomEE Plume 10.3.0** (su `CATALINA_BASE` / `tomee.xml` configurato con il `DataSource` `jdbc/h2MemDS` per H2).
- **Apache Maven** per la build del progetto.

## Build e Deploy

Compila il progetto con Maven:

```bash
mvn clean package