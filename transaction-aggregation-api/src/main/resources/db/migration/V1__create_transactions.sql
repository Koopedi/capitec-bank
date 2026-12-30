CREATE TABLE transactions (
    id UUID PRIMARY KEY,
    source_name VARCHAR(50) NOT NULL,
    source_transaction_id VARCHAR(100) NOT NULL,
    customer_id VARCHAR(100) NOT NULL,
    account_id VARCHAR(100) NOT NULL,
    amount NUMERIC(19, 4) NOT NULL CHECK (amount > 0),
    currency VARCHAR(3) NOT NULL,
    category VARCHAR(30) NOT NULL,
    description VARCHAR(250) NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    imported_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_transaction_source UNIQUE (source_name, source_transaction_id)
);
CREATE INDEX idx_transactions_customer_date ON transactions (customer_id, occurred_at);
CREATE INDEX idx_transactions_category ON transactions (category);