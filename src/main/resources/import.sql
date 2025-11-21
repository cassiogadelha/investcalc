INSERT INTO tb_product (name, type, annualprofitability, risklevel) VALUES
    ('CDB Pre-Fixado', 'CDB', 0.12, 'BAIXO'),
    ('CDB Pos-Fixado', 'CDB', 0.115, 'BAIXO'),
    ('LCI Liquidez Diaria', 'LCI_LCA', 0.11, 'BAIXO'),
    ('LCA Isencao IR', 'LCI_LCA', 0.105, 'BAIXO'),
    ('Acoes Bluechips', 'ACOES', 0.18, 'MEDIO'),
    ('Fundos Imobiliarios', 'FII', 0.15, 'MEDIO'),
    ('Tesouro Selic', 'TESOURO', 0.095, 'BAIXO'),
    ('Tesouro IPCA+', 'TESOURO', 0.06, 'BAIXO'),
    ('CDB Banco Master', 'CDB', 0.18, 'ALTO')
ON CONFLICT DO NOTHING;

INSERT INTO tb_client (id, name, email, createdat, updatedat) VALUES
(1, 'Joao Silva', 'joao@email.com', NOW(), NOW()),
(2, 'Maria Santos', 'maria@email.com', NOW(), NOW()),
(3, 'Pedro Costa', 'pedro@email.com', NOW(), NOW()),
(4, 'Rentista do Banco Master', 'rentista@email.com', NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO tb_investment (id, client_id, product_id, investedamount, investmentdate, maturitydate, status, termmonths) VALUES
(gen_random_uuid(), 1, 1, 10000.00, '2025-01-01T00:00:00Z', '2026-01-01T00:00:00Z', 'ACTIVE', 12),
(gen_random_uuid(), 1, 5, 5000.00, '2025-06-01T00:00:00Z', '2026-06-01T00:00:00Z', 'ACTIVE', 12),
(gen_random_uuid(), 2, 1, 20000.00, '2025-03-01T00:00:00Z', '2025-09-01T00:00:00Z', 'ACTIVE', 6),
(gen_random_uuid(), 3, 5, 15000.00, '2025-01-01T00:00:00Z', '2027-01-01T00:00:00Z', 'ACTIVE', 24),
(gen_random_uuid(), 4, 9, 200000.00, '2025-01-01T00:00:00Z', '2027-01-01T00:00:00Z', 'ACTIVE', 84),
(gen_random_uuid(), 4, 9, 20000.00, '2025-01-01T00:00:00Z', '2027-01-01T00:00:00Z', 'ACTIVE', 84),
(gen_random_uuid(), 4, 9, 500000.00, '2025-01-01T00:00:00Z', '2027-01-01T00:00:00Z', 'ACTIVE', 84),
(gen_random_uuid(), 4, 9, 30000.00, '2025-01-01T00:00:00Z', '2027-01-01T00:00:00Z', 'ACTIVE', 84)
ON CONFLICT DO NOTHING;

INSERT INTO tb_simulation (id, client_id, product_id, investedvalue, finalvalue, installments, simulationdate, effectiveprofitability) VALUES
(gen_random_uuid(), 4, 9, 50000.00, 65000.00, 12, '2025-11-01T00:00:00Z', 0.18),
(gen_random_uuid(), 4, 9, 100000.00, 130000.00, 24, '2025-10-15T00:00:00Z', 0.18),
(gen_random_uuid(), 4, 9, 75000.00, 97500.00, 18, '2025-09-20T00:00:00Z', 0.18),
(gen_random_uuid(), 4, 9, 200000.00, 260000.00, 36, '2025-08-10T00:00:00Z', 0.18)
ON CONFLICT DO NOTHING;