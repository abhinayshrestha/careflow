ALTER TABLE practice ENABLE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation ON practice
    USING      (id = current_setting('app.tenant_id', true))
    WITH CHECK (id = current_setting('app.tenant_id', true));

GRANT SELECT, INSERT, UPDATE, DELETE ON practice TO practice_app;

ALTER DEFAULT PRIVILEGES FOR ROLE practice_user IN SCHEMA public
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO practice_app;