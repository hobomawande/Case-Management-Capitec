
CREATE INDEX idx_appointments_customer
    ON appointments(customer_id);

CREATE INDEX idx_cases_customer
    ON case_records(customer_id);

CREATE INDEX idx_cases_status
    ON case_records(status);

CREATE INDEX idx_case_history_case
    ON case_history(case_id);