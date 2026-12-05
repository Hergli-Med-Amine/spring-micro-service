CREATE TABLE rentals (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    car_id           BIGINT         NOT NULL,
    customer_id      BIGINT         NOT NULL,
    start_date       DATE           NOT NULL,
    planned_end_date DATE           NOT NULL,
    return_date      DATE,
    daily_price      DECIMAL(10, 2) NOT NULL,
    start_mileage    INT            NOT NULL,
    end_mileage      INT,
    estimated_price  DECIMAL(10, 2) NOT NULL,
    final_price      DECIMAL(10, 2),
    status           VARCHAR(20)    NOT NULL
);
