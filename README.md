# Theater Booking Application (Kotlin, Spring Boot & JPA)

Detta är en webbapplikation byggd med Kotlin, Spring Boot, Spring MVC, Thymeleaf, Spring Data JPA och en H2-databas som sak kunna hantera och kontrollera lediga platser i en teater.

## Verktyg och versioner
* **Java:** JDK 21
* **Kotlin:** 2.4.21
* **Spring Boot:** 4.2.0
* **Byggverktyg:** Maven (Maven Wrapper)
* **Databas:** H2 (filbaserad databas `./theater`)

## Starta applikationen
1. Börja först med att Klona eller hämta projektet till en mapp.
2. Öppna en terminal i projektets rotkatalog.
3. Starta applikationen med Maven skriptet:
   * **Windows:**
     ```bash
     .\mvnw.cmd spring-boot:run
     ```
   * **macOS / Linux:**
     ```bash
     ./mvnw spring-boot:run
     ```
4. Applikationen startar på `http://localhost:8080`.

## Testa funktionaliteten
1. **Initiera databasen med platser:**
   Öppna `http://localhost:8080/bootstrap` i webbläsaren. Detta skapar teaterns platser och sparar dem i H2-databasen.
2. **Kontrollera platstillgänglighet:**
   Gå till startsidan `http://localhost:8080/`, välj en rad samt ett platsnummer i formuläret och skicka för att se om platsen är ledig eller om den inte existerar.
3. **Inspektera databasen i H2 Console:**
   * Öppna `http://localhost:8080/h2-console`.
   * Anslut med:
     * **Driver Class:** `org.h2.Driver`
     * **JDBC URL:** `jdbc:h2:file:./theater`
     * **User Name:** `sa`
     * **Password:** *(lämna tomt)*
   * Kör SQL-frågan `SELECT * FROM SEATS;` för att se alla sparade platser och deras genererade ID:n.
