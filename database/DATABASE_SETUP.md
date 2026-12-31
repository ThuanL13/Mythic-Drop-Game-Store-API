# Mythic Drop — Database setup

The Spring Boot API uses MySQL and defaults to the `videogamestore` schema. The frontend stores product images under `images/products/`. MySQL stores their filenames.

## Choose your installation path

| Starting point | Run in MySQL Workbench | Expected final catalog |
|---|---|---|
| Empty development server | Base initializer once, then expansion | 264 products in 9 categories |
| Original 62 products | Expansion only | 264 products in 9 categories |
| Previous 192 products | Expansion only | 72 added |
| Earlier 216 products | Expansion only | 48 added |
| 264 products with shared accessory images | Run Section 8B in a transaction, or rerun the expansion | 264 distinct image paths |

**The base initializer `create_database_videogamestore.sql` drops the entire database.** Use it only for a fresh disposable installation. It creates seven tables, demonstration accounts and 62 products. Keep private backups outside Git.

## Expand an existing store

1. Back up the working database privately. Rehearse on a disposable MySQL copy first. If the copy has another name, change the script's USE line in the rehearsal copy. Confirm that categories and products use InnoDB. Use a dedicated connection with no pending transaction.
2. Check the current counts using the queries below. Confirm that each category name is unique and that the three base categories exist. If you customized category names or added products independently, review those differences first.
3. Open `expand_mythic_drop_inventory.sql`. Run only one import at a time. Enable stop on error. Do not run a separate expand_catalog.sql.
4. For a preview, change the last COMMIT to ROLLBACK in a temporary editor copy. Run the entire script. Section 9 reports totals inside the transaction. Run the count queries again after rollback to verify the original counts. Even a rollback can consume auto-increment IDs.
5. For installation, run the repository version with its final COMMIT after reviewing the preview. If any statement fails, stop and execute ROLLBACK on that connection. Check the committed counts separately.
6. Restart the API if necessary, check GET /categories and GET /products on the configured server, then refresh the storefront. Check a Persona game, a new accessory and a collectible.

The expansion uses one transaction and preserves existing records. The original expansion adds 130 products. Section 8 adds 18 console games, 10 PC games, 22 accessories and 22 collectibles. Its new_batch_products count covers only these final 72 items. A match on product name or image filename skips that candidate. Missing or ambiguous category matches can also reduce that count. The script does not reset prices or replenish existing stock.

## Expected catalog

| Category | Products |
|---|---:|
| Console Games | 63 |
| PC Games | 29 |
| Gaming Accessories | 45 |
| Handheld Consoles | 15 |
| Gunpla Model Kits | 30 |
| Pokémon TCG | 20 |
| Yu-Gi-Oh! TCG | 20 |
| Magic: The Gathering | 20 |
| Collectibles | 22 |
| **Total** | **264** |

## Verification

```sql
USE videogamestore;
SELECT COUNT(*) AS total_categories FROM categories;
SELECT COUNT(*) AS total_products FROM products;
SELECT c.category_id, c.name, COUNT(p.product_id) AS products
FROM categories c LEFT JOIN products p ON p.category_id = c.category_id
GROUP BY c.category_id, c.name ORDER BY c.category_id;
```

Section 9 reports duplicate names and orphaned products. Section 8B assigns distinct names, descriptions and photos to the three Xbox controllers and two mousepads. All five original product IDs, prices, stock and featured flags stay unchanged. A successful first conversion updates five rows. A rerun updates zero. If zero rows change and duplicate filenames remain, check for edited starter descriptions or conflicting variant names before proceeding. Historical receipts that look up current names will show the new labels. Expect no duplicate category names or orphaned products.

Prices, featured flags and starting stock are demonstration values. Purchases change stock. Keep customer profiles, purchases, private credentials and local database dumps out of the repository.
