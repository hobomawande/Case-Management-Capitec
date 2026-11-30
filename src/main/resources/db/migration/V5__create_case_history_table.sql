
CREATE EXTENSION IF NOT EXISTS pgcrypto;


CREATE TABLE case_history (
                              id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                              case_id UUID NOT NULL REFERENCES case_records(id),
                              old_status VARCHAR(30),
                              new_status VARCHAR(30) NOT NULL,
                              notes TEXT,
                              updated_by UUID REFERENCES staff_users(id),
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
