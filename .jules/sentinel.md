## 2026-07-20 - Legacy SQL method using raw string concatenation
**Vulnerability:** A SQL Injection vulnerability was present in the authentication login endpoint `LoginControl.dataSubmit` due to the use of a legacy `getQuery` method taking raw string concatenated SQL queries (`"SELECT COUNT(matricola), psw, nome, cognome, matricola, email, tel, propic, livello FROM Impiegato WHERE matricola = '" + mat + "' AND email = '" + email + "'"`).
**Learning:** The legacy `DBMSBoundary.getQuery()` and `DBMSBoundary.updateQuery()` methods are inherently unsafe for any queries incorporating user inputs, as they rely entirely on string concatenation and do not support parameterization.
**Prevention:** All queries involving user input must use parameterized queries via `java.sql.PreparedStatement`. For this, `DBMSBoundary.getConnection()` was made public, allowing controllers to establish connections and safely construct parameterized queries.
## 2026-07-28 - Fix SQL Injection in Password Recovery Routine
**Vulnerability:** A SQL Injection vulnerability existed in the `RecuperaPasswordControl.submitForm` method where user inputs (`nome`, `cognome`, `pin`, `matricola`) were directly concatenated into queries passed to `DBMSBoundary.getQuery()` and `DBMSBoundary.updateQuery()`.
**Learning:** Legacy methods like `DBMSBoundary.getQuery()` and `DBMSBoundary.updateQuery()` are unsafe for processing user inputs as they inherently use string concatenation. A secure approach requires switching to `DBMSBoundary.getConnection()` and utilizing `PreparedStatement` with parameters.
**Prevention:** Avoid string concatenation for SQL queries using user input. When addressing this in legacy codebases, replace the legacy methods with manual `Connection` retrieval (not closing the shared connection) and use try-with-resources on the `PreparedStatement` and `ResultSet` to ensure parameterized query safety without resource leaks.

## 2023-08-12 - [SQL Injection Fix in Password Change]
**Vulnerability:** String concatenation used in SQL UPDATE query for password change.
**Learning:** Even internal identifier updates must use parameterized queries to avoid potential injection paths and comply with defense-in-depth.
**Prevention:** Use `DBMSBoundary.getConnection().prepareStatement` for all new/modified SQL updates.
