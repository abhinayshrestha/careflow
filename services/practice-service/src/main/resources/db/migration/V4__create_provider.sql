CREATE TABLE provider
(
    id             uuid PRIMARY KEY,
    tenant_id      varchar(32) NOT NULL REFERENCES practice (id),
    npi            varchar(10) NOT NULL CHECK (npi ~ '^[0-9]{10}$'),
    first_name     varchar(60) NOT NULL,
    last_name      varchar(60) NOT NULL,
    provider_type  varchar(10) NOT NULL CHECK (provider_type IN ('DENTIST', 'HYGIENIST')),
    taxonomy_code  varchar(10) NOT NULL CHECK (taxonomy_code ~ '^[0-9]{3}[0-9A-Z]{6}X$'),
    license_number varchar(30) NOT NULL,
    license_state  varchar(2)  NOT NULL CHECK (license_state ~ '^[A-Z]{2}$'),
    status         varchar(10) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at     timestamptz NOT NULL DEFAULT now(),
    updated_at     timestamptz NOT NULL DEFAULT now(),
    version        bigint      NOT NULL DEFAULT 0,

    -- Backstop: the taxonomy must match the provider type.
    CONSTRAINT ck_provider_taxonomy_matches_type CHECK (
        (provider_type = 'DENTIST' AND taxonomy_code LIKE '122%') OR
        (provider_type = 'HYGIENIST' AND taxonomy_code LIKE '124Q%')
        )
);

-- The same NPI can't appear twice in one practice, but can in two practices.
CREATE UNIQUE INDEX uq_provider_tenant_npi ON provider (tenant_id, npi);

ALTER TABLE provider
    ENABLE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation ON provider
    USING (tenant_id = current_setting('app.tenant_id', true))
    WITH CHECK (tenant_id = current_setting('app.tenant_id', true));

GRANT SELECT, INSERT, UPDATE, DELETE ON provider TO practice_app;