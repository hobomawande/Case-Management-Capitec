
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE case_records (
                              id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                              case_number VARCHAR(30) NOT NULL UNIQUE,
                              customer_id UUID NOT NULL REFERENCES staff_users(id),
                              appointment_id UUID UNIQUE REFERENCES appointments(id),
                              assigned_to UUID ,
                              priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
                              status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
                              description TEXT NOT NULL,
                              resolution TEXT,
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              closed_at TIMESTAMP
);