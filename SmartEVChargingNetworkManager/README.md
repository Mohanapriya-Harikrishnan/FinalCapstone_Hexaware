# Smart EV Charging Network Manager

A console application for a company that runs EV charging stations in several cities.
Drivers register vehicles, search for compatible chargers, reserve a slot, charge and pay from a wallet.
Station operators manage stations and chargers and look at three business reports.

Built for the Hexaware capstone (Java track): **Java 21, MySQL 8, JDBC, Maven, JUnit 5**.

![Driver journey](docs/driver_journey.png)

## How to run it (VS Code)

1. Install JDK 21, Maven, MySQL Server and the **Extension Pack for Java** in VS Code.
2. Open the folder that contains `pom.xml` (File > Open Folder).
3. Create the database. In MySQL Workbench (or the `mysql` command line) run these files in order:
   1. `database/01_schema.sql`  (drops and recreates `ev_charging_db`, creates tables and the view)
   2. `database/02_sample_data.sql`
   3. `database/03_procedure.sql`  (stored procedure used by report R1)
   4. `database/04_reports.sql`  (optional: the three report queries on their own)
4. Open `src/main/resources/db.properties` and put your own MySQL username and password.
   (There is also `db.properties.example`. The real file is in `.gitignore` so the password is never pushed.)
5. Run the app: open `MainModule.java` and press Run, or in the terminal:
   ```
   mvn compile exec:java
   ```
6. Run the tests:
   ```
   mvn test
   ```
   The tests use a **separate** database called `ev_charging_test`. Put your MySQL password in
   `src/test/resources/db-test.properties`. The tests create and rebuild that database themselves,
   so your real data is never touched.

## Project structure

```
SmartEVChargingNetworkManager/
  pom.xml
  README.md
  database/                 schema, sample data, procedure and report scripts
  docs/                     ER diagram, architecture diagram and driver journey
  src/
    main/
      java/com/evcharging/
        main/               console menus and input handling
        config/             database properties reader and JDBC connection setup
        entity/             domain data classes, enums and report records
        dao/                JDBC DAOs and row mapping
        service/            business service contracts
          impl/             business rules and service orchestration
        exception/          base and domain-specific exceptions
        util/               validation, billing calculation and CSV export
        ai/                 chatbot and configurable AI integration
      resources/
        db.properties.example
        db.properties       local credentials; ignored by Git
    test/
      java/com/evcharging/  unit and MySQL-backed integration tests
      resources/
        db-test.properties  local test credentials; ignored by Git
```

`MainModule` is the presentation layer and depends on the aggregate service interface.
Services validate input and enforce business rules; DAOs own SQL and JDBC persistence;
entities represent data passed between those layers. `reserveCharger` and `endSession`
coordinate their DAOs over the same shared connection and preserve their transaction boundaries.
Database configuration and connection creation live in `config`; reusable validation, billing
calculations and CSV formatting live in `util`. The project uses core Java JDBC and Maven without
Spring, Hibernate or JPA.

![Architecture](docs/architecture.png)

## EV Smart Assistant

The main menu includes **EV Smart Assistant** for general EV questions, EV charging questions, and
an explanation of this application. Conversation history is kept in memory for the current assistant
visit and is cleared when the assistant exits or the user selects Clear conversation. The assistant
does not access the database, execute SQL, or read driver or other personal data. Do not send sensitive
information to an external AI provider.

The assistant uses Java `HttpClient` with an OpenAI-compatible Chat Completions endpoint. Configure
the provider in the shell before starting the application:

