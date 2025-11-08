CREATE TABLE employee (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    registration VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE time_record (
    id BIGSERIAL PRIMARY KEY,
    date DATE NOT NULL,
    clock_in TIME,
    clock_out TIME,
    employee_id BIGINT NOT NULL,
    FOREIGN KEY (employee_id) REFERENCES employee(id)
);