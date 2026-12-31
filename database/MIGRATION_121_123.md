# Existing Mythic Drop database — Steps 121–123

**Do not rerun create_database_videogamestore.sql on existing data.** Its original reset behavior is retained for new disposable databases only. The existing inventory expansion script is not changed.

Use MySQL Workbench: Server > Data Export > select your existing schema and all tables > single self-contained SQL file > Start Export. Restore a copy to a separate disposable schema, test the migration there first, and stop the app before altering production/local primary data.

Run these counts before and after:
```sql
SELECT DATABASE();
SELECT 'users' AS table_name, COUNT(*) AS row_count FROM users UNION ALL
SELECT 'profiles', COUNT(*) FROM profiles UNION ALL
SELECT 'categories', COUNT(*) FROM categories UNION ALL
SELECT 'products', COUNT(*) FROM products UNION ALL
SELECT 'shopping_cart', COUNT(*) FROM shopping_cart UNION ALL
SELECT 'orders', COUNT(*) FROM orders UNION ALL
SELECT 'order_line_items', COUNT(*) FROM order_line_items;
SELECT category_id, COUNT(*) AS products FROM products GROUP BY category_id;
SELECT COUNT(*) AS stock_total_rows, SUM(stock) AS total_stock FROM products;
```
Open `migrations/V121_V123__safe_schema_upgrade.sql`. Execute preflight SELECTs individually, not entire file first. If duplicates are present, stop and investigate; no automatic deletion or renaming is authorized. Verify username collation is case-insensitive for case-insensitive login, and no historical username has surrounding whitespace (use `SELECT user_id, username FROM users WHERE CHAR_LENGTH(username) <> CHAR_LENGTH(TRIM(username));`); if conflicts exist, resolve with explicit user approval before continuing. For a case-sensitive collation, stop and choose an appropriate case-insensitive collation on a copy after checking conflicts. Do not blindly change collation.

Run the unique username ALTER only if no equivalent index exists; run address expansion only if necessary. MySQL DDL implicitly commits; these changes are not a single rollbackable transaction. If one succeeds and the other fails, inspect schema before attempting the remaining statement. There is no deletion or inventory reseeding. Verify counts and checkout. Restore from the backup if necessary (only on a controlled database; a restore may overwrite newer writes). Never shrink address width if existing addresses exceed 100 characters.