$env:EV_AI_API_KEY = ''
$env:EV_AI_API_URL = ''
$env:EV_AI_MODEL = 'gemini-3.5-flash-lite'
mvn compile exec:java
```

`EV_AI_API_URL`, `EV_AI_MODEL`, and `EV_AI_TIMEOUT_SECONDS` have defaults; `EV_AI_API_KEY` is required
to submit a question. Without a key, the assistant menu still opens and displays a setup message when
the user asks a question. The endpoint must support the OpenAI-compatible Chat Completions request
and response format. The API key is read from the environment and is never written to project files.

## Database design

Nine tables, third normal form. ER diagram: `docs/Er-diagram.png`.

| Table | Purpose |
|---|---|
| station, charger, connector_type | the network and what each charger plugs into |
| driver, vehicle | people and their cars (wallet balance is on the driver) |
| vehicle_connector | junction table: many-to-many between vehicle and connector type |
| reservation | booking of a charger for a time slot, with a status |
| charging_session | actual charging, one per reservation |
| invoice | one per session; stores the rate used so old bills never change |

* Constraints: primary keys, foreign keys, `UNIQUE` (email, registration number, station name + city,
  one session per reservation, one invoice per session), `NOT NULL`, and `CHECK` (positive power and rate,
  wallet never negative, end time after start time).
* View: `v_invoice_details` joins invoice, session, reservation, vehicle, driver, charger and station.
  Reports R2 and R3 read from it.
* Stored procedure: `sp_station_utilisation(from_date, to_date)` calculates R1 for any date range.
  Java calls it with a `CallableStatement`.
* Transactions: `reserveCharger` and `endSession` change data in more than one step, so they use
  `setAutoCommit(false)`, `commit()` and `rollback()`.
* Sample data: 5 stations, 5 connector types, 12 chargers, 6 drivers, 8 vehicles, 18 reservations,
  12 sessions and 12 invoices.

## Business rules and where they are enforced

| Rule | Where |
|---|---|
| BR1 no overlapping reservations on a charger | `ReservationServiceImpl.reserveCharger` (overlap query in `ReservationDao`), throws `ReservationOverlapException` |
| BR2 vehicle must support the charger's connector | `ReservationServiceImpl.reserveCharger` (connector lookup in `VehicleDao`), throws `IncompatibleConnectorException` |
| BR3 no reservation on a charger under maintenance | `ReservationServiceImpl` and `ChargingSessionServiceImpl`, throws `ChargerUnderMaintenanceException` |
| BR4 invoice cannot be settled if wallet is too low | `ChargingSessionServiceImpl.endSession`, throws `InsufficientBalanceException` and rolls back |

Reservation lifecycle: `REQUESTED -> CONFIRMED -> COMPLETED`, or `CANCELLED` before charging starts.
Invoice amount = energy (kWh) x charger rate, using `BigDecimal` rounded to 2 decimals (`BillingCalculator`).

## Menu

Main menu: Driver menu, Station operator menu, Exit.

* Driver: register driver, register vehicle, add connector, top up wallet, search chargers, reserve, confirm,
  cancel, my reservations, start session, end session and pay, wallet and invoices.
* Operator: add/update/remove station, view/search stations, add/update/remove charger, view chargers,
  report R1 utilisation, R2 revenue per city, R3 drivers ranked by energy, export invoices to CSV (optional extra).

Invalid input, missing records and broken rules print a message and return to the menu.
Dates are typed as `yyyy-MM-dd HH:mm`.

## Assumptions

* A reservation must start in the future. Charging can start any time after the reservation is confirmed
  (there is no hardware, so there is no check against the clock).
* Back-to-back slots are allowed (one ends at 10:00, the next starts at 10:00).
* Only `REQUESTED` and `CONFIRMED` reservations block a slot; cancelled and completed ones do not.
* The operator/driver enters the energy delivered, as the charger hardware is not simulated.
* Money is in rupees. The wallet is topped up from the menu (no real payment gateway).
* Utilisation % = minutes of completed reservations in the date range divided by
  (number of chargers x days x 1440 minutes). It measures booked time, not live telemetry.
* A charger's station and connector type do not change after it is created; power, rate and status can.
* Stations and chargers with history cannot be deleted (foreign keys stop it); set a charger to MAINTENANCE instead.
* No login: the user types a driver id. Authentication is outside the scope of this assignment.

## Tests

35 JUnit 5 tests: business rules BR1 to BR4 (allowed and rejected cases), lifecycle and invoice calculation with
different values, reports R1 to R3 against the sample data, not-found and duplicate cases, input validation,
CRUD, search, and the rollback behaviour when the wallet is too low.


