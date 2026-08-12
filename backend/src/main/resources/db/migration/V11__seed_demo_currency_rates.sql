-- src/main/resources/db/migration/V11__seed_demo_currency_rates.sql

INSERT INTO currency_conversion_rates (id, from_currency, to_currency, rate_micros, effective_at, active, created_at, updated_at, version)
VALUES
    ('d1111111-1111-4111-8111-111111111111', 'EUR', 'USD', 1100000, CURRENT_TIMESTAMP, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
    ('d2222222-2222-4222-8222-222222222222', 'GBP', 'USD', 1270000, CURRENT_TIMESTAMP, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);
