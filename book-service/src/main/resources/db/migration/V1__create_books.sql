CREATE TABLE books (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    isbn             VARCHAR(20)  NOT NULL UNIQUE,
    title            VARCHAR(255) NOT NULL,
    author           VARCHAR(255) NOT NULL,
    category         VARCHAR(30)  NOT NULL,
    publication_year INT,
    total_copies     INT          NOT NULL,
    available_copies INT          NOT NULL,
    CONSTRAINT chk_copies CHECK (available_copies >= 0 AND available_copies <= total_copies)
);
