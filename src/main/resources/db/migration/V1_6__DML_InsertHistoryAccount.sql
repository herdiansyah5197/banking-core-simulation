-- TransactionHistory for customer_id 1
INSERT INTO transaction_history
(customer_id, account_number, destination_account_number, destination_account_name, trx_type, amount, trx_status, trx_time, reference_no, description)
VALUES
    (1, '1000000001', '1000000002', 'Budi Santoso', 'DEBIT', 500000, 'SUCCESS', NOW(), 'c202529a-0e26-4bd6-87d2-2bf5fd3dde61', 'Transfer to Budi Santoso'),
    (1, '1000000001', '1000000003', 'Citra Lestari', 'DEBIT', 200000, 'SUCCESS', NOW(), 'c202529a-0e26-4bd6-87d2-4bf5fd3ddf62', 'Transfer to Citra Lestari'),
    (1, '1000000001', '1000000004', 'Dewi Anggraini', 'DEBIT', 150000, 'SUCCESS', NOW(), 'c202529a-0e26-4bd6-87d2-2bf5fd3dde63', 'Transfer to Dewi Anggraini'),
    (1, '1000000001', '1000000005', 'Eko Prasetyo', 'DEBIT', 300000, 'SUCCESS', NOW(), 'c202529a-0e26-4bd6-87d2-2bf5fd3dde60', 'Transfer to Eko Prasetyo'),
    (1, '1000000001', '1000000006', 'Fajar Maulana', 'DEBIT', 250000, 'SUCCESS', NOW(), 'REF100005', 'Transfer to Fajar Maulana');

-- TransactionHistory for customer_id 2
INSERT INTO transaction_history
(customer_id, account_number, destination_account_number, destination_account_name, trx_type, amount, trx_status, trx_time, reference_no, description)
VALUES
    (2, '1000000002', '1000000001', 'Andi Saputra', 'DEBIT', 400000, 'SUCCESS', NOW(), '4229623e-50b6-4beb-930d-ec3e42b66176', 'Transfer to Andi Saputra'),
    (2, '1000000002', '1000000003', 'Citra Lestari', 'DEBIT', 350000, 'SUCCESS', NOW(), 'a6fd1287-0cad-4f7e-a0f3-6e78515cabaf', 'Transfer to Citra Lestari'),
    (2, '1000000002', '1000000004', 'Dewi Anggraini', 'DEBIT', 100000, 'SUCCESS', NOW(), '0ee51c90-99e0-4f12-aa34-de68d3477dba', 'Transfer to Dewi Anggraini'),
    (2, '1000000002', '1000000005', 'Eko Prasetyo', 'DEBIT', 250000, 'SUCCESS', NOW(), '4f35d78e-80b0-410a-8e7a-002843032314', 'Transfer to Eko Prasetyo'),
    (2, '1000000002', '1000000006', 'Fajar Maulana', 'DEBIT', 150000, 'SUCCESS', NOW(), '82b61bc0-0d83-4291-9cf6-5a83abc477e3', 'Transfer to Fajar Maulana');

-- TransactionHistory for customer_id 3
INSERT INTO transaction_history
(customer_id, account_number, destination_account_number, destination_account_name, trx_type, amount, trx_status, trx_time, reference_no, description)
VALUES
    (3, '1000000003', '1000000001', 'Andi Saputra', 'DEBIT', 100000, 'SUCCESS', NOW(), '82b61bc0-1111-4291-9cf6-5a83abc477e3', 'Transfer to Andi Saputra'),
    (3, '1000000003', '1000000002', 'Budi Santoso', 'DEBIT', 200000, 'SUCCESS', NOW(), '82b61bc0-0d83-1111-9cf6-5a83abc477e3', 'Transfer to Budi Santoso'),
    (3, '1000000003', '1000000004', 'Dewi Anggraini', 'DEBIT', 150000, 'SUCCESS', NOW(), '82b61bc0-0d83-4291-1111-5a83abc477e3', 'Transfer to Dewi Anggraini'),
    (3, '1000000003', '1000000005', 'Eko Prasetyo', 'DEBIT', 300000, 'SUCCESS', NOW(), '82b61bc0-0d83-4291-9cf6-5a83abc47111', 'Transfer to Eko Prasetyo'),
    (3, '1000000003', '1000000006', 'Fajar Maulana', 'DEBIT', 250000, 'SUCCESS', NOW(), '82b61bc0-2222-4291-9cf6-5a83abc477e3', 'Transfer to Fajar Maulana');

