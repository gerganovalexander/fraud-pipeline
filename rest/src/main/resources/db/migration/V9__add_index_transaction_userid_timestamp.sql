CREATE INDEX idx_transactions_userid_timestamp
    ON transactions(user_id, transaction_timestamp DESC);

