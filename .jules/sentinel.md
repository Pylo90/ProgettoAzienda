## 2024-07-19 - Fix SQL injection in authentication

**Vulnerability:**
Critical SQL Injection auth bypass in `LoginControl.java`. The `matricola` (id) and `email` fields were directly concatenated into the SQL query without any sanitization or parameterization: `DBMSBoundary.getQuery("SELECT ... FROM Impiegato WHERE matricola = '" + mat + "' AND email = '" + email + "'")`. An attacker could easily bypass authentication by providing a crafted payload like `' OR '1'='1`.

**Learning:**
The custom database wrapper `DBMSBoundary.java` exposed only `getQuery` and `updateQuery` which take raw SQL strings as input. The underlying `Connection` object was private (`private static Connection getConnection()`). This architecture forced developers to construct queries by concatenating strings in the controllers, systematically causing SQL injection vulnerabilities across the application.

**Prevention:**
To prevent SQL injection systematically, the database connection access was opened up (`public static Connection getConnection()`) allowing the controllers to directly construct and execute `java.sql.PreparedStatement` using parameterized inputs. All developers must use `PreparedStatement` instead of concatenating strings for user input.