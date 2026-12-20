CREATE ROLE patient_user LOGIN PASSWORD 'patient_local';
CREATE ROLE patient_app  LOGIN PASSWORD 'patient_app_local';
ALTER DATABASE test OWNER TO patient_user;
GRANT CONNECT ON DATABASE test TO patient_app;
GRANT USAGE ON SCHEMA public TO patient_app;