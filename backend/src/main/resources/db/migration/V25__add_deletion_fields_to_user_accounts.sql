ALTER TABLE user_accounts ADD COLUMN scheduled_deletion_at TIMESTAMP;
-- Update existing status values to match the new enum if necessary (though they were 'ACTIVE' strings already)
-- Since we use @Enumerated(EnumType.STRING), 'ACTIVE' will match.
