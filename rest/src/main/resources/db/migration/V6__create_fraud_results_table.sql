CREATE TABLE IF NOT EXISTS fraud_results
(
    id             UUID PRIMARY KEY,
    transaction_id UUID NOT NULL,
    is_fraud       BOOLEAN DEFAULT FALSE,
    creation_timestamp TIMESTAMPTZ  NOT NULL,
    CONSTRAINT fk_fraud_results_transaction FOREIGN KEY (transaction_id) REFERENCES transactions (id) ON DELETE CASCADE
);