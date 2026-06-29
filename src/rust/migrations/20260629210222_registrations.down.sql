DROP INDEX IF EXISTS unique_active_registration;

ALTER TABLE registrations 
ADD CONSTRAINT unique_active_registration UNIQUE (user_id, event_id);
