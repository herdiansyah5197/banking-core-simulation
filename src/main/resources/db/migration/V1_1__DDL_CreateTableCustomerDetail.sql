CREATE TABLE customer_profile_detail (
                                         id BIGSERIAL PRIMARY KEY,
                                         full_name VARCHAR(100) NOT NULL,
                                         phone_number VARCHAR(20) NOT NULL UNIQUE,
                                         address TEXT,
                                         is_deleted BOOLEAN DEFAULT FALSE,
                                         cif VARCHAR(50) NOT NULL,
                                         customer_status VARCHAR(50) NOT NULL
);
