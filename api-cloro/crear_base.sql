-- Ejecutar UNA vez en MySQL Workbench (o en la consola: mysql -u root -p < crear_base.sql)
-- Las tablas NO se crean aquí: las crea Spring Boot solo al iniciar (ddl-auto=update).

CREATE DATABASE IF NOT EXISTS cloro_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Opcional: un usuario propio para la API en vez de root.
-- Si lo usan, cambien username y password en application.properties.
-- CREATE USER IF NOT EXISTS 'cloro'@'localhost' IDENTIFIED BY 'cloro123';
-- GRANT ALL PRIVILEGES ON cloro_db.* TO 'cloro'@'localhost';
-- FLUSH PRIVILEGES;
