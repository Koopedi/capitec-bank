CREATE TABLE statements (
    id UUID PRIMARY KEY,
    customer_id VARCHAR(100) NOT NULL,
    account_id VARCHAR(100) NOT NULL,
    statement_period VARCHAR(20) NOT NULL,
    original_filename VARCHAR(120) NOT NULL,
    content_length BIGINT NOT NULL CHECK (content_length > 0),
    uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_statements_customer_uploaded ON statements (customer_id, uploaded_at DESC);