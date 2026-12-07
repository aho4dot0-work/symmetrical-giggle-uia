-- V20: Add event_type column to login_history
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='login_history' AND column_name='event_type') THEN
        ALTER TABLE login_history ADD COLUMN event_type varchar(32);
        UPDATE login_history SET event_type = 'LOGIN' WHERE event_type IS NULL;
        ALTER TABLE login_history ALTER COLUMN event_type SET NOT NULL;
    END IF;
END $$;
