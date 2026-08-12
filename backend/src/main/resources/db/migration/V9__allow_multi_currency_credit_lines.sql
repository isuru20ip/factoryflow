-- src/main/resources/db/migration/V9__allow_multi_currency_credit_lines.sql

ALTER TABLE credit_lines
    DROP CONSTRAINT IF EXISTS credit_lines_buyer_id_key;

ALTER TABLE credit_lines
    ADD CONSTRAINT uq_credit_lines_buyer_currency
        UNIQUE (buyer_id, currency);
