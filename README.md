# Library API

Ett REST API för ett bibliotekssystem byggt med Spring Boot.

## Tekniker
- Spring Boot 3.5.13
- Spring Data JPA
- H2 Database
- OpenAPI/Swagger
- Lombok

## Köra applikationen
Starta `LibraryApiApplication.java` och gå till:
- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 Console: http://localhost:8080/h2-console

## Del 5 – Skalbarhet (Reflektion)

### Vad händer vid hög belastning?
Vid hög belastning kommer många requests att köa upp mot servern.
Spring Boot hanterar requests i en trådpool – om alla trådar är
upptagna börjar requests att vänta eller få timeout.

### Var blir flaskhalsen?
Flaskhalsen är oftast databasen. Varje anrop till POST /api/v1/loans
kräver minst två databasanrop – ett för att hämta boken och ett för
att spara lånet. Vid många samtidiga användare blir detta en stor
belastning på databasen.

### Hur påverkar databasen?
Med optimistic locking (@Version) behöver databasen inte låsa rader
för varje transaktion. Istället försöker alla trådar samtidigt och
endast en lyckas – de andra får ett OptimisticLockException och
transaktionen rullas tillbaka. Detta är bättre än pessimistic locking
där varje tråd hade behövt vänta i kö, vilket skapar en flaskhals i
databasen vid hög belastning.

### När behövs caching?
Caching behövs när samma data läses ofta men ändras sällan. Till
exempel GET /api/v1/books – en boklista förändras inte varje sekund
men kan läsas tusentals gånger per minut. Med caching (t.ex. Redis)
kan vi svara direkt utan att träffa databasen, vilket minskar
belastningen drastiskt.