CREATE DATABASE IF NOT EXISTS gtics_ex2_prestamos CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS gtics_ex2_incidencias CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER IF NOT EXISTS 'gtics_ex2_local'@'%' IDENTIFIED BY 'gtics_var2_practica';
GRANT SELECT, INSERT, UPDATE, CREATE, REFERENCES ON gtics_ex2_prestamos.* TO 'gtics_ex2_local'@'%';
GRANT SELECT, INSERT, UPDATE, CREATE, REFERENCES ON gtics_ex2_incidencias.* TO 'gtics_ex2_local'@'%';
