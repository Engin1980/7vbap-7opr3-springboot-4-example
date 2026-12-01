-- Supports sorting of the paged user list by created_at (id and email are already indexed).
CREATE INDEX idx_app_user_created_at ON app_user (created_at);
