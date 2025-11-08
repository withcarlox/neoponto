ALTER TABLE employee
ADD COLUMN default_password BOOLEAN;

UPDATE employee
SET default_password = false
WHERE default_password IS NULL;

ALTER TABLE employee
ALTER COLUMN default_password SET NOT NULL;