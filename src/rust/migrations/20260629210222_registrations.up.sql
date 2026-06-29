ALTER TABLE registrations 
DROP CONSTRAINT IF EXISTS unique_active_registration;

CREATE UNIQUE INDEX unique_active_registration 
ON registrations (user_id, event_id) 
WHERE status != 'CANCELLED';
