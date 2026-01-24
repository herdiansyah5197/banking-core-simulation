CREATE TABLE transaction_history (
                                     id BIGSERIAL PRIMARY KEY,
                                     customer_id BIGINT NOT NULL,
                                     account_number VARCHAR(30) NOT NULL,
                                     destination_account_number VARCHAR(30),
                                     destination_account_name VARCHAR(100),
                                     trx_type VARCHAR(20) NOT NULL,
                                     amount NUMERIC(19,2) NOT NULL,
                                     trx_status VARCHAR(20) NOT NULL,
                                     trx_time TIMESTAMP NOT NULL,
                                     reference_no VARCHAR(50),
                                     description TEXT
);