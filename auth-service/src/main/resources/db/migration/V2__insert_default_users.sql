-- admin / admin123  (ROLE_ADMIN)
-- user  / user123   (ROLE_USER)
INSERT INTO app_users (username, password, role) VALUES
    ('admin', '$2b$10$F3.Se4fZadceSSJv1erz0.U32uWYLX/eCCnWKOf3Qv6ZUek8i.Kj6', 'ADMIN'),
    ('user',  '$2b$10$iC8PiaOkAAx4F4c/bN9rRew6SC.aaoQ0rYq6oj39xTGN1SZ151hEC', 'USER');
