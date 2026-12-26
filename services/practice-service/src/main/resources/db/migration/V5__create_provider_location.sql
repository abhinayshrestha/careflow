-- Needed so the composite foreign keys below have something to reference.
ALTER TABLE location
    ADD CONSTRAINT uq_location_tenant_id UNIQUE (tenant_id, id);
ALTER TABLE provider
    ADD CONSTRAINT uq_provider_tenant_id UNIQUE (tenant_id, id);

CREATE TABLE provider_location
(
    tenant_id   varchar(32) NOT NULL DEFAULT current_setting('app.tenant_id', true),
    provider_id uuid        NOT NULL,
    location_id uuid        NOT NULL,
    assigned_at timestamptz NOT NULL DEFAULT now(),

    PRIMARY KEY (provider_id, location_id),

    -- The provider and the location must belong to the same practice as the row.
    CONSTRAINT fk_provider_location_provider
        FOREIGN KEY (tenant_id, provider_id) REFERENCES provider (tenant_id, id),
    CONSTRAINT fk_provider_location_location
        FOREIGN KEY (tenant_id, location_id) REFERENCES location (tenant_id, id)
);

-- The primary key covers "locations of a provider"; this index covers "providers at a location".
CREATE INDEX idx_provider_location_location ON provider_location (location_id);

ALTER TABLE provider_location ENABLE ROW LEVEL SECURITY;

CREATE
POLICY tenant_isolation ON provider_location
    USING      (tenant_id = current_setting('app.tenant_id', true))
    WITH CHECK (tenant_id = current_setting('app.tenant_id', true));

GRANT SELECT, INSERT, DELETE ON provider_location TO practice_app;