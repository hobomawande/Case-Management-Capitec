ALTER TABLE branches
    ADD COLUMN branch_code VARCHAR(30),
    ADD COLUMN city VARCHAR(100),
    ADD COLUMN province VARCHAR(20),
    ADD COLUMN postal_code VARCHAR(20);