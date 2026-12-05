CREATE TABLE loans (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id     BIGINT      NOT NULL,
    member_id   BIGINT      NOT NULL,
    loan_date   DATE        NOT NULL,
    due_date    DATE        NOT NULL,
    return_date DATE,
    status      VARCHAR(20) NOT NULL
);
