
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE staff_users (
                             id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                             full_name VARCHAR(150) NOT NULL,
                             email VARCHAR(150) NOT NULL UNIQUE,
                             password_hash VARCHAR(255) NOT NULL,
                             role VARCHAR(30) NOT NULL,
                             enabled BOOLEAN NOT NULL DEFAULT TRUE,
                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
