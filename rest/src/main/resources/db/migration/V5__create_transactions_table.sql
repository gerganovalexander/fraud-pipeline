CREATE TABLE IF NOT EXISTS transactions
(
    id           UUID PRIMARY KEY,
    user_id      UUID           NOT NULL,
    amount       DECIMAL(18, 2) NOT NULL,
    transaction_timestamp    TIMESTAMPTZ    NOT NULL,
    country_code VARCHAR(10) NOT NULL,
    latitude    DOUBLE PRECISION NOT NULL,
    longitude   DOUBLE PRECISION NOT NULL,
    creation_timestamp TIMESTAMPTZ  NOT NULL,
    CONSTRAINT fk_transactions_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);