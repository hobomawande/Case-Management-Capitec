
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE customers (
                           id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                           full_name VARCHAR(150) NOT NULL,
                           email VARCHAR(150) NOT NULL UNIQUE,
                           phone VARCHAR(20) NOT NULL,
                           id_number VARCHAR(30) UNIQUE,
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE branches (
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          branch_name VARCHAR(150) NOT NULL,
                          address VARCHAR(255) NOT NULL,
                          is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE staff_users (
                             id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                             full_name VARCHAR(150) NOT NULL,
                             email VARCHAR(150) NOT NULL UNIQUE,
                             password_hash VARCHAR(255) NOT NULL,
                             role VARCHAR(30) NOT NULL,
                             enabled BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE appointments (
                              id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                              booking_reference VARCHAR(30) NOT NULL UNIQUE,
                              customer_id UUID NOT NULL REFERENCES customers(id),
                              branch_id UUID NOT NULL REFERENCES branches(id),
                              appointment_date DATE NOT NULL,
                              start_time TIME NOT NULL,
                              reason VARCHAR(100) NOT NULL,
                              description TEXT,
                              status VARCHAR(30) NOT NULL DEFAULT 'BOOKED',
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              CONSTRAINT unique_branch_slot
                                  UNIQUE (branch_id, appointment_date, start_time)
);

CREATE TABLE case_records (
                              id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                              case_number VARCHAR(30) NOT NULL UNIQUE,
                              customer_id UUID NOT NULL REFERENCES customers(id),
                              appointment_id UUID UNIQUE REFERENCES appointments(id),
                              assigned_to UUID REFERENCES staff_users(id),
                              priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
                              status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
                              description TEXT NOT NULL,
                              resolution TEXT,
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              closed_at TIMESTAMP
);

CREATE TABLE case_history (
                              id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                              case_id UUID NOT NULL REFERENCES case_records(id),
                              old_status VARCHAR(30),
                              new_status VARCHAR(30) NOT NULL,
                              notes TEXT,
                              updated_by UUID REFERENCES staff_users(id),
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE case_notes (
                            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                            case_id UUID NOT NULL REFERENCES case_records(id),
                            staff_id UUID NOT NULL REFERENCES staff_users(id),
                            note TEXT NOT NULL,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_appointments_customer
    ON appointments(customer_id);

CREATE INDEX idx_appointments_date
    ON appointments(appointment_date);

CREATE INDEX idx_cases_customer
    ON case_records(customer_id);

CREATE INDEX idx_cases_status
    ON case_records(status);

CREATE INDEX idx_case_history_case
    ON case_history(case_id);
