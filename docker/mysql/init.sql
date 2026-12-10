-- Exécuté une seule fois, à la première création du conteneur MySQL (volume vide).
-- Une base par micro-service (database per service) + un utilisateur applicatif dédié.
CREATE DATABASE IF NOT EXISTS auth_db     CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS car_db      CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS customer_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS rental_db   CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'carrental'@'%' IDENTIFIED BY 'carrental';
GRANT ALL PRIVILEGES ON auth_db.*     TO 'carrental'@'%';
GRANT ALL PRIVILEGES ON car_db.*      TO 'carrental'@'%';
GRANT ALL PRIVILEGES ON customer_db.* TO 'carrental'@'%';
GRANT ALL PRIVILEGES ON rental_db.*   TO 'carrental'@'%';
FLUSH PRIVILEGES;
