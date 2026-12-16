CREATE TABLE patient
(
    id            uuid PRIMARY KEY,
    tenant_id     varchar(32)  NOT NULL,
    first_name    varchar(100) NOT NULL,
    last_name     varchar(100) NOT NULL,
    date_of_birth date         NOT NULL,
    created_at    timestamptz  NOT NULL DEFAULT now(),
    version       bigint       NOT NULL DEFAULT 0
);

CREATE INDEX idx_patient_tenant_last_name ON patient (tenant_id, last_name);