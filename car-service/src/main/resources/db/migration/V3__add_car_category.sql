-- Évolution de schéma versionnée par Flyway : ajout de la catégorie de véhicule
ALTER TABLE cars ADD COLUMN category VARCHAR(20) NOT NULL DEFAULT 'COMPACTE';

UPDATE cars SET category = 'CITADINE'   WHERE model IN ('Polo', '208', 'Picanto');
UPDATE cars SET category = 'SUV'        WHERE model = 'Tucson';
UPDATE cars SET category = 'LUXE'       WHERE model = 'Model 3';
UPDATE cars SET category = 'UTILITAIRE' WHERE model = 'Trafic';
