CREATE TABLE practice (
                          id          varchar(32)  PRIMARY KEY CHECK (id ~ '^prc_[a-z0-9]{3,28}$'),
    name        varchar(200) NOT NULL,
    tax_id      varchar(10)  NOT NULL CHECK (tax_id ~ '^[0-9]{2}-[0-9]{7}$'),
    time_zone   varchar(64)  NOT NULL,
    status      varchar(10)  NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'SUSPENDED')),
    created_at  timestamptz  NOT NULL DEFAULT now(),
    version     bigint       NOT NULL DEFAULT 0
);