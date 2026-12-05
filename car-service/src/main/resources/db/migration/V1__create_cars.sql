CREATE TABLE cars (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    registration_number VARCHAR(20)    NOT NULL UNIQUE,
    brand               VARCHAR(50)    NOT NULL,
    model               VARCHAR(50)    NOT NULL,
    manufacture_year    INT            NOT NULL,
    fuel_type           VARCHAR(20)    NOT NULL,
    gearbox             VARCHAR(20)    NOT NULL,
    seats               INT            NOT NULL,
    mileage             INT            NOT NULL,
    daily_price         DECIMAL(10, 2) NOT NULL,
    status              VARCHAR(20)    NOT NULL,
    CONSTRAINT chk_cars_mileage CHECK (mileage >= 0),
    CONSTRAINT chk_cars_price CHECK (daily_price > 0)
);
