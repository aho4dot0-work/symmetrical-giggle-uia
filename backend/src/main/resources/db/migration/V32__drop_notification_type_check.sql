-- Drop the restrictive check constraint on notification types to allow new enum values
ALTER TABLE notifications DROP CONSTRAINT IF EXISTS notifications_type_check;
