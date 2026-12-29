 -- =====================================================
-- MYTHIC DROP - EXPANDED INVENTORY
-- =====================================================
-- Adds new inventory to the existing Mythic Drop database.
-- Preserves existing products, customers, carts and orders.
-- =====================================================

USE videogamestore;

-- =====================================================
-- SECTION 1: EXPANDED PRODUCT CATEGORIES
-- =====================================================

START TRANSACTION;

-- Add handheld gaming consoles.
INSERT INTO categories (name, description)
SELECT
    'Handheld Consoles',
    'Portable gaming systems from Nintendo, Sony, Valve and ASUS.'
WHERE NOT EXISTS (
    SELECT 1
    FROM categories
    WHERE name = 'Handheld Consoles'
);

-- Add Gundam plastic model kits.
INSERT INTO categories (name, description)
SELECT
    'Gunpla Model Kits',
    'Gundam model kits including EG, HG, RG, MG, PG and SD grades.'
WHERE NOT EXISTS (
    SELECT 1
    FROM categories
    WHERE name = 'Gunpla Model Kits'
);

-- Add Pokemon trading card products.
INSERT INTO categories (name, description)
SELECT
    'Pokémon TCG',
    'Pokemon trading card booster packs, boxes, bundles and Elite Trainer Boxes.'
WHERE NOT EXISTS (
    SELECT 1
    FROM categories
    WHERE name = 'Pokémon TCG'
);

-- Add Yu-Gi-Oh! trading card products.
INSERT INTO categories (name, description)
SELECT
    'Yu-Gi-Oh! TCG',
    'Yu-Gi-Oh! booster packs, booster boxes, structure decks and collectible tins.'
WHERE NOT EXISTS (
    SELECT 1
    FROM categories
    WHERE name = 'Yu-Gi-Oh! TCG'
);

-- Add Magic: The Gathering products.
INSERT INTO categories (name, description)
SELECT
    'Magic: The Gathering',
    'Magic trading card boosters, booster boxes and Commander decks.'
WHERE NOT EXISTS (
    SELECT 1
    FROM categories
    WHERE name = 'Magic: The Gathering'
);

COMMIT;

-- =====================================================
-- SECTION 2: GUNPLA MODEL KITS
-- =====================================================

-- =====================================================
-- SECTION 3: POKEMON VIDEO GAMES
-- =====================================================

-- =====================================================
-- SECTION 4: HANDHELD CONSOLES
-- =====================================================

-- =====================================================
-- SECTION 5: POKEMON TCG
-- =====================================================

-- =====================================================
-- SECTION 6: YU-GI-OH! TCG
-- =====================================================

-- =====================================================
-- SECTION 7: MAGIC: THE GATHERING
-- =====================================================
