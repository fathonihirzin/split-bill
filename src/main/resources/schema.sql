CREATE SCHEMA IF NOT EXISTS split_bill_sc;

CREATE TABLE IF NOT EXISTS split_bill_sc.participant (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL
    );

CREATE TABLE IF NOT EXISTS split_bill_sc.bill_group (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL
    );

CREATE TABLE IF NOT EXISTS split_bill_sc.group_participant (
    group_id       BIGINT NOT NULL REFERENCES split_bill_sc.bill_group(id) ON DELETE CASCADE,
    participant_id BIGINT NOT NULL REFERENCES split_bill_sc.participant(id),
    PRIMARY KEY (group_id, participant_id)
    );

CREATE TABLE IF NOT EXISTS split_bill_sc.expense (
    id                  BIGSERIAL PRIMARY KEY,
    name                VARCHAR(255) NOT NULL,
    category            VARCHAR(255) NOT NULL,
    group_id            BIGINT NOT NULL REFERENCES split_bill_sc.bill_group(id),
    paid_by             BIGINT NOT NULL REFERENCES split_bill_sc.participant(id),
    amount              NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    service_charge_pct  INTEGER,
    service_charge      NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    total_amount        NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    created_at          TIMESTAMP NOT NULL
    );

CREATE TABLE IF NOT EXISTS split_bill_sc.payment (
    id          BIGSERIAL PRIMARY KEY,
    expense_id  BIGINT NOT NULL REFERENCES split_bill_sc.expense(id) ON DELETE CASCADE,
    paid_by     BIGINT NOT NULL REFERENCES split_bill_sc.participant(id),
    amount      NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    created_at  TIMESTAMP NOT NULL
    );