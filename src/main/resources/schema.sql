CREATE TABLE IF NOT EXISTS deals (
    id UUID PRIMARY KEY,
    deal_unique_id VARCHAR(64) NOT NULL UNIQUE,
    from_currency_iso VARCHAR(3) NOT NULL,
    to_currency_iso VARCHAR(3) NOT NULL,
    deal_timestamp TIMESTAMP WITH TIME ZONE NOT NULL,
    amount NUMERIC(19, 4) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
