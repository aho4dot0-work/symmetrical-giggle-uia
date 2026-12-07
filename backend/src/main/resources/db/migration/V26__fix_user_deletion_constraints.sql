-- Fix constraints to allow permanent user deletion while preserving message history

-- Messages: allow sender_id to be NULL when user is deleted
ALTER TABLE messages DROP CONSTRAINT IF EXISTS messages_sender_id_fkey;
ALTER TABLE messages ADD CONSTRAINT messages_sender_id_fkey FOREIGN KEY (sender_id) REFERENCES user_accounts(id) ON DELETE SET NULL;
ALTER TABLE messages ALTER COLUMN sender_id DROP NOT NULL;

-- Messages: allow edited_by to be NULL when user is deleted
ALTER TABLE messages DROP CONSTRAINT IF EXISTS messages_edited_by_fkey;
ALTER TABLE messages ADD CONSTRAINT messages_edited_by_fkey FOREIGN KEY (edited_by) REFERENCES user_accounts(id) ON DELETE SET NULL;

-- Messages: allow deleted_by to be NULL when user is deleted
ALTER TABLE messages DROP CONSTRAINT IF EXISTS messages_deleted_by_fkey;
ALTER TABLE messages ADD CONSTRAINT messages_deleted_by_fkey FOREIGN KEY (deleted_by) REFERENCES user_accounts(id) ON DELETE SET NULL;

-- Conversations: allow created_by_id to be NULL when user is deleted
ALTER TABLE conversations DROP CONSTRAINT IF EXISTS conversations_created_by_id_fkey;
ALTER TABLE conversations ADD CONSTRAINT conversations_created_by_id_fkey FOREIGN KEY (created_by_id) REFERENCES user_accounts(id) ON DELETE SET NULL;
ALTER TABLE conversations ALTER COLUMN created_by_id DROP NOT NULL;

-- Message Delivery Status: cascade delete when user is deleted
ALTER TABLE message_delivery_status DROP CONSTRAINT IF EXISTS message_delivery_status_user_id_fkey;
ALTER TABLE message_delivery_status ADD CONSTRAINT message_delivery_status_user_id_fkey FOREIGN KEY (user_id) REFERENCES user_accounts(id) ON DELETE CASCADE;
