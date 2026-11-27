CREATE TABLE auth_users (
    username VARCHAR(100) PRIMARY KEY,
    password_hash VARCHAR(60) NOT NULL,
    role VARCHAR(16) NOT NULL CHECK (role IN ('OPERATOR', 'CUSTOMER'))
);
