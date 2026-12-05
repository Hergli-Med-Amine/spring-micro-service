CREATE TABLE customers (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name         VARCHAR(100) NOT NULL,
    last_name          VARCHAR(100) NOT NULL,
    id_card_number     VARCHAR(20)  NOT NULL UNIQUE,
    email              VARCHAR(255) NOT NULL UNIQUE,
    phone              VARCHAR(20),
    birth_date         DATE         NOT NULL,
    license_number     VARCHAR(30)  NOT NULL UNIQUE,
    license_issue_date DATE         NOT NULL,
    blacklisted        BOOLEAN      NOT NULL DEFAULT FALSE
);
