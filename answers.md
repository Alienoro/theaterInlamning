# Svar på frågor – Kotlin Spring Boot & JPA

## Del 1: Kotlin och Spring Boot

### 1. MainController och Spring MVC

#### Syftet med MainController och hur den samverkar med resten
`MainController` är den som tar emot anrop när någon går in på sidan eller skickar ett formulär i appen, och bestämmer vilken sida som ska visas. Den gör inte allt själv utan skickar vidare jobb till tjänsterna.

* **Modellen (`Model`):** Den är som en påse med saker som controllern skickar till vyn. Med `model.addAttribute("bean", bean)` kan HTML-sidan komma åt `CheckAvailabilityBackingBean`.
* **Vyn (`Thymeleaf`):** När controllern returnerar `"seatBooking"` så letar Thymeleaf upp `seatBooking.html`, fyller i värdena från modellen och skickar en färdig webbsida till användaren.
* **`TheaterService` och `BookingService`:** `TheaterService` håller koll på platserna i teatern och hjälper till att hitta rätt plats, `BookingService` kollar om en plats är ledig eller bokad. Controllern sätter ihop det här med webbsidan.

#### Vad som händer när man skickar formuläret för att kolla en plats
1. Man väljer rad och platsnummer och skickar formuläret (`POST` till `/checkAvailability`).
2. Spring binder det man valt till `CheckAvailabilityBackingBean` (`@ModelAttribute("bean")`).
3. Controllern söker upp platsen via `theaterService.find(bean.selectedSeatNum, bean.selectedSeatRow)`.
4. Finns inte platsen står det i `bean.result` att den inte finns. Finns den kollar `bookingService.isSeatFree(selectedSeat)` om den är ledig, och så får man tillbaka ett svar om ledig eller bokad i `bean.result`.
5. `bean` läggs in i modellen igen och `"seatBooking"` returneras så man ser resultatet på sidan.

---

### 2. Kotlin jämfört med Java

Tre saker som är smidiga med Kotlin i Spring Boot jämfört med Java:

1. **Fånga upp `null`-fall i förväg:** Kotlin hjälper till att hantera lägen där något saknas (som när en plats inte går att hitta) så att appen inte bara kraschar mitt i körningen.
2. **Renare konstruktorer:** Det blir mindre extra kod eftersom tjänster som `TheaterService` och `BookingService` kan skickas in direkt i `MainController`.
3. **Smidigare `when`:** Det känns mer naturligt och lättare att läsa än långa `if-else`-kedjor när man till exempel ska räkna ut pris och beskrivning för en plats i `TheaterService`.
---

### 3. Förbättra `find()`-funktionen

#### a. Problem med den första versionen
Om man söker i listan med en metod som kräver att det finns en träff så kastas `NoSuchElementException` när någon skriver in en rad eller ett platsnummer som inte existerar. Istället för att få ett tydligt svar på sidan så kraschar förfrågan och det blir ett 500-fel.

#### b. Ny `find()` som kan returnera `null`
Genom att ändra returtypen så att funktionen kan ge `null` istället när ingen plats matchar slipper man att appen kraschar och man kan då hantera det i koden med:

```kotlin
fun find(num: Int, row: Char): Seat? =
    seats.firstOrNull { it.row == row && it.num == num }
```

#### c. Vad som påverkas i koden
När `find()` kan returnera `null` påverkas framför allt `checkAvailability()` i `MainController`. Eftersom resultatet inte längre alltid är en garanterad plats måste man kolla om platsen hittades innan man skickar den vidare för bokningskollen.

#### d. Uppdaterad kod i `MainController`
```kotlin
@PostMapping("/checkAvailability")
fun checkAvailability(
    @ModelAttribute("bean") bean: CheckAvailabilityBackingBean,
    model: Model
): String {
    val selectedSeat = theaterService.find(bean.selectedSeatNum, bean.selectedSeatRow)

    if (selectedSeat == null) {
        bean.result = "Seat ${bean.selectedSeatRow}-${bean.selectedSeatNum} does not exist."
    } else {
        val isFree = bookingService.isSeatFree(selectedSeat)
        bean.result = if (isFree) {
            "$selectedSeat is available."
        } else {
            "Sorry, $selectedSeat is already booked."
        }
    }

    model.addAttribute("bean", bean)
    return "seatBooking"
}
```

---

