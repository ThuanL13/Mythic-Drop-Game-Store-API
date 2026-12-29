# Mythic Drop — Database Setup

## Overview

Mythic Drop uses MySQL to store products, categories, users, profiles, shopping carts and completed orders.

The database schema is named `videogamestore`.

## SQL Scripts

| Script | Purpose |
|---|---|
| `create_database_videogamestore.sql` | Initializes the original database schema and demonstration data. |
| `expand_mythic_drop_inventory.sql` | Adds five product categories and 130 additional products. |

## Fresh Installation

1. Open MySQL Workbench and connect to your MySQL server.
2. Open and execute `create_database_videogamestore.sql`.
3. Open and execute `expand_mythic_drop_inventory.sql`.
4. Verify that the database contains eight categories and 192 products.
5. Configure the Spring Boot datasource credentials.
6. Start the Spring Boot application.

**Warning:** The base initialization script drops and recreates the database. Do not execute it against an existing database containing data you wish to preserve.

## Existing Installation

Execute only `expand_mythic_drop_inventory.sql` to add the expanded inventory.

The expansion script uses category-name lookups and duplicate checks to preserve existing records during sequential reruns.

## Expected Initial Inventory

| Category | Products |
|---|---:|
| Console Games | 45 |
| PC Games | 19 |
| Gaming Accessories | 23 |
| Handheld Consoles | 15 |
| Gunpla Model Kits | 30 |
| Pokémon TCG | 20 |
| Yu-Gi-Oh! TCG | 20 |
| Magic: The Gathering | 20 |
| **Total** | **192** |

## Inventory Verification

Execute the following SQL statements:

```sql
USE videogamestore;

SELECT COUNT(*) AS total_categories
FROM categories;

SELECT COUNT(*) AS total_products
FROM products;
```

Expected initial results:

- Total categories: 8
- Total products: 192

Additional category and duplicate-name verification queries are available in Section 8 of the expansion script.

## API Verification

After starting the Spring Boot application, verify:

- `GET http://localhost:8080/categories`
- `GET http://localhost:8080/products`

Both requests should return HTTP 200 OK without authentication.

A freshly initialized database should return eight categories and 192 products.

## Demonstration Data

Product prices, stock quantities and demonstration accounts are intended for educational purposes. They do not represent live commercial inventory or current market prices.

## Data Preservation

The expansion script does not drop or truncate existing tables. Existing products, accounts, profiles, shopping carts and orders are preserved.

The original starter inventory contains some products with matching names. These records are intentionally retained.