-- TransactionHistory for customer_id 4
INSERT INTO transaction_history
(customer_id, account_number, destination_account_number, destination_account_name, trx_type, amount, trx_status, trx_time, reference_no, description)
VALUES
    (4, '1000000004', '1000000001', 'Andi Saputra', 'DEBIT', 100000, 'SUCCESS', NOW(), '82b61bc0-3333-4291-9cf6-5a83abc477e3', 'Transfer to Andi Saputra'),
    (4, '1000000004', '1000000002', 'Budi Santoso', 'DEBIT', 150000, 'SUCCESS', NOW(), '82b61bc0-4444-4291-9cf6-5a83abc477e3', 'Transfer to Budi Santoso'),
    (4, '1000000004', '1000000003', 'Citra Lestari', 'DEBIT', 200000, 'SUCCESS', NOW(), '82b61bc0-0d83-5555-9cf6-5a83abc477e3', 'Transfer to Citra Lestari'),
    (4, '1000000004', '1000000005', 'Eko Prasetyo', 'DEBIT', 250000, 'SUCCESS', NOW(), '82b61bc0-0d83-4291-6666-5a83abc477e3', 'Transfer to Eko Prasetyo'),
    (4, '1000000004', '1000000006', 'Fajar Maulana', 'DEBIT', 300000, 'SUCCESS', NOW(), '82b61bc0-7777-4291-9cf6-5a83abc477e3', 'Transfer to Fajar Maulana');

-- TransactionHistory for customer_id 5
INSERT INTO transaction_history
(customer_id, account_number, destination_account_number, destination_account_name, trx_type, amount, trx_status, trx_time, reference_no, description)
VALUES
    (5, '1000000005', '1000000001', 'Andi Saputra', 'DEBIT', 120000, 'SUCCESS', NOW(), 'REF500001', 'Transfer to Andi Saputra'),
    (5, '1000000005', '1000000002', 'Budi Santoso', 'DEBIT', 150000, 'SUCCESS', NOW(), 'REF500002', 'Transfer to Budi Santoso'),
    (5, '1000000005', '1000000003', 'Citra Lestari', 'DEBIT', 200000, 'SUCCESS', NOW(), 'REF500003', 'Transfer to Citra Lestari'),
    (5, '1000000005', '1000000004', 'Dewi Anggraini', 'DEBIT', 250000, 'SUCCESS', NOW(), 'REF500004', 'Transfer to Dewi Anggraini'),
    (5, '1000000005', '1000000006', 'Fajar Maulana', 'DEBIT', 300000, 'SUCCESS', NOW(), 'REF500005', 'Transfer to Fajar Maulana');

-- TransactionHistory for customer_id 6
INSERT INTO transaction_history
(customer_id, account_number, destination_account_number, destination_account_name, trx_type, amount, trx_status, trx_time, reference_no, description)
VALUES
    (6, '1000000006', '1000000001', 'Andi Saputra', 'DEBIT', 100000, 'SUCCESS', NOW(), 'REF600001', 'Transfer to Andi Saputra'),
    (6, '1000000006', '1000000002', 'Budi Santoso', 'DEBIT', 150000, 'SUCCESS', NOW(), 'REF600002', 'Transfer to Budi Santoso'),
    (6, '1000000006', '1000000003', 'Citra Lestari', 'DEBIT', 200000, 'SUCCESS', NOW(), 'REF600003', 'Transfer to Citra Lestari'),
    (6, '1000000006', '1000000004', 'Dewi Anggraini', 'DEBIT', 250000, 'SUCCESS', NOW(), 'REF600004', 'Transfer to Dewi Anggraini'),
    (6, '1000000006', '1000000005', 'Eko Prasetyo', 'DEBIT', 300000, 'SUCCESS', NOW(), 'REF600005', 'Transfer to Eko Prasetyo');
