CREATE TABLE IF NOT EXISTS fraud_result_reasons
(
    fraud_result_id    UUID        NOT NULL,
    reason             VARCHAR(50) NOT NULL,
    CONSTRAINT fk_fraud_result_reasons
        FOREIGN KEY (fraud_result_id) REFERENCES fraud_results (id) ON DELETE CASCADE,
    PRIMARY KEY (fraud_result_id, reason)
);