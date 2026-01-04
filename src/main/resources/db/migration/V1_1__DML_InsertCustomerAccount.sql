INSERT INTO customer_account (
    created_date, created_by, modified_date, modified_by,
    is_deleted, customer_id, account_number,
    account_status, amount, currency, cif
) VALUES (
             NOW(), 'SYSTEM', NOW(), 'SYSTEM',
             false, 1001, '1000000001',
             1, 15000000.00, 'IDR', 'CIF0001'
         );

INSERT INTO customer_account (
    created_date, created_by, modified_date, modified_by,
    is_deleted, customer_id, account_number,
    account_status, amount, currency, cif
) VALUES (
             NOW(), 'SYSTEM', null, 'SYSTEM',
             false, 1002, '1000000002',
             1, 2500000.00, 'IDR', 'CIF0002'
         );

INSERT INTO customer_account (
    created_date, created_by, modified_date, modified_by,
    is_deleted, customer_id, account_number,
    account_status, amount, currency, cif
) VALUES (
             NOW(), 'SYSTEM', null, 'SYSTEM',
             false, 1003, '1000000003',
             2, 500000.00, 'IDR', 'CIF0003'
         );

INSERT INTO customer_account (
    created_date, created_by, modified_date, modified_by,
    is_deleted, customer_id, account_number,
    account_status, amount, currency, cif
) VALUES (
             NOW(), 'SYSTEM', null, 'SYSTEM',
             false, 1004, '1000000004',
             1, 800000.00, 'IDR', 'CIF0004'
         );

INSERT INTO customer_account (
    created_date, created_by, modified_date, modified_by,
    is_deleted, customer_id, account_number,
    account_status, amount, currency, cif
) VALUES (
             NOW(), 'SYSTEM', null, 'SYSTEM',
             false, 1005, '1000000005',
             0, 1200000.00, 'IDR', 'CIF0005'
         );
