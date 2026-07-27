## 2024-05-18 - [Fix SQL injection in password recovery]
**Vulnerability:** SQL Injection in `RecuperaPasswordControl.java` due to using string concatenation for SQL queries (`DBMSBoundary.getQuery`).
**Learning:** Legacy utility methods (`getQuery`/`updateQuery`) in `DBMSBoundary` encourage SQL injection. The password recovery feature was directly interpolating user-provided inputs (`nome`, `cognome`, `matricola`, `pin`) into queries, creating a severe authentication bypass risk.
**Prevention:** Always use `PreparedStatement` with parameterized queries instead of string concatenation. Access the connection directly using `DBMSBoundary.getConnection()`. Do not wrap the static `Connection` object in a `try-with-resources` block.
