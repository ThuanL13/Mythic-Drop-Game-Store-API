-- Existing database ONLY. Run preflight and backup first; see implementation guide.
-- Run each ALTER separately, once. Do not use the destructive seed initializer.
-- Confirm selected schema, username collation, and absence of conflicting usernames.
SELECT DATABASE();
SELECT username, COUNT(*) AS duplicate_count FROM users GROUP BY username HAVING COUNT(*) > 1;
SELECT LOWER(TRIM(username)) AS normalized, COUNT(*) AS duplicate_count
FROM users GROUP BY LOWER(TRIM(username)) HAVING COUNT(*) > 1;
SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE, COLLATION_NAME
FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
AND ((TABLE_NAME = 'users' AND COLUMN_NAME = 'username') OR
     (TABLE_NAME = 'orders' AND COLUMN_NAME = 'address'));
SHOW INDEX FROM users;
-- STOP if either duplicate query returns a row. Resolve with owner approval first.
-- Skip the first ALTER if there is already an equivalent unique single-column index.
ALTER TABLE users ADD CONSTRAINT uq_users_username UNIQUE (username);
ALTER TABLE orders MODIFY COLUMN address VARCHAR(200) NOT NULL;
-- Verify row counts against backup/preflight; no INSERT, DELETE, or TRUNCATE here.
SHOW INDEX FROM users;
SHOW COLUMNS FROM orders LIKE 'address';
