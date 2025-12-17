-- Check if ROLE_EMPLOYEE exists in jhi_authority
INSERT INTO jhi_authority (name)
SELECT 'ROLE_EMPLOYEE'
WHERE NOT EXISTS (
    SELECT 1 FROM jhi_authority WHERE name = 'ROLE_EMPLOYEE'
);

-- Add ROLE_EMPLOYEE to all users that are associated with employees
INSERT INTO jhi_user_authority (user_id, authority_name)
SELECT DISTINCT e.user_id, 'ROLE_EMPLOYEE'
FROM employee e
WHERE e.user_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM jhi_user_authority ua 
    WHERE ua.user_id = e.user_id AND ua.authority_name = 'ROLE_EMPLOYEE'
  ); 