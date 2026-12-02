# Security

Run development builds with fictional data and a dedicated local database account. The desktop client receives its JDBC URL, database username, and password from HMS_DB_URL, HMS_DB_USER, and HMS_DB_PASSWORD. Keep those values out of source, setup scripts, issue reports and screenshots. Use TLS with hostname verification where any database connection crosses a network.

Account enrollment stores a randomly salted PBKDF2-HMAC-SHA256 verifier with 600,000 rounds. The same sign-in screen supports reception and administration accounts. The enrollment command requires direct database insertion privileges. Use a separate authorized enrollment account and keep runtime credentials away from shared devices.

Reception and administration have in-process role checks. Read and write paths still run in a desktop process with reusable JDBC credentials. Treat the workstation and runtime database credentials as trusted. A multi-workstation deployment requires an authoritative backend authorization boundary.

Report security concerns through a private channel controlled by the repository owner. Include the affected build identifier and a redacted description. Omit real guest records and credentials.
