``` 
SET FOREIGN_KEY_CHECKS = 1;
-- =====================================================================
-- END OF SCHEMA
-- =====================================================================

CREATE DATABASE appdb
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_as_ci;

use appdb

CREATE TABLE users (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  email VARCHAR(254) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_ci NOT NULL,
  -- other columns...
  UNIQUE KEY ux_users_email (email) -- optional, enforces case-insensitive, accent-sensitive uniqueness
) ENGINE=InnoDB;

-- Ensure the client/session uses Unicode 9.0 collation behavior
SET NAMES utf8mb4 COLLATE utf8mb4_0900_as_ci;

-- Sample seed data (case-insensitive, accent-sensitive)
INSERT INTO users (email) VALUES
  -- Pair from your requirement: plain vs accented, both allowed
  ('jose.garcia@foo.com'),
  ('josè.garcia@foo.com'),

  -- Spanish variants
  ('josé.garcia@foo.com'),
  ('maria.fernandez@ejemplo.es'),
  ('maría.fernández@ejemplo.es'),
  ('iñigo.montoya@navarra.es'),
  ('gustavo.pena@empresa.mx'),
  ('gustavo.peña@empresa.mx'),
  ('luis.suarez@uruguay.uy'),
  ('luis.suárez@uruguay.uy'),
  ('cristina.nino@colombia.co'),
  ('cristina.niño@colombia.co'),
  ('raul.benitez@barcelona.es'),
  ('raúl.benítez@barcelona.es'),

  -- German variants
  ('jorg.schneider@beispiel.de'),
  ('jörg.schneider@beispiel.de'),
  ('franziska.muller@beispiel.de'),
  ('franziska.müller@beispiel.de'),
  ('andreas.schon@beispiel.de'),
  ('andreas.schön@beispiel.de'),
  ('sabine.strasse@beispiel.de'),
  ('sabine.straße@beispiel.de');

-- This would FAIL (duplicate by case under *_as_ci collation):
-- INSERT INTO users (email) VALUES ('JOSE.GARCIA@FOO.COM');

SELECT * FROM users WHERE email = 'JOSE.GARCIA@FOO.COM';

SELECT * FROM users WHERE email = 'josè.garcia@foo.com';

SELECT * FROM users
WHERE email LIKE 'jose.%'  -- finds jose.* but not josè.*

SELECT * FROM users
WHERE email COLLATE utf8mb4_0900_ai_ci = 'josé.garcia@foo.com';

SELECT * FROM users
WHERE BINARY email = 'Jose.Garcia@foo.com';


```

# List of Sensitive Credentials

``` 
- 1. Local Admin Password
- 2. Local MaActive Realm Admin Password
- 3. Client Secrets in the application.yml
- 4. keystore files (*.jks) files under src/main/resources folder to Sign JwT Tokens and handle SAML 2.0 SSO
- 5. Startup Time commissioning of BCFIPS Library ahead of Java JCE Providers and setting Cryptograophy mode to only use BCFIPS
- 6. Including the right gradle dependencies for BCFIPS
```