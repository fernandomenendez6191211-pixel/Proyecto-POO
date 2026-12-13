-- =====================================================================
-- OPCIONAL: preparar MySQL 8.x para el proyecto.
-- Ejecutar como root, por ejemplo:
--   mysql -u root -p < db/mysql-setup.sql
-- Luego:
--   mysql -u adaptive_app -p adaptive_poo < db/schema.sql
--   mysql -u adaptive_app -p adaptive_poo < db/seed.sql
-- y copiar .env.example a .env con DB_URL de MySQL.
-- IMPORTANTE: cambie la clave antes de ejecutarlo y NO suba .env a GitHub.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS adaptive_poo
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'adaptive_app'@'localhost' IDENTIFIED BY 'CAMBIE_ESTA_CLAVE';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
    ON adaptive_poo.* TO 'adaptive_app'@'localhost';
FLUSH PRIVILEGES;
