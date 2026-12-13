# Unit Registration System (Jakarta EE prototype)

A small multi-tier web application where students log in, view the units offered for a semester,
select up to eight units and confirm their registration. Confirmed registrations are stored in MySQL through JPA.

Built for Question One of the Enterprise Java assignment.

## Features

- Login with salted PBKDF2 password hashes
- Unit selection kept in a CDI `@SessionScoped` bean until the student confirms
- Maximum of eight units and no duplicate units, enforced in the service layer and again in the database
- One registration per student per semester, saved in a single JTA transaction
- Every `/student/*` page protected by a servlet filter, with a CSRF token on every form
- Parameterised JPQL queries only (no SQL built from strings)

## Technology

| Layer | Technology |
|---|---|
| Presentation | Servlets 6, JSP + JSTL 3, CDI `@SessionScoped` |
| Business | CDI `@ApplicationScoped` services, `@Transactional` (JTA) |
| Persistence | JPA 3.1 (`EntityManager`, JPQL) |
| Database | MySQL 8 |
| Platform | Jakarta EE 10, Java 17, Maven, Payara Server 6 |

## Project structure

```text
Java-EE-Online-Unit-Registration-System/
├── pom.xml                                       # Maven build: WAR packaging, Jakarta EE 10 API, JUnit 5
├── README.md
├── .gitignore
├── .devcontainer/
│   └── devcontainer.json                         # GitHub Codespaces environment
├── demo/
│   ├── postboot.asadmin                          # Creates the H2 data source for the demo
│   └── run-demo.sh                               # Runs the app on Payara Micro + H2
├── sql/
│   └── schema.sql                                # MySQL schema for reference
└── src/
    ├── main/
    │   ├── java/ke/ac/kwust/unitreg/
    │   │   ├── config/
    │   │   │   └── DataSeeder.java               # Demo students and units on first start
    │   │   ├── entity/                           # Persistence tier: JPA entities
    │   │   │   ├── Registration.java
    │   │   │   ├── Student.java
    │   │   │   └── Unit.java
    │   │   ├── repository/                       # Persistence tier: EntityManager + JPQL
    │   │   │   ├── RegistrationRepository.java
    │   │   │   ├── StudentRepository.java
    │   │   │   └── UnitRepository.java
    │   │   ├── security/
    │   │   │   ├── AuthFilter.java               # Guards /student/*, checks CSRF token
    │   │   │   └── PasswordHasher.java           # Salted PBKDF2 hashing
    │   │   ├── service/                          # Business tier
    │   │   │   ├── AuthService.java
    │   │   │   ├── RegistrationException.java
    │   │   │   ├── RegistrationRules.java        # 8-unit limit and duplicate check
    │   │   │   ├── RegistrationService.java      # @Transactional confirm
    │   │   │   └── UnitSelection.java            # @SessionScoped selection
    │   │   └── web/                              # Presentation tier: servlets
    │   │       ├── Flash.java
    │   │       ├── LoginServlet.java
    │   │       ├── LogoutServlet.java
    │   │       ├── Redirects.java                # Proxy-safe redirects
    │   │       ├── SummaryServlet.java
    │   │       └── UnitsServlet.java
    │   ├── resources/
    │   │   └── META-INF/
    │   │       └── persistence.xml               # Persistence unit unitregPU -> jdbc/unitregDS
    │   └── webapp/
    │       ├── index.jsp                         # Redirects to /login
    │       ├── css/
    │       │   └── style.css
    │       └── WEB-INF/
    │           ├── beans.xml
    │           ├── web.xml                       # Session, HTTPS and error-page config
    │           └── views/                        # Presentation tier: JSP pages
    │               ├── confirmed.jsp
    │               ├── error.jsp
    │               ├── footer.jspf
    │               ├── header.jspf
    │               ├── login.jsp
    │               ├── summary.jsp
    │               └── units.jsp
    └── test/
        └── java/ke/ac/kwust/unitreg/
            ├── security/
            │   └── PasswordHasherTest.java
            └── service/
                └── RegistrationRulesTest.java
```

## Run it in GitHub Codespaces (no installing)

Use this to see the real application running, for example to take screenshots.
It runs the same code on Payara Micro with an H2 database instead of MySQL.

1. On the repository page, click **Code**, open the **Codespaces** tab and click **Create codespace on main**.
2. When the editor has loaded, run this in its terminal:
   ```bash
   ./demo/run-demo.sh
   ```
3. Wait for the line saying Payara Micro is ready. Open the **Ports** tab, click the globe icon next to port 8080,
   and add `/unitreg/` to the end of the address.
4. Log in with `BIT/001/2024` and password `Student@2026`.

The demo copy turns off the HTTPS-only rule, because Codespaces already serves the page over HTTPS.
Data is kept in `/tmp/unitregdb` inside the codespace.

To see the saved rows for a screenshot, stop the server with Ctrl+C and run:

```bash
java -cp .demo-lib/h2.jar org.h2.tools.Shell -url jdbc:h2:/tmp/unitregdb -user sa -password sa \
  -sql "SELECT s.reg_no, r.semester, u.code, u.title FROM registrations r JOIN students s ON s.id = r.student_id JOIN registration_units ru ON ru.registration_id = r.id JOIN units u ON u.id = ru.unit_id ORDER BY u.code"
```

## Build and test

```bash
mvn clean package
```

This runs the eight JUnit tests and creates `target/unitreg.war`.

## Deploy to Payara Server 6

1. Create the database and user (run `sql/schema.sql` in MySQL, changing the password).
2. Add the MySQL driver to Payara:
   ```bash
   asadmin add-library mysql-connector-j-8.4.0.jar
   ```
3. Create the connection pool and the JDBC resource named in `persistence.xml`:
   ```bash
   asadmin create-jdbc-connection-pool \
     --datasourceclassname com.mysql.cj.jdbc.MysqlDataSource \
     --restype javax.sql.DataSource \
     --property user=unitreg:password=change-me:serverName=localhost:portNumber=3306:databaseName=unitreg:useSSL=false:allowPublicKeyRetrieval=true \
     unitregPool
   asadmin ping-connection-pool unitregPool
   asadmin create-jdbc-resource --connectionpoolid unitregPool jdbc/unitregDS
   ```
4. Deploy:
   ```bash
   asadmin deploy target/unitreg.war
   ```
5. Open **https://localhost:8181/unitreg/** and accept the self-signed certificate warning.
   The app requires HTTPS (see `web.xml`), so plain http://localhost:8080 redirects there.

The same WAR runs on WildFly 30+ or Open Liberty once a data source named `jdbc/unitregDS` is configured.

## Demo accounts

The first start inserts two students and twelve units for semester 2026/2027-S1.

| Registration number | Password |
|---|---|
| BIT/001/2024 | Student@2026 |
| BIT/002/2024 | Student@2026 |

## Things to try

1. Open `/unitreg/student/units` without logging in: you are sent to the login page.
2. Log in and add nine units: the ninth is refused with "You cannot register for more than 8 units."
3. Confirm, then check the database:
   ```sql
   SELECT * FROM registrations;
   SELECT * FROM registration_units;
   ```
4. Log out and log in again: the confirmed registration is shown and no new units can be added.
