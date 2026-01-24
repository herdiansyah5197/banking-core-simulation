CREATE TABLE customer_account (
                                  id BIGSERIAL PRIMARY KEY,
                                  created_date TIMESTAMP NOT NULL,
                                  created_by VARCHAR(50),
                                  modified_date TIMESTAMP,
                                  modified_by VARCHAR(50),
                                  customer_id BIGINT NOT NULL,
                                  account_number VARCHAR(50) NOT NULL,
                                  account_status INTEGER,
                                  balance NUMERIC(19,2),
                                  hold_balance NUMERIC(19,2),
                                  currency VARCHAR(10)
);