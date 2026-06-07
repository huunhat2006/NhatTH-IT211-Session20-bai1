CREATE DATABASE IF NOT EXISTS session20_bai1;

USE session20_bai1;

CREATE TABLE roles
(
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_name VARCHAR(100) UNIQUE
);

CREATE TABLE employees
(
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) UNIQUE,
    password VARCHAR(255),
    enabled BOOLEAN
);

CREATE TABLE employee_roles
(
    employee_id BIGINT,
    role_id BIGINT,

    PRIMARY KEY (employee_id, role_id),

    CONSTRAINT fk_employee_roles_employee
        FOREIGN KEY (employee_id)
        REFERENCES employees(id),

    CONSTRAINT fk_employee_roles_role
        FOREIGN KEY (role_id)
        REFERENCES roles(id)
);

CREATE TABLE tokens
(
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    token TEXT,

    token_type VARCHAR(20),

    revoked BOOLEAN,

    expired BOOLEAN,

    employee_id BIGINT,

    CONSTRAINT fk_token_employee
        FOREIGN KEY (employee_id)
        REFERENCES employees(id)
);

INSERT INTO roles(role_name)
VALUES ('ROLE_ADMIN');

INSERT INTO roles(role_name)
VALUES ('ROLE_EMPLOYEE');

INSERT INTO employees
(
    username,
    password,
    enabled
)
VALUES
(
    'admin',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    true
);

INSERT INTO employees
(
    username,
    password,
    enabled
)
VALUES
(
    'employee',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    true
);

INSERT INTO employee_roles
(
    employee_id,
    role_id
)
VALUES
(
    1,
    1
);

INSERT INTO employee_roles
(
    employee_id,
    role_id
)
VALUES
(
    2,
    2
);