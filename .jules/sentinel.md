## 2024-07-17 - Hardcoded Google App Password in MailSender
**Vulnerability:** A hardcoded email address ("noreply.akkikushi@gmail.com") and App Password ("lvpunrzehsiflslo") were found in `src/main/java/misc/MailSender.java` used to authenticate to Gmail's SMTP server.
**Learning:** Hardcoding credentials in source code exposes them to anyone with access to the repository, leading to potential unauthorized use of the email account and further security breaches. This is a critical security vulnerability.
**Prevention:** Always use environment variables or a secure secret management system to handle sensitive credentials. Never commit passwords or API keys to version control.
