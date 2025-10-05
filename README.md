# Training Service - Strava Integrasjon

En applikasjon for å hente og vise treningsdata fra Strava. Bygget med Java Spring Boot backend og React frontend.

## Funksjoner

- 🏃 Hent løpe- og sykkeldata fra Strava
- 📊 Vis detaljert statistikk for hver økt
- 🔍 Filtrer aktiviteter etter type (løping/sykling)
- 💾 Lagre data lokalt i database
- 🔄 Synkroniser med Strava når du vil

## Teknologi

**Backend:**
- Java 17
- Spring Boot 3.2
- H2 Database (embedded)
- Maven

**Frontend:**
- React 18
- Vite
- Vanilla CSS

## Forutsetninger

- Java 17 eller høyere
- Maven 3.6+
- Node.js 18+ og npm
- Strava konto og API credentials

## Oppsett

### 1. Opprett Strava API Application

1. Gå til https://www.strava.com/settings/api
2. Opprett en ny applikasjon
3. Sett **Authorization Callback Domain** til `localhost`
4. Noter ned **Client ID** og **Client Secret**

### 2. Konfigurer Backend

Opprett en fil `backend/src/main/resources/application-local.properties` eller sett miljøvariabler:

```properties
STRAVA_CLIENT_ID=<din_client_id>
STRAVA_CLIENT_SECRET=<din_client_secret>
```

Eller sett miljøvariabler i terminalen:

```bash
export STRAVA_CLIENT_ID=<din_client_id>
export STRAVA_CLIENT_SECRET=<din_client_secret>
```

### 3. Installer Dependencies

**Backend:**
```bash
cd backend
mvn clean install
```

**Frontend:**
```bash
cd frontend
npm install
```

## Kjøre Applikasjonen

### Start Backend

```bash
cd backend
mvn spring-boot:run
```

Backend kjører på http://localhost:8080

### Start Frontend

I et nytt terminalvindu:

```bash
cd frontend
npm run dev
```

Frontend kjører på http://localhost:3000

## Bruk

1. Åpne nettleseren og gå til http://localhost:3000
2. Klikk på "Koble til Strava"
3. Logg inn med Strava-kontoen din og godkjenn tilgangen
4. Du blir sendt tilbake til appen og data synkroniseres automatisk
5. Se dine treningsøkter med detaljert statistikk
6. Bruk filterknappene for å se bare løping eller sykling
7. Klikk "Synkroniser fra Strava" for å hente nye aktiviteter

## API Endpoints

### Autentisering

- `GET /api/auth/config` - Hent Strava client ID
- `POST /api/auth/exchange-token` - Bytt authorization code til access token

### Aktiviteter

- `GET /api/activities` - Hent alle aktiviteter
- `GET /api/activities/type/{type}` - Hent aktiviteter av en bestemt type (Run, Ride)
- `POST /api/activities/sync` - Synkroniser aktiviteter fra Strava

## Database

Applikasjonen bruker H2 embedded database. Data lagres i `backend/data/trainingdb.mv.db`.

For å se databasen under kjøring:
1. Gå til http://localhost:8080/h2-console
2. JDBC URL: `jdbc:h2:file:./data/trainingdb`
3. Username: `sa`
4. Password: (la stå tom)

## Prosjektstruktur

```
training-service/
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/no/training/service/
│   │       │   ├── TrainingServiceApplication.java
│   │       │   ├── config/
│   │       │   │   └── CorsConfig.java
│   │       │   ├── controller/
│   │       │   │   ├── ActivityController.java
│   │       │   │   └── StravaOAuthController.java
│   │       │   ├── model/
│   │       │   │   └── Activity.java
│   │       │   ├── repository/
│   │       │   │   └── ActivityRepository.java
│   │       │   └── service/
│   │       │       └── StravaService.java
│   │       └── resources/
│   │           └── application.properties
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── App.jsx
│   │   ├── main.jsx
│   │   └── index.css
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
└── README.md
```

## Utvikling

### Legge til flere datafelter

1. Legg til felt i `Activity.java` entity
2. Oppdater `StravaService.parseActivity()` for å parse de nye feltene
3. Oppdater frontend for å vise de nye dataene

### Bytte til PostgreSQL

1. Oppdater `pom.xml` med PostgreSQL driver
2. Endre `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/trainingdb
spring.datasource.username=postgres
spring.datasource.password=<ditt_passord>
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

## Feilsøking

**Problem:** Backend starter ikke
- Sjekk at Java 17+ er installert: `java -version`
- Sjekk at port 8080 er ledig

**Problem:** Frontend kan ikke koble til backend
- Sjekk at backend kjører på port 8080
- Sjekk CORS-konfigurasjonen i `CorsConfig.java`

**Problem:** Strava autentisering feiler
- Sjekk at Client ID og Secret er riktig konfigurert
- Sjekk at callback domain er satt til `localhost` i Strava API settings
- Sjekk at du bruker riktig redirect URI

## Lisens

Dette er et demo-prosjekt for læring og utvikling.

## Ressurser

- [Strava API Documentation](https://developers.strava.com/docs/reference/)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [React Documentation](https://react.dev/)
- [Vite Documentation](https://vitejs.dev/)
