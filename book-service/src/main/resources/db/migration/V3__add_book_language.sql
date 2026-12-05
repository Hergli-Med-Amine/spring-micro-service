-- Exemple d'évolution de schéma versionnée par Flyway
ALTER TABLE books ADD COLUMN language VARCHAR(30) DEFAULT 'FR';
UPDATE books SET language = 'EN' WHERE isbn IN ('9780132350884', '9780134685991');