## Del 2: Kotlin JPA-övningar

### 1. Seat och SeatRepository

#### Roll och hur de funkar med Hibernate och databasen
* **`Seat`:** Är entiteten (`@Entity`) som motsvarar en plats och en rad i tabellen `SEATS`, där fälten blir kolumner.
* **`SeatRepository`:** Är ett interface som ärver från `JpaRepository<Seat, Long>` och ger färdiga metoder för att spara och hämta platser utan att man behöver skriva SQL själv för enkla grejer.

Hibernate ligger bakom kulisserna och fixar kopplingen mellan Kotlin-koden och H2-databasen. När appen startar skapar/uppdaterar Hibernate tabellen utifrån `Seat` (`ddl-auto=update`), och när vi anropar metoder på `SeatRepository` översätts det till SQL som körs mot H2.

---

### 2. Nullsäkerhet i Kotlin och JPA

- **Nullable vs non-nullable:** `Int` kan aldrig vara `null`, medan `Long?` eller `Seat?` med frågetecken betyder att värdet också kan vara `null`.
- **Varför ID kan behöva vara `null`:** Innan en ny plats har sparats i databasen har den inget ID ännu. Då är det smidigt att låta ID:t börja som `null` tills databasen skapar ett eget ID när platsen sparas.
- **Hur man hanterar `null`:** Man kan börja med en enkel `if`-koll för att se om värdet är `null`, och om det inte är det så förstår Kotlin i nästa steg att det faktiskt finns ett värde där. Man kan också använda säkra anrop eller ange ett reservvärde om något saknas.

---

### 3. Skapa initial data (`createInitialData()`)

1. **Varifrån kommer datan?** Från `TheaterService` (listan med platser som skapats där).
2. **Vad gör `seatRepository.saveAll()`?** Den tar emot hela listan med `Seat`-objekt och skickar den vidare för att sparas via repositoryt.
3. **Hur sparas det i databasen?** Hibernate kör `INSERT`-frågor mot H2-databasen för platserna och databasen ger varje rad ett eget `ID`.
4. **Vad händer när `homePage(model)` anropas?** Den fixar en ny `CheckAvailabilityBackingBean` i modellen och returnerar `"seatBooking"`, så man hamnar på bokningssidan igen när platserna är inlagda.

---

### 4. Hämta platser från databasen

Exempel i `SeatRepository` för att hämta alla platser på en viss rad:

```kotlin
package se.yrgo.theater.data

import org.springframework.data.jpa.repository.JpaRepository
import se.yrgo.theater.domain.Seat

interface SeatRepository : JpaRepository<Seat, Long> {
    fun findByRow(row: Char): List<Seat>
}
```

Spring Data JPA läser namnet `findByRow` och förstår att det ska bli en sökning på `row` (`findBy` + `Row`). Sen mappas det mot kolumnen i databasen (hos oss `seat_row` via `@Column(name = "seat_row")`, eftersom `row` är ett reserverat ord i H2).

---

### 5. Vanlig klass eller `data class`?

Det är oftast bättre med en vanlig `class` än en `data class` för en JPA-entitet:

1. **Jämförelser och hashvärden:** En `data class` bygger sin logik för likhet och hashvärde på alla egenskaper, inklusive ID:t. När ett objekt sparas i databasen och får ett ID ändras värdet, vilket kan ställa till det i samlingar och när Hibernate ska hålla koll på entiteten.
2. **Textutskrift och kopiering:** Den automatiska textutskriften tar med alla fält, vilket kan ge problem om man lägger till kopplingar mellan entiteter senare, och kopieringsfunktionen gör det enkelt att råka få kopior med samma ID.

---

### 6. Databasgenererade ID:n

1. **Vad `@Id` och `@GeneratedValue` gör:** `@Id` markerar fältet som primärnyckel i tabellen, och `@GeneratedValue` talar om att databasen själv ska skapa ID:t när en ny rad läggs till i stället för att vi behöver skriva in det manuellt.
2. **När ID:t får sitt värde:** Det händer när raden sparas i databasen (till exempel när `saveAll` körs och en `INSERT` görs), för först då skapas själva posten i tabellen.
3. **Varför fältet kan vara `Long? = null`:** Innan en plats har sparats i databasen finns det inget ID än, så det är smidigt att låta det börja som `null` tills databasen sätter ett värde.
