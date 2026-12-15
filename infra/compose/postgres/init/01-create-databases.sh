#!/bin/bash
set -euo pipefail

for svc in practice patient eligibility claims clearinghouse ledger agent migration notification audit keycloak; do
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres <<SQL
CREATE USER ${svc}_user WITH PASSWORD '${svc}_local';
CREATE DATABASE ${svc}_db OWNER ${svc}_user;
REVOKE ALL ON DATABASE ${svc}_db FROM PUBLIC;
SQL
done