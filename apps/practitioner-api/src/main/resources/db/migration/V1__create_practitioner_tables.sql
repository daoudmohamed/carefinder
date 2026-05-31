CREATE TABLE practitioners (
    practitioner_id UUID PRIMARY KEY,
    npi VARCHAR(10) NOT NULL UNIQUE,
    first_name VARCHAR(120) NOT NULL,
    last_name VARCHAR(120) NOT NULL,
    specialty VARCHAR(160) NOT NULL,
    city VARCHAR(160) NOT NULL,
    teleconsultation_enabled BOOLEAN NOT NULL,
    aggregate_version BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE emitted_practitioner_events (
    event_id UUID PRIMARY KEY,
    aggregate_id UUID NOT NULL,
    aggregate_version BIGINT NOT NULL,
    event_type VARCHAR(120) NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    payload JSONB NOT NULL
);

