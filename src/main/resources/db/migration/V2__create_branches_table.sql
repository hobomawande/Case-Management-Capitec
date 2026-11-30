
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE branches (
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          branch_name VARCHAR(150) NOT NULL,
                          address VARCHAR(255) NOT NULL,
                           branch_code VARCHAR(30),
                          city VARCHAR(100),
                           province VARCHAR(20),
                           postal_code VARCHAR(20),
                          is_active BOOLEAN NOT NULL DEFAULT TRUE
);
