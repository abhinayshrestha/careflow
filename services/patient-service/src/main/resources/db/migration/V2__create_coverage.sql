CREATE
EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE coverage
(
    id                         uuid PRIMARY KEY,
    tenant_id                  varchar(32) NOT NULL,
    patient_id                 uuid        NOT NULL REFERENCES patient (id),
    payer_id                   varchar(32) NOT NULL,
    member_id                  varchar(64) NOT NULL,
    group_number               varchar(64),
    priority                   varchar(10) NOT NULL CHECK (priority IN ('PRIMARY', 'SECONDARY', 'TERTIARY')),
    relationship_to_subscriber varchar(10) NOT NULL CHECK (relationship_to_subscriber IN ('SELF', 'SPOUSE', 'CHILD', 'OTHER')),
    subscriber_first_name      varchar(100),
    subscriber_last_name       varchar(100),
    subscriber_date_of_birth   date,
    effective_from             date        NOT NULL,
    effective_to               date,
    created_at                 timestamptz NOT NULL DEFAULT now(),
    version                    bigint      NOT NULL DEFAULT 0,

    CONSTRAINT ck_coverage_dates CHECK (effective_to IS NULL OR effective_to >= effective_from),

    CONSTRAINT ck_coverage_subscriber CHECK (
        relationship_to_subscriber = 'SELF'
            OR (subscriber_first_name IS NOT NULL
            AND subscriber_last_name IS NOT NULL
            AND subscriber_date_of_birth IS NOT NULL)),

    CONSTRAINT                 ex_coverage_no_overlap EXCLUDE USING gist (
        patient_id WITH =,
        priority   WITH =,
        daterange(effective_from, effective_to, '[]') WITH &&)
);

CREATE INDEX idx_coverage_patient ON coverage (patient_id);