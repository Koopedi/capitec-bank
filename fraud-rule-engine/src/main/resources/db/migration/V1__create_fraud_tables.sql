CREATE TABLE transactions (
    id UUID PRIMARY KEY,
    external_transaction_id VARCHAR(100) NOT NULL UNIQUE,
    customer_id VARCHAR(100) NOT NULL,
    account_id VARCHAR(100) NOT NULL,
    amount NUMERIC(19, 4) NOT NULL CHECK (amount > 0),
    currency VARCHAR(3) NOT NULL,
    category VARCHAR(30) NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    received_at TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_transactions_account_occurred_at ON transactions (account_id, occurred_at);
CREATE INDEX idx_transactions_customer ON transactions (customer_id);
CREATE TABLE fraud_alerts (
    id UUID PRIMARY KEY,
    transaction_id UUID NOT NULL REFERENCES transactions (id),
    rule_code VARCHAR(50) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    description VARCHAR(500) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_alert_transaction_rule UNIQUE (transaction_id, rule_code)
);
CREATE INDEX idx_alerts_created_at ON fraud_alerts (created_at DESC);
CREATE INDEX idx_alerts_severity ON fraud_alerts (severity);