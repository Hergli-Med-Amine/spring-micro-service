INSERT INTO customers (first_name, last_name, id_card_number, email, phone, birth_date, license_number, license_issue_date, blacklisted) VALUES
    ('Amine',   'Ben Salah', '09876543', 'amine.bensalah@example.com', '+216 20 123 456', '1995-04-12', 'TN-12/345678', '2014-06-01', FALSE),
    ('Sarra',   'Trabelsi',  '07654321', 'sarra.trabelsi@example.com', '+216 55 987 654', '1990-11-03', 'TN-08/112233', '2010-02-15', FALSE),
    -- permis récent : non éligible
    ('Youssef', 'Gharbi',    '11223344', 'youssef.gharbi@example.com', '+216 98 765 432', '2004-08-20', 'TN-25/998877', '2026-01-10', FALSE),
    -- liste noire : non éligible
    ('Karim',   'Mansour',   '05556667', 'karim.mansour@example.com',  NULL,              '1988-01-25', 'TN-07/445566', '2008-09-30', TRUE);
