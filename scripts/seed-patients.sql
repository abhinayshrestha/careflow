BEGIN;

WITH new_patients AS (
INSERT INTO patient (id, tenant_id, first_name, last_name, date_of_birth, created_at, version)
SELECT gen_random_uuid(),
       :'tenant',
    (ARRAY['Maria','James','Aisha','Wei','Carlos','Priya','Liam','Fatima','Noah','Sofia'])[1 + (g % 10)],
           'Seed' || lpad(g::text, 5, '0'),
           date '1950-01-01' + (g * 37 % 25000),
           now(),
           0
FROM generate_series(1, :count) AS g
    RETURNING id, tenant_id
    )
INSERT INTO coverage (id, tenant_id, patient_id, payer_id, member_id, priority,
                      relationship_to_subscriber, effective_from, version)
SELECT gen_random_uuid(), tenant_id, id, 'SUNSMILE', 'SS' || substr(md5(id::text), 1, 10),
       'PRIMARY', 'SELF', date '2026-01-01', 0
FROM new_patients;

INSERT INTO coverage (id, tenant_id, patient_id, payer_id, member_id, priority,
                      relationship_to_subscriber, subscriber_first_name, subscriber_last_name,
                      subscriber_date_of_birth, effective_from, version)
SELECT gen_random_uuid(), p.tenant_id, p.id, 'BRIGHTBITE', 'BB' || substr(md5(p.id::text || 's'), 1, 10),
       'SECONDARY', 'SPOUSE', 'Alex', p.last_name, date '1980-05-05', date '2026-01-01', 0
FROM patient p
WHERE p.tenant_id = :'tenant'
  AND p.last_name LIKE 'Seed%'
  AND right(p.last_name, 1) IN ('0', '3', '6')
  AND NOT EXISTS (SELECT 1 FROM coverage c WHERE c.patient_id = p.id AND c.priority = 'SECONDARY');

COMMIT;