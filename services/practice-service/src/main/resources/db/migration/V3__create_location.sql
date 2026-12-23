create table location
(
    id            uuid primary key,
    tenant_id     varchar(32)  not null references practice (id),
    name          varchar(100) not null,
    address_line1 varchar(100) NOT NULL,
    address_line2 varchar(100),
    city          varchar(60)  NOT NULL,
    state         varchar(2)   not null check (state ~ '^[A-Z]{2}$'
) ,
    zip            varchar(10)  NOT NULL CHECK (zip ~ '^[0-9]{5}(-[0-9]{4})?$'),
    phone          varchar(12)  NOT NULL CHECK (phone ~ '^\+1[0-9]{10}$'),
    status         varchar(10)  NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at     timestamptz  NOT NULL DEFAULT now(),
    updated_at     timestamptz  NOT NULL DEFAULT now(),
    version        bigint       NOT NULL DEFAULT 0
);

create unique index uq_location_tenant_name on location (tenant_id, lower(name));

alter table location enable row level security;

create policy tenant_isolation on location
       using(tenant_id = current_setting('app.tenant_id', true))
       WITH CHECK (tenant_id = current_setting('app.tenant_id', true));

grant select, insert, update, delete on location to practice_app

