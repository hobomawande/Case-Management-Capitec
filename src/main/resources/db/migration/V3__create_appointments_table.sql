
CREATE EXTENSION IF NOT EXISTS pgcrypto;


CREATE TABLE appointments (
                              id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                              customer_id UUID NOT NULL REFERENCES staff_users(id),
                              appointment_reference VARCHAR(50) NOT NULL,
                              branch_id UUID NOT NULL REFERENCES branches(id),
                              appointment_date DATE NOT NULL,
                              start_time TIME NOT NULL,
                              service_name VARCHAR(100) NOT NULL,
                              status VARCHAR(30) NOT NULL DEFAULT 'BOOKED',
                              province VARCHAR(50) NOT NULL,
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              CONSTRAINT unique_branch_slot
                                  UNIQUE (branch_id, appointment_date, start_time)
);
