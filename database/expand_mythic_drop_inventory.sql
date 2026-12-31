-- =====================================================
-- MYTHIC DROP - EXPANDED INVENTORY
-- =====================================================
-- Adds new inventory to the existing Mythic Drop database.
-- Retains product IDs, customers, carts and orders.
-- =====================================================

-- ============================================================
-- MYTHIC DROP GAME STORE
-- Expanded Inventory Seed Script
-- ============================================================
--
-- Project: Java Spring Boot E-Commerce Capstone
--
-- Purpose:
-- Expands the original video game store database with
-- additional gaming, collectible and trading card products.
--
-- Inventory additions:
--   Gunpla Model Kits       : 30 products
--   Pokemon Video Games     : 25 products
--   Handheld Consoles       : 15 products
--   Pokemon TCG             : 20 products
--   Yu-Gi-Oh! TCG           : 20 products
--   Magic: The Gathering    : 20 products
--
--   Additional console games: 18 products
--   Additional PC games     : 10 products
--   Gaming accessories      : 22 products
--   Collectibles            : 22 products
--
-- Original inventory        :  62 products
-- Additional inventory      : 202 products
-- Expected initial total    : 264 products
-- Expected categories       :   9 categories
--
-- Execution instructions:
--   1. Initialize the original database if it does not exist.
--   2. Execute this expansion script.
--   3. Verify the inventory using the queries in Section 9.
--
-- Safety:
--   This script does not drop or truncate existing tables.
--   Section 8B updates five starter listings in place.
--   Duplicate checks allow sequential script reruns.
--   Product prices and stock quantities are demonstration data.
--
-- ============================================================

USE videogamestore;
SET NAMES utf8mb4;

-- Run in a dedicated session. Stop on any error and issue ROLLBACK.
-- For a preview, change the final COMMIT to ROLLBACK before running.
START TRANSACTION;

-- =====================================================
-- SECTION 1: EXPANDED PRODUCT CATEGORIES
-- =====================================================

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

-- =====================================================
-- SECTION 2: GUNPLA MODEL KITS
-- =====================================================
-- Insert Gunpla products using the actual category ID.
-- Skip products that already exist in this category.

INSERT INTO products
(
    name,
    price,
    category_id,
    description,
    subcategory,
    image_url,
    stock,
    featured
)
SELECT
    g.name,
    g.price,
    c.category_id,
    g.description,
    g.subcategory,
    g.image_url,
    g.stock,
    g.featured
FROM
(
    -- ENTRY GRADE (EG) - 3 PRODUCTS

    SELECT
        'EG RX-78-2 Gundam 1/144' AS name,
        9.99 AS price,
        'Bandai Spirits Entry Grade RX-78-2 Gundam. Beginner-friendly 1/144 scale model kit.' AS description,
        'EG' AS subcategory,
        'gunpla-eg-rx-78-2.jpg' AS image_url,
        40 AS stock,
        1 AS featured

    UNION ALL SELECT
        'EG Strike Gundam 1/144',
        10.99,
        'Bandai Spirits Entry Grade Strike Gundam from Gundam SEED.',
        'EG', 'gunpla-eg-strike.jpg', 35, 0

    UNION ALL SELECT
        'EG Nu Gundam 1/144',
        12.99,
        'Bandai Spirits Entry Grade Nu Gundam from Chars Counterattack.',
        'EG', 'gunpla-eg-nu.jpg', 30, 0

    -- HIGH GRADE (HG) - 9 PRODUCTS

    UNION ALL SELECT
        'HG RX-78-2 Gundam Revive 1/144',
        16.99,
        'High Grade Universal Century RX-78-2 Gundam with updated articulation.',
        'HG', 'gunpla-hg-rx-78-2-revive.jpg', 30, 0

    UNION ALL SELECT
        'HG Gundam Aerial 1/144',
        19.99,
        'Bandai Spirits High Grade Gundam Aerial from The Witch from Mercury.',
        'HG', 'gunpla-hg-aerial.jpg', 35, 1

    UNION ALL SELECT
        'HG Gundam Aerial Rebuild 1/144',
        22.99,
        'High Grade upgraded Gundam Aerial Rebuild from The Witch from Mercury.',
        'HG', 'gunpla-hg-aerial-rebuild.jpg', 25, 0

    UNION ALL SELECT
        'HG Gundam Calibarn 1/144',
        24.99,
        'High Grade Gundam Calibarn with distinctive weapon and armor design.',
        'HG', 'gunpla-hg-calibarn.jpg', 25, 1

    UNION ALL SELECT
        'HG Gundam Barbatos 1/144',
        17.99,
        'High Grade Gundam Barbatos from Iron-Blooded Orphans.',
        'HG', 'gunpla-hg-barbatos.jpg', 30, 0

    UNION ALL SELECT
        'HG Gundam Barbatos Lupus Rex 1/144',
        21.99,
        'High Grade Barbatos Lupus Rex with distinctive claws and tail weapon.',
        'HG', 'gunpla-hg-barbatos-lupus-rex.jpg', 20, 0

    UNION ALL SELECT
        'HG Gundam Lfrith 1/144',
        19.99,
        'High Grade Gundam Lfrith from The Witch from Mercury Prologue.',
        'HG', 'gunpla-hg-lfrith.jpg', 25, 0

    UNION ALL SELECT
        'HG Unicorn Gundam Destroy Mode 1/144',
        26.99,
        'High Grade Unicorn Gundam featuring its Destroy Mode armor.',
        'HG', 'gunpla-hg-unicorn-destroy.jpg', 20, 0

    UNION ALL SELECT
        'HG Sinanju 1/144',
        29.99,
        'High Grade Sinanju from Mobile Suit Gundam Unicorn.',
        'HG', 'gunpla-hg-sinanju.jpg', 15, 0

    -- REAL GRADE (RG) - 6 PRODUCTS

    UNION ALL SELECT
        'RG RX-78-2 Gundam 2.0 1/144',
        39.99,
        'Real Grade RX-78-2 Gundam 2.0 with updated construction and articulation.',
        'RG', 'gunpla-rg-rx-78-2-20.jpg', 25, 1

    UNION ALL SELECT
        'RG Nu Gundam 1/144',
        54.99,
        'Real Grade Nu Gundam featuring detailed armor and fin funnels.',
        'RG', 'gunpla-rg-nu.jpg', 20, 1

    UNION ALL SELECT
        'RG Hi-Nu Gundam 1/144',
        64.99,
        'Real Grade Hi-Nu Gundam with detailed armor and fin funnel equipment.',
        'RG', 'gunpla-rg-hi-nu.jpg', 15, 1

    UNION ALL SELECT
        'RG Sazabi 1/144',
        59.99,
        'Real Grade Sazabi from Chars Counterattack with detailed red armor.',
        'RG', 'gunpla-rg-sazabi.jpg', 15, 0

    UNION ALL SELECT
        'RG Unicorn Gundam 1/144',
        49.99,
        'Real Grade Unicorn Gundam with transformation features.',
        'RG', 'gunpla-rg-unicorn.jpg', 20, 0

    UNION ALL SELECT
        'RG Wing Gundam Zero EW 1/144',
        34.99,
        'Real Grade Wing Gundam Zero from Gundam Wing Endless Waltz.',
        'RG', 'gunpla-rg-wing-zero-ew.jpg', 20, 0

    -- MASTER GRADE (MG) - 6 PRODUCTS

    UNION ALL SELECT
        'MG RX-78-2 Gundam 3.0 1/100',
        59.99,
        'Master Grade RX-78-2 Gundam 3.0 with detailed armor and internal structure.',
        'MG', 'gunpla-mg-rx-78-2-30.jpg', 15, 0

    UNION ALL SELECT
        'MG Gundam Barbatos 1/100',
        64.99,
        'Master Grade Gundam Barbatos with a detailed Gundam Frame.',
        'MG', 'gunpla-mg-barbatos.jpg', 20, 1

    UNION ALL SELECT
        'MG Freedom Gundam 2.0 1/100',
        54.99,
        'Master Grade Freedom Gundam from Gundam SEED with articulated wings.',
        'MG', 'gunpla-mg-freedom-20.jpg', 15, 0

    UNION ALL SELECT
        'MG Wing Gundam Zero EW Ver.Ka 1/100',
        74.99,
        'Master Grade Wing Gundam Zero Endless Waltz Ver.Ka.',
        'MG', 'gunpla-mg-wing-zero-ver-ka.jpg', 12, 0

    UNION ALL SELECT
        'MG Nu Gundam Ver.Ka 1/100',
        79.99,
        'Master Grade Nu Gundam Ver.Ka with detailed armor and fin funnels.',
        'MG', 'gunpla-mg-nu-ver-ka.jpg', 12, 0

    UNION ALL SELECT
        'MG Sazabi Ver.Ka 1/100',
        89.99,
        'Master Grade Sazabi Ver.Ka featuring detailed mechanical construction.',
        'MG', 'gunpla-mg-sazabi-ver-ka.jpg', 10, 1

    -- PERFECT GRADE (PG) - 3 PRODUCTS

    UNION ALL SELECT
        'PG Unleashed RX-78-2 Gundam 1/60',
        299.99,
        'Premium Perfect Grade Unleashed RX-78-2 Gundam with layered construction.',
        'PG', 'gunpla-pg-unleashed-rx-78-2.jpg', 5, 1

    UNION ALL SELECT
        'PG Unicorn Gundam 1/60',
        249.99,
        'Perfect Grade Unicorn Gundam with large-scale transforming armor.',
        'PG', 'gunpla-pg-unicorn.jpg', 5, 0

    UNION ALL SELECT
        'PG Strike Gundam 1/60',
        199.99,
        'Perfect Grade Strike Gundam with detailed mechanical construction.',
        'PG', 'gunpla-pg-strike.jpg', 6, 0

    -- SUPER DEFORMED (SD) - 3 PRODUCTS

    UNION ALL SELECT
        'SD RX-78-2 Gundam EX Standard',
        8.99,
        'Super Deformed RX-78-2 Gundam with compact stylized proportions.',
        'SD', 'gunpla-sd-rx-78-2.jpg', 40, 0

    UNION ALL SELECT
        'SD Gundam Aerial EX Standard',
        9.99,
        'Super Deformed Gundam Aerial from The Witch from Mercury.',
        'SD', 'gunpla-sd-aerial.jpg', 35, 0

    UNION ALL SELECT
        'SD Gundam Barbatos EX Standard',
        8.99,
        'Super Deformed Gundam Barbatos from Iron-Blooded Orphans.',
        'SD', 'gunpla-sd-barbatos.jpg', 35, 0

) AS g

JOIN categories c
    ON c.name = 'Gunpla Model Kits'

WHERE NOT EXISTS
(
    SELECT 1
    FROM products p
    WHERE p.name = g.name
      AND p.category_id = c.category_id
);

-- =====================================================
-- SECTION 3: POKEMON VIDEO GAMES
-- =====================================================

-- Add Pokemon video games to the existing Console Games category.
-- Use platform names as subcategories.
-- Preserve existing products when the script is executed again.

INSERT INTO products
(
    name,
    price,
    category_id,
    description,
    subcategory,
    image_url,
    stock,
    featured
)
SELECT
    g.name,
    g.price,
    c.category_id,
    g.description,
    g.subcategory,
    g.image_url,
    g.stock,
    g.featured
FROM
(
    -- GAME BOY / GAME BOY COLOR - 4 PRODUCTS

    SELECT
        'Pokémon Red Version' AS name,
        79.99 AS price,
        'Pre-owned Game Boy cartridge. Explore the Kanto region and become a Pokemon Champion.' AS description,
        'Game Boy' AS subcategory,
        'pokemon-red.jpg' AS image_url,
        8 AS stock,
        1 AS featured

    UNION ALL SELECT
        'Pokémon Blue Version',
        74.99,
        'Pre-owned Game Boy cartridge featuring the original Kanto adventure.',
        'Game Boy', 'pokemon-blue.jpg', 8, 0

    UNION ALL SELECT
        'Pokémon Yellow Version',
        89.99,
        'Pre-owned Game Boy cartridge featuring Pikachu as your starting partner.',
        'Game Boy', 'pokemon-yellow.jpg', 6, 0

    UNION ALL SELECT
        'Pokémon Crystal Version',
        149.99,
        'Pre-owned Game Boy Color cartridge featuring the Johto region and Suicune.',
        'Game Boy Color', 'pokemon-crystal.jpg', 5, 1

    -- GAME BOY ADVANCE - 4 PRODUCTS

    UNION ALL SELECT
        'Pokémon Ruby Version',
        89.99,
        'Pre-owned Game Boy Advance cartridge featuring the Hoenn region and Groudon.',
        'Game Boy Advance', 'pokemon-ruby.jpg', 8, 0

    UNION ALL SELECT
        'Pokémon Sapphire Version',
        89.99,
        'Pre-owned Game Boy Advance cartridge featuring the Hoenn region and Kyogre.',
        'Game Boy Advance', 'pokemon-sapphire.jpg', 8, 0

    UNION ALL SELECT
        'Pokémon Emerald Version',
        199.99,
        'Pre-owned Game Boy Advance cartridge featuring Rayquaza and the Battle Frontier.',
        'Game Boy Advance', 'pokemon-emerald.jpg', 5, 1

    UNION ALL SELECT
        'Pokémon FireRed Version',
        129.99,
        'Pre-owned Game Boy Advance remake of the original Pokemon Red adventure.',
        'Game Boy Advance', 'pokemon-firered.jpg', 7, 1

    -- NINTENDO DS - 6 PRODUCTS

    UNION ALL SELECT
        'Pokémon Platinum Version',
        139.99,
        'Pre-owned Nintendo DS game featuring the Sinnoh region and Distortion World.',
        'Nintendo DS', 'pokemon-platinum.jpg', 6, 1

    UNION ALL SELECT
        'Pokémon HeartGold Version',
        159.99,
        'Pre-owned Nintendo DS remake featuring Johto, Kanto and Ho-Oh.',
        'Nintendo DS', 'pokemon-heartgold.jpg', 5, 1

    UNION ALL SELECT
        'Pokémon SoulSilver Version',
        159.99,
        'Pre-owned Nintendo DS remake featuring Johto, Kanto and Lugia.',
        'Nintendo DS', 'pokemon-soulsilver.jpg', 5, 1

    UNION ALL SELECT
        'Pokémon Black Version',
        89.99,
        'Pre-owned Nintendo DS game featuring the Unova region and Reshiram.',
        'Nintendo DS', 'pokemon-black.jpg', 8, 0

    UNION ALL SELECT
        'Pokémon White Version',
        89.99,
        'Pre-owned Nintendo DS game featuring the Unova region and Zekrom.',
        'Nintendo DS', 'pokemon-white.jpg', 8, 0

    UNION ALL SELECT
        'Pokémon Black 2 Version',
        149.99,
        'Pre-owned Nintendo DS sequel featuring an expanded Unova adventure.',
        'Nintendo DS', 'pokemon-black-2.jpg', 5, 1

    -- NINTENDO 3DS - 5 PRODUCTS

    UNION ALL SELECT
        'Pokémon X',
        39.99,
        'Pre-owned Nintendo 3DS game featuring the Kalos region and Mega Evolution.',
        'Nintendo 3DS', 'pokemon-x.jpg', 15, 0

    UNION ALL SELECT
        'Pokémon Y',
        39.99,
        'Pre-owned Nintendo 3DS game featuring Kalos and the legendary Pokemon Yveltal.',
        'Nintendo 3DS', 'pokemon-y.jpg', 15, 0

    UNION ALL SELECT
        'Pokémon Omega Ruby',
        49.99,
        'Pre-owned Nintendo 3DS remake of Pokemon Ruby with Mega Evolution.',
        'Nintendo 3DS', 'pokemon-omega-ruby.jpg', 12, 0

    UNION ALL SELECT
        'Pokémon Alpha Sapphire',
        49.99,
        'Pre-owned Nintendo 3DS remake of Pokemon Sapphire with updated gameplay.',
        'Nintendo 3DS', 'pokemon-alpha-sapphire.jpg', 12, 0

    UNION ALL SELECT
        'Pokémon Ultra Sun',
        49.99,
        'Pre-owned Nintendo 3DS game featuring an expanded Alola adventure.',
        'Nintendo 3DS', 'pokemon-ultra-sun.jpg', 10, 0

    -- NINTENDO SWITCH - 6 PRODUCTS

    UNION ALL SELECT
        'Pokémon Sword',
        59.99,
        'New physical Nintendo Switch game featuring the Galar region and Zacian.',
        'Nintendo Switch', 'pokemon-sword.jpg', 25, 0

    UNION ALL SELECT
        'Pokémon Shield',
        59.99,
        'New physical Nintendo Switch game featuring the Galar region and Zamazenta.',
        'Nintendo Switch', 'pokemon-shield.jpg', 25, 0

    UNION ALL SELECT
        'Pokémon Scarlet',
        59.99,
        'New physical Nintendo Switch game featuring an open-world Paldea adventure.',
        'Nintendo Switch', 'pokemon-scarlet.jpg', 30, 1

    UNION ALL SELECT
        'Pokémon Violet',
        59.99,
        'New physical Nintendo Switch game featuring Paldea and the legendary Miraidon.',
        'Nintendo Switch', 'pokemon-violet.jpg', 30, 1

    UNION ALL SELECT
        'Pokémon Legends: Arceus',
        59.99,
        'New physical Nintendo Switch game featuring the ancient Hisui region.',
        'Nintendo Switch', 'pokemon-legends-arceus.jpg', 25, 1

    UNION ALL SELECT
        'Pokémon Legends: Z-A',
        59.99,
        'New physical Nintendo Switch game featuring Lumiose City and Mega Evolution.',
        'Nintendo Switch', 'pokemon-legends-za.jpg', 35, 1

) AS g

JOIN categories c
    ON c.name = 'Console Games'

WHERE NOT EXISTS
(
    SELECT 1
    FROM products p
    WHERE p.name = g.name
      AND p.category_id = c.category_id
);

-- =====================================================
-- SECTION 4: HANDHELD CONSOLES
-- =====================================================
-- Add handheld consoles to the existing category.
-- Use manufacturer names as product subcategories.
-- Prevent duplicate products when rerunning the script.
INSERT INTO products
(
    name,
    price,
    category_id,
    description,
    subcategory,
    image_url,
    stock,
    featured
)
SELECT
    h.name,
    h.price,
    c.category_id,
    h.description,
    h.subcategory,
    h.image_url,
    h.stock,
    h.featured
FROM
(
    -- NINTENDO - 10 PRODUCTS

    SELECT
        'Nintendo Game Boy' AS name,
        89.99 AS price,
        'Pre-owned original Nintendo handheld console with a monochrome display.' AS description,
        'Nintendo' AS subcategory,
        'nintendo-game-boy.jpg' AS image_url,
        8 AS stock,
        0 AS featured

    UNION ALL SELECT
        'Nintendo Game Boy Color',
        99.99,
        'Pre-owned handheld console with a color display and classic Game Boy compatibility.',
        'Nintendo', 'nintendo-game-boy-color.jpg', 10, 1

    UNION ALL SELECT
        'Nintendo Game Boy Advance',
        109.99,
        'Pre-owned 32-bit handheld console supporting Game Boy Advance cartridges.',
        'Nintendo', 'nintendo-game-boy-advance.jpg', 10, 0

    UNION ALL SELECT
        'Nintendo Game Boy Advance SP',
        139.99,
        'Pre-owned folding handheld console with an illuminated screen and rechargeable battery.',
        'Nintendo', 'nintendo-game-boy-advance-sp.jpg', 8, 1

    UNION ALL SELECT
        'Nintendo DS Lite',
        79.99,
        'Pre-owned dual-screen handheld console with Nintendo DS and Game Boy Advance support.',
        'Nintendo', 'nintendo-ds-lite.jpg', 12, 0

    UNION ALL SELECT
        'Nintendo DSi',
        89.99,
        'Pre-owned dual-screen handheld console featuring built-in cameras.',
        'Nintendo', 'nintendo-dsi.jpg', 10, 0

    UNION ALL SELECT
        'Nintendo 3DS',
        149.99,
        'Pre-owned handheld console featuring glasses-free 3D gaming and Nintendo DS compatibility.',
        'Nintendo', 'nintendo-3ds.jpg', 8, 0

    UNION ALL SELECT
        'New Nintendo 3DS XL',
        249.99,
        'Pre-owned enhanced Nintendo 3DS system with larger screens and improved processing power.',
        'Nintendo', 'new-nintendo-3ds-xl.jpg', 6, 1

    UNION ALL SELECT
        'Nintendo Switch Lite',
        199.99,
        'New compact Nintendo Switch system designed for handheld gaming.',
        'Nintendo', 'nintendo-switch-lite.jpg', 20, 1

    UNION ALL SELECT
        'Nintendo Switch OLED',
        349.99,
        'New hybrid gaming console featuring a seven-inch OLED display and TV docking support.',
        'Nintendo', 'nintendo-switch-oled.jpg', 15, 1

    -- SONY - 2 PRODUCTS

    UNION ALL SELECT
        'Sony PSP 3000',
        119.99,
        'Pre-owned PlayStation Portable system supporting UMD games and digital media.',
        'Sony', 'sony-psp-3000.jpg', 10, 0

    UNION ALL SELECT
        'Sony PlayStation Vita',
        189.99,
        'Pre-owned PlayStation handheld console featuring dual analog sticks and touchscreen controls.',
        'Sony', 'sony-playstation-vita.jpg', 8, 1

    -- VALVE - 2 PRODUCTS

    UNION ALL SELECT
        'Valve Steam Deck LCD 256GB',
        399.99,
        'Handheld gaming PC featuring a seven-inch LCD display and 256GB SSD storage.',
        'Valve', 'valve-steam-deck-lcd.jpg', 12, 0

    UNION ALL SELECT
        'Valve Steam Deck OLED 512GB',
        549.99,
        'Handheld gaming PC featuring a 7.4-inch OLED display and 512GB SSD storage.',
        'Valve', 'valve-steam-deck-oled.jpg', 10, 1

    -- ASUS - 1 PRODUCT

    UNION ALL SELECT
        'ASUS ROG Ally Z1 Extreme',
        599.99,
        'Windows handheld gaming PC featuring an AMD Ryzen Z1 Extreme processor and 120Hz display.',
        'ASUS', 'asus-rog-ally-z1-extreme.jpg', 10, 1

) AS h

JOIN categories c
    ON c.name = 'Handheld Consoles'

WHERE NOT EXISTS
(
    SELECT 1
    FROM products p
    WHERE p.name = h.name
      AND p.category_id = c.category_id
);

-- =====================================================
-- SECTION 5: POKEMON TCG
-- =====================================================

-- Add sealed Pokemon TCG products.
-- Organize products by packaging type.
-- Prevent duplicate products when rerunning the script.

INSERT INTO products
(
    name,
    price,
    category_id,
    description,
    subcategory,
    image_url,
    stock,
    featured
)
SELECT
    t.name,
    t.price,
    c.category_id,
    t.description,
    t.subcategory,
    t.image_url,
    t.stock,
    t.featured
FROM
(
    -- BOOSTER PACKS - 12 PRODUCTS

    SELECT
        'Pokemon TCG Scarlet & Violet Booster Pack' AS name,
        4.49 AS price,
        'Sealed booster pack from the Scarlet & Violet base expansion featuring Pokemon ex cards.' AS description,
        'Booster Pack' AS subcategory,
        'pokemon-tcg-scarlet-violet-pack.jpg' AS image_url,
        100 AS stock,
        0 AS featured

    UNION ALL SELECT
        'Pokemon TCG Paldea Evolved Booster Pack',
        4.99,
        'Sealed booster pack featuring Pokemon from the Paldea region and illustration rare cards.',
        'Booster Pack', 'pokemon-tcg-paldea-evolved-pack.jpg', 80, 0

    UNION ALL SELECT
        'Pokemon TCG Obsidian Flames Booster Pack',
        4.49,
        'Sealed booster pack from the expansion featuring type-shifted Tera Pokemon ex.',
        'Booster Pack', 'pokemon-tcg-obsidian-flames-pack.jpg', 80, 0

    UNION ALL SELECT
        'Pokemon TCG 151 Booster Pack',
        12.99,
        'Individual sealed booster pack celebrating the original 151 Kanto Pokemon.',
        'Booster Pack', 'pokemon-tcg-151-pack.jpg', 50, 1

    UNION ALL SELECT
        'Pokemon TCG Paradox Rift Booster Pack',
        4.49,
        'Sealed booster pack featuring Ancient and Future Pokemon from the Paradox Rift expansion.',
        'Booster Pack', 'pokemon-tcg-paradox-rift-pack.jpg', 80, 0

    UNION ALL SELECT
        'Pokemon TCG Paldean Fates Booster Pack',
        7.99,
        'Individual sealed booster pack from the expansion featuring Shiny Pokemon.',
        'Booster Pack', 'pokemon-tcg-paldean-fates-pack.jpg', 60, 1

    UNION ALL SELECT
        'Pokemon TCG Temporal Forces Booster Pack',
        4.49,
        'Sealed booster pack featuring Ancient and Future Pokemon and ACE SPEC cards.',
        'Booster Pack', 'pokemon-tcg-temporal-forces-pack.jpg', 80, 0

    UNION ALL SELECT
        'Pokemon TCG Twilight Masquerade Booster Pack',
        5.99,
        'Sealed booster pack featuring Pokemon from Kitakami and the Twilight Masquerade expansion.',
        'Booster Pack', 'pokemon-tcg-twilight-masquerade-pack.jpg', 70, 1

    UNION ALL SELECT
        'Pokemon TCG Shrouded Fable Booster Pack',
        4.99,
        'Individual sealed booster pack featuring Pecharunt and the Loyal Three.',
        'Booster Pack', 'pokemon-tcg-shrouded-fable-pack.jpg', 60, 0

    UNION ALL SELECT
        'Pokemon TCG Stellar Crown Booster Pack',
        4.49,
        'Sealed booster pack from the expansion featuring Stellar Tera Pokemon ex.',
        'Booster Pack', 'pokemon-tcg-stellar-crown-pack.jpg', 90, 0

    UNION ALL SELECT
        'Pokemon TCG Surging Sparks Booster Pack',
        6.99,
        'Sealed booster pack from the expansion featuring Stellar Tera Pikachu ex.',
        'Booster Pack', 'pokemon-tcg-surging-sparks-pack.jpg', 80, 1

    UNION ALL SELECT
        'Pokemon TCG Prismatic Evolutions Booster Pack',
        9.99,
        'Individual sealed booster pack from the expansion celebrating Eevee and its Evolutions.',
        'Booster Pack', 'pokemon-tcg-prismatic-evolutions-pack.jpg', 60, 1

    -- BOOSTER BOXES - 3 PRODUCTS

    UNION ALL SELECT
        'Pokemon TCG Paldea Evolved Booster Box',
        149.99,
        'Factory-sealed booster display containing 36 Paldea Evolved booster packs.',
        'Booster Box', 'pokemon-tcg-paldea-evolved-box.jpg', 12, 0

    UNION ALL SELECT
        'Pokemon TCG Twilight Masquerade Booster Box',
        159.99,
        'Factory-sealed booster display containing 36 Twilight Masquerade booster packs.',
        'Booster Box', 'pokemon-tcg-twilight-masquerade-box.jpg', 12, 1

    UNION ALL SELECT
        'Pokemon TCG Surging Sparks Booster Box',
        179.99,
        'Factory-sealed booster display containing 36 Surging Sparks booster packs.',
        'Booster Box', 'pokemon-tcg-surging-sparks-box.jpg', 15, 1

    -- BOOSTER BUNDLES - 2 PRODUCTS

    UNION ALL SELECT
        'Pokemon TCG 151 Booster Bundle',
        49.99,
        'Factory-sealed bundle containing six Pokemon 151 booster packs.',
        'Booster Bundle', 'pokemon-tcg-151-bundle.jpg', 25, 1

    UNION ALL SELECT
        'Pokemon TCG Prismatic Evolutions Booster Bundle',
        39.99,
        'Factory-sealed bundle containing six Prismatic Evolutions booster packs.',
        'Booster Bundle', 'pokemon-tcg-prismatic-evolutions-bundle.jpg', 30, 1

    -- ELITE TRAINER BOXES - 3 PRODUCTS

    UNION ALL SELECT
        'Pokemon TCG Paldean Fates Elite Trainer Box',
        59.99,
        'Sealed Elite Trainer Box containing nine booster packs, a promo card and gameplay accessories.',
        'Elite Trainer Box', 'pokemon-tcg-paldean-fates-etb.jpg', 20, 0

    UNION ALL SELECT
        'Pokemon TCG Surging Sparks Elite Trainer Box',
        54.99,
        'Sealed Elite Trainer Box containing nine booster packs, a promo card, sleeves and gameplay accessories.',
        'Elite Trainer Box', 'pokemon-tcg-surging-sparks-etb.jpg', 25, 1

    UNION ALL SELECT
        'Pokemon TCG Prismatic Evolutions Elite Trainer Box',
        79.99,
        'Sealed Elite Trainer Box containing nine booster packs, an Eevee promo card and gameplay accessories.',
        'Elite Trainer Box', 'pokemon-tcg-prismatic-evolutions-etb.jpg', 20, 1

) AS t

JOIN categories c
    ON c.name = 'Pokémon TCG'

WHERE NOT EXISTS
(
    SELECT 1
    FROM products p
    WHERE p.name = t.name
      AND p.category_id = c.category_id
);

-- =====================================================
-- SECTION 6: YU-GI-OH! TCG
-- =====================================================

-- Add sealed Yu-Gi-Oh! TCG products.
-- Organize products by packaging type.
-- Prevent duplicate products when rerunning the script.

INSERT INTO products
(
    name,
    price,
    category_id,
    description,
    subcategory,
    image_url,
    stock,
    featured
)
SELECT
    y.name,
    y.price,
    c.category_id,
    y.description,
    y.subcategory,
    y.image_url,
    y.stock,
    y.featured
FROM
(
    -- BOOSTER PACKS - 12 PRODUCTS

    SELECT
        'Yu-Gi-Oh! Legend of Blue Eyes White Dragon Booster Pack' AS name,
        5.99 AS price,
        'Sealed anniversary reprint booster pack featuring classic cards from the original Yu-Gi-Oh! expansion.' AS description,
        'Booster Pack' AS subcategory,
        'yugioh-legend-blue-eyes-pack.jpg' AS image_url,
        80 AS stock,
        1 AS featured

    UNION ALL SELECT
        'Yu-Gi-Oh! Metal Raiders Booster Pack',
        4.99,
        'Sealed anniversary reprint booster pack featuring classic monsters, traps and fusion cards.',
        'Booster Pack', 'yugioh-metal-raiders-pack.jpg', 70, 0

    UNION ALL SELECT
        'Yu-Gi-Oh! Spell Ruler Booster Pack',
        4.49,
        'Sealed anniversary reprint booster pack featuring classic spell cards and Toon monsters.',
        'Booster Pack', 'yugioh-spell-ruler-pack.jpg', 70, 0

    UNION ALL SELECT
        'Yu-Gi-Oh! Pharaoh''s Servant Booster Pack',
        4.49,
        'Sealed anniversary reprint booster pack featuring classic monsters and powerful trap cards.',
        'Booster Pack', 'yugioh-pharaohs-servant-pack.jpg', 60, 0

    UNION ALL SELECT
        'Yu-Gi-Oh! Invasion of Chaos Booster Pack',
        5.99,
        'Sealed anniversary reprint booster pack featuring iconic Chaos monsters.',
        'Booster Pack', 'yugioh-invasion-of-chaos-pack.jpg', 60, 1

    UNION ALL SELECT
        'Yu-Gi-Oh! Age of Overlord Booster Pack',
        5.49,
        'Sealed booster pack featuring new strategies and support for existing archetypes.',
        'Booster Pack', 'yugioh-age-of-overlord-pack.jpg', 80, 1

    UNION ALL SELECT
        'Yu-Gi-Oh! Phantom Nightmare Booster Pack',
        4.49,
        'Sealed booster pack introducing new archetypes and support for established strategies.',
        'Booster Pack', 'yugioh-phantom-nightmare-pack.jpg', 80, 0

    UNION ALL SELECT
        'Yu-Gi-Oh! Legacy of Destruction Booster Pack',
        4.49,
        'Sealed booster pack featuring new cards inspired by classic monsters and modern strategies.',
        'Booster Pack', 'yugioh-legacy-of-destruction-pack.jpg', 80, 0

    UNION ALL SELECT
        'Yu-Gi-Oh! The Infinite Forbidden Booster Pack',
        4.99,
        'Sealed booster pack featuring Exodia-themed support and new competitive strategies.',
        'Booster Pack', 'yugioh-infinite-forbidden-pack.jpg', 90, 1

    UNION ALL SELECT
        'Yu-Gi-Oh! Rage of the Abyss Booster Pack',
        4.99,
        'Sealed booster pack featuring WATER monster support and additional archetype cards.',
        'Booster Pack', 'yugioh-rage-of-the-abyss-pack.jpg', 90, 0

    UNION ALL SELECT
        'Yu-Gi-Oh! 25th Anniversary Rarity Collection Booster Pack',
        7.99,
        'Sealed specialty booster pack featuring popular cards in multiple foil rarities.',
        'Booster Pack', 'yugioh-rarity-collection-pack.jpg', 70, 1

    UNION ALL SELECT
        'Yu-Gi-Oh! Quarter Century Bonanza Booster Pack',
        6.99,
        'Sealed specialty booster pack featuring collectible foil cards and nostalgic reprints.',
        'Booster Pack', 'yugioh-quarter-century-bonanza-pack.jpg', 80, 1

    -- BOOSTER BOXES - 4 PRODUCTS

    UNION ALL SELECT
        'Yu-Gi-Oh! Age of Overlord Booster Box',
        99.99,
        'Factory-sealed booster display containing 24 Age of Overlord booster packs.',
        'Booster Box', 'yugioh-age-of-overlord-box.jpg', 15, 1

    UNION ALL SELECT
        'Yu-Gi-Oh! Legacy of Destruction Booster Box',
        79.99,
        'Factory-sealed booster display containing 24 Legacy of Destruction booster packs.',
        'Booster Box', 'yugioh-legacy-of-destruction-box.jpg', 15, 0

    UNION ALL SELECT
        'Yu-Gi-Oh! The Infinite Forbidden Booster Box',
        89.99,
        'Factory-sealed booster display containing 24 The Infinite Forbidden booster packs.',
        'Booster Box', 'yugioh-infinite-forbidden-box.jpg', 20, 1

    UNION ALL SELECT
        'Yu-Gi-Oh! Rage of the Abyss Booster Box',
        89.99,
        'Factory-sealed booster display containing 24 Rage of the Abyss booster packs.',
        'Booster Box', 'yugioh-rage-of-the-abyss-box.jpg', 20, 0

    -- STRUCTURE DECKS - 3 PRODUCTS

    UNION ALL SELECT
        'Yu-Gi-Oh! Albaz Strike Structure Deck',
        14.99,
        'Sealed preconstructed structure deck featuring Fallen of Albaz and Fusion-based strategies.',
        'Structure Deck', 'yugioh-albaz-strike-deck.jpg', 30, 0

    UNION ALL SELECT
        'Yu-Gi-Oh! Fire Kings Structure Deck',
        12.99,
        'Sealed preconstructed structure deck featuring Fire King monsters and destruction-based strategies.',
        'Structure Deck', 'yugioh-fire-kings-deck.jpg', 35, 0

    UNION ALL SELECT
        'Yu-Gi-Oh! Blue-Eyes White Destiny Structure Deck',
        14.99,
        'Sealed preconstructed structure deck featuring Blue-Eyes White Dragon and supporting cards.',
        'Structure Deck', 'yugioh-blue-eyes-white-destiny-deck.jpg', 40, 1

    -- COLLECTIBLE TIN - 1 PRODUCT

    UNION ALL SELECT
        'Yu-Gi-Oh! 2024 Tin: Dueling Mirrors',
        24.99,
        'Sealed anniversary collectible tin containing three Mega-Packs featuring reprinted cards.',
        'Collectible Tin', 'yugioh-2024-dueling-mirrors-tin.jpg', 30, 1

) AS y

JOIN categories c
    ON c.name = 'Yu-Gi-Oh! TCG'

WHERE NOT EXISTS
(
    SELECT 1
    FROM products p
    WHERE p.name = y.name
      AND p.category_id = c.category_id
);

-- =====================================================
-- SECTION 7: MAGIC: THE GATHERING
-- =====================================================

-- Add sealed Magic: The Gathering products.
-- Organize products by packaging type.
-- Prevent duplicate products when rerunning the script.

INSERT INTO products
(
    name,
    price,
    category_id,
    description,
    subcategory,
    image_url,
    stock,
    featured
)
SELECT
    m.name,
    m.price,
    c.category_id,
    m.description,
    m.subcategory,
    m.image_url,
    m.stock,
    m.featured
FROM
(
    -- PLAY BOOSTERS - 8 PRODUCTS

    SELECT
        'MTG Murders at Karlov Manor Play Booster' AS name,
        4.99 AS price,
        'Sealed Play Booster featuring mysteries, detectives and investigations on Ravnica.' AS description,
        'Play Booster' AS subcategory,
        'mtg-karlov-manor-play-booster.jpg' AS image_url,
        80 AS stock,
        0 AS featured

    UNION ALL SELECT
        'MTG Outlaws of Thunder Junction Play Booster',
        4.99,
        'Sealed Play Booster featuring outlaws, frontier adventures and Western-inspired fantasy.',
        'Play Booster', 'mtg-thunder-junction-play-booster.jpg', 80, 0

    UNION ALL SELECT
        'MTG Modern Horizons 3 Play Booster',
        9.99,
        'Sealed Play Booster featuring powerful cards designed for the Modern format.',
        'Play Booster', 'mtg-modern-horizons-3-play-booster.jpg', 60, 1

    UNION ALL SELECT
        'MTG Bloomburrow Play Booster',
        5.49,
        'Sealed Play Booster featuring woodland creatures and animal-themed fantasy adventures.',
        'Play Booster', 'mtg-bloomburrow-play-booster.jpg', 90, 1

    UNION ALL SELECT
        'MTG Duskmourn: House of Horror Play Booster',
        5.49,
        'Sealed Play Booster featuring supernatural creatures and horror-inspired cards.',
        'Play Booster', 'mtg-duskmourn-play-booster.jpg', 80, 0

    UNION ALL SELECT
        'MTG Foundations Play Booster',
        5.49,
        'Sealed Play Booster featuring classic Magic cards and new cards for players of all experience levels.',
        'Play Booster', 'mtg-foundations-play-booster.jpg', 100, 1

    UNION ALL SELECT
        'MTG Aetherdrift Play Booster',
        4.99,
        'Sealed Play Booster featuring vehicles, racing teams and a multiversal racing competition.',
        'Play Booster', 'mtg-aetherdrift-play-booster.jpg', 80, 0

    UNION ALL SELECT
        'MTG Final Fantasy Play Booster',
        7.99,
        'Sealed Universes Beyond Play Booster featuring characters, creatures and locations from Final Fantasy.',
        'Play Booster', 'mtg-final-fantasy-play-booster.jpg', 100, 1

    -- COLLECTOR BOOSTERS - 4 PRODUCTS

    UNION ALL SELECT
        'MTG Modern Horizons 3 Collector Booster',
        39.99,
        'Sealed premium booster featuring foil cards and special card treatments from Modern Horizons 3.',
        'Collector Booster', 'mtg-modern-horizons-3-collector-booster.jpg', 30, 1

    UNION ALL SELECT
        'MTG Bloomburrow Collector Booster',
        24.99,
        'Sealed premium booster featuring foil cards and alternate artwork from Bloomburrow.',
        'Collector Booster', 'mtg-bloomburrow-collector-booster.jpg', 40, 1

    UNION ALL SELECT
        'MTG Duskmourn: House of Horror Collector Booster',
        24.99,
        'Sealed premium booster featuring foil cards and special horror-themed card treatments.',
        'Collector Booster', 'mtg-duskmourn-collector-booster.jpg', 40, 0

    UNION ALL SELECT
        'MTG Final Fantasy Collector Booster',
        49.99,
        'Sealed premium Universes Beyond booster featuring foil cards and collectible Final Fantasy artwork.',
        'Collector Booster', 'mtg-final-fantasy-collector-booster.jpg', 25, 1

    -- BOOSTER BOXES - 4 PRODUCTS

    UNION ALL SELECT
        'MTG Bloomburrow Play Booster Box',
        139.99,
        'Factory-sealed booster display containing 36 Bloomburrow Play Boosters.',
        'Booster Box', 'mtg-bloomburrow-play-booster-box.jpg', 15, 1

    UNION ALL SELECT
        'MTG Duskmourn: House of Horror Play Booster Box',
        139.99,
        'Factory-sealed booster display containing 36 Duskmourn Play Boosters.',
        'Booster Box', 'mtg-duskmourn-play-booster-box.jpg', 15, 0

    UNION ALL SELECT
        'MTG Foundations Play Booster Box',
        149.99,
        'Factory-sealed booster display containing 36 Foundations Play Boosters.',
        'Booster Box', 'mtg-foundations-play-booster-box.jpg', 20, 1

    UNION ALL SELECT
        'MTG Final Fantasy Play Booster Box',
        189.99,
        'Factory-sealed booster display containing 30 Final Fantasy Play Boosters.',
        'Booster Box', 'mtg-final-fantasy-play-booster-box.jpg', 20, 1

    -- COMMANDER DECKS - 4 PRODUCTS

    UNION ALL SELECT
        'MTG Bloomburrow Family Matters Commander Deck',
        49.99,
        'Sealed 100-card Commander deck featuring creature tokens and offspring strategies.',
        'Commander Deck', 'mtg-bloomburrow-family-matters-deck.jpg', 20, 0

    UNION ALL SELECT
        'MTG Bloomburrow Peace Offering Commander Deck',
        49.99,
        'Sealed 100-card Commander deck featuring political gameplay and shared resources.',
        'Commander Deck', 'mtg-bloomburrow-peace-offering-deck.jpg', 20, 0

    UNION ALL SELECT
        'MTG Final Fantasy Counter Blitz Commander Deck',
        69.99,
        'Sealed 100-card Commander deck inspired by Final Fantasy X and counter-based strategies.',
        'Commander Deck', 'mtg-final-fantasy-counter-blitz-deck.jpg', 25, 1

    UNION ALL SELECT
        'MTG Final Fantasy Revival Trance Commander Deck',
        69.99,
        'Sealed 100-card Commander deck inspired by Final Fantasy VI and graveyard strategies.',
        'Commander Deck', 'mtg-final-fantasy-revival-trance-deck.jpg', 25, 1

) AS m

JOIN categories c
    ON c.name = 'Magic: The Gathering'

WHERE NOT EXISTS
(
    SELECT 1
    FROM products p
    WHERE p.name = m.name
      AND p.category_id = c.category_id
);

-- ============================================================
-- SECTION 8: ADDITIONAL GAMES, ACCESSORIES AND COLLECTIBLES
-- ============================================================
-- Use the actual category IDs, including when the store has custom IDs.
INSERT INTO categories (name, description)
SELECT 'Collectibles', 'Figures and plush toys inspired by games.'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Collectibles');

-- A matching name or image filename is already in use. Leave that row unchanged.
-- Skip ambiguous or missing categories and inspect the totals in Section 9.
INSERT INTO products
    (name, price, category_id, description, subcategory, image_url, stock, featured)
SELECT
    item.name, item.price, c.category_id, item.description,
    item.subcategory, item.image_url, item.stock, item.featured
FROM
(
    -- Console Games (18)
    SELECT
        'Persona Q2: New Cinema Labyrinth (3DS)' AS name, 49.99 AS price, 'Console Games' AS collection_name,
        'Map movie-themed labyrinths with heroes from across the Persona series.' AS description,
        'Dungeon crawler' AS subcategory, 'persona-q2-new-cinema-labyrinth-3ds.jpg' AS image_url, 18 AS stock, 1 AS featured

    UNION ALL SELECT
        'Persona 5: Dancing in Starlight (PS4)', 29.99, 'Console Games',
        'Take the Phantom Thieves to the dance floor in the Velvet Room.',
        'Rhythm', 'persona-5-dancing-in-starlight-ps4.jpg', 18, 0

    UNION ALL SELECT
        'Persona 3: Dancing in Moonlight (PS4)', 29.99, 'Console Games',
        'Dance with the SEES team to remixes from Persona 3.',
        'Rhythm', 'persona-3-dancing-in-moonlight-ps4.jpg', 18, 0

    UNION ALL SELECT
        'Persona 4: Dancing All Night - Disco Fever Edition (PS Vita)', 34.99, 'Console Games',
        'Follow the Investigation Team into the Midnight Stage.',
        'Rhythm', 'persona-4-dancing-all-night-disco-fever-edition-ps-vita.jpg', 18, 0

    UNION ALL SELECT
        'Final Fantasy VII Rebirth (PS5)', 49.99, 'Console Games',
        'Travel beyond Midgar with Cloud and his allies in pursuit of Sephiroth.',
        'Action RPG', 'final-fantasy-vii-rebirth-ps5.jpg', 18, 1

    UNION ALL SELECT
        'Final Fantasy XVI (PS5)', 39.99, 'Console Games',
        'Wield the powers of the Eikons in the war for Valisthea.',
        'Action RPG', 'final-fantasy-xvi-ps5.jpg', 18, 0

    UNION ALL SELECT
        'Fire Emblem: Three Houses (Switch)', 49.99, 'Console Games',
        'Choose a house and lead its students in tactical battles.',
        'Strategy', 'fire-emblem-three-houses-switch.jpg', 18, 0

    UNION ALL SELECT
        'Xenoblade Chronicles 3 (Switch)', 49.99, 'Console Games',
        'Unite soldiers from opposing nations on a journey across Aionios.',
        'JRPG', 'xenoblade-chronicles-3-switch.jpg', 18, 0

    UNION ALL SELECT
        'The Legend of Zelda: Tears of the Kingdom (Switch)', 59.99, 'Console Games',
        'Build machines and explore the skies and depths of Hyrule.',
        'Adventure', 'the-legend-of-zelda-tears-of-the-kingdom-switch.jpg', 20, 1

    UNION ALL SELECT
        'Super Mario Bros. Wonder (Switch)', 49.99, 'Console Games',
        'Discover Wonder Flowers that transform the courses of the Flower Kingdom.',
        'Platformer', 'super-mario-bros-wonder-switch.jpg', 20, 0

    UNION ALL SELECT
        'Persona 3 Reload (PS5)', 49.99, 'Console Games',
        'Explore Tartarus after midnight and build friendships by day.',
        'JRPG', 'persona-3-reload-ps5.jpg', 20, 1

    UNION ALL SELECT
        'Persona 5 Royal (PS5)', 39.99, 'Console Games',
        'Lead the Phantom Thieves through Tokyo and the Metaverse.',
        'JRPG', 'persona-5-royal-ps5.jpg', 20, 1

    UNION ALL SELECT
        'Persona 5 Strikers (PS4)', 29.99, 'Console Games',
        'Travel across Japan in a fast-paced Phantom Thieves reunion.',
        'Action RPG', 'persona-5-strikers-ps4.jpg', 20, 0

    UNION ALL SELECT
        'Persona 5 Tactica (Switch)', 29.99, 'Console Games',
        'Plan turn-based ambushes and rescue allies in a strange kingdom.',
        'Strategy', 'persona-5-tactica-switch.jpg', 20, 0

    UNION ALL SELECT
        'Persona 4 Arena Ultimax (Switch)', 24.99, 'Console Games',
        'Face off with fighters from Persona 3 and Persona 4.',
        'Fighting', 'persona-4-arena-ultimax-switch.jpg', 20, 0

    UNION ALL SELECT
        'Persona Q: Shadow of the Labyrinth (3DS)', 39.99, 'Console Games',
        'Map dungeons with a team drawn from two Persona casts.',
        'Dungeon crawler', 'persona-q-shadow-of-the-labyrinth-3ds.jpg', 20, 0

    UNION ALL SELECT
        'Metaphor: ReFantazio Launch Edition (PS5)', 54.99, 'Console Games',
        'Build alliances in a royal tournament across Euchronia.',
        'JRPG', 'metaphor-refantazio-launch-edition-ps5.jpg', 20, 1

    UNION ALL SELECT
        'Shin Megami Tensei V: Vengeance (Switch)', 44.99, 'Console Games',
        'Recruit demons and choose a path through a ruined Tokyo.',
        'JRPG', 'shin-megami-tensei-v-vengeance-switch.jpg', 20, 0

    -- PC Games (10)
    UNION ALL SELECT
        'NieR:Automata (PC)', 29.99, 'PC Games',
        'Fight machine lifeforms as androids on a deserted Earth.',
        'Action RPG', 'nier-automata-pc.jpg', 20, 0

    UNION ALL SELECT
        'Sekiro: Shadows Die Twice (PC)', 39.99, 'PC Games',
        'Master deflections and prosthetic tools as a shinobi in Ashina.',
        'Action', 'sekiro-shadows-die-twice-pc.jpg', 20, 0

    UNION ALL SELECT
        'Dark Souls III (PC)', 39.99, 'PC Games',
        'Hunt the Lords of Cinder across the ruins of Lothric.',
        'Action RPG', 'dark-souls-iii-pc.jpg', 20, 0

    UNION ALL SELECT
        'Hades II (PC)', 29.99, 'PC Games',
        'Learn witchcraft as Melinoë and challenge the Titan of Time.',
        'Roguelike', 'hades-ii-pc.jpg', 20, 1

    UNION ALL SELECT
        'Celeste (PC)', 19.99, 'PC Games',
        'Help Madeline scale a mountain with precise jumps and air dashes.',
        'Platformer', 'celeste-pc.jpg', 20, 0

    UNION ALL SELECT
        'Slay the Spire (PC)', 24.99, 'PC Games',
        'Build a deck, collect relics and choose a path up the Spire.',
        'Deckbuilder', 'slay-the-spire-pc.jpg', 20, 0

    UNION ALL SELECT
        'Persona 4 Golden (PC)', 19.99, 'PC Games',
        'Investigate mysterious disappearances in the town of Inaba.',
        'JRPG', 'persona-4-golden-pc.jpg', 20, 1

    UNION ALL SELECT
        'Persona 3 Portable (PC)', 19.99, 'PC Games',
        'Choose a protagonist and confront the Dark Hour.',
        'JRPG', 'persona-3-portable-pc.jpg', 20, 0

    UNION ALL SELECT
        'Hades (PC)', 24.99, 'PC Games',
        'Fight your way out of the Underworld with gifts from Olympus.',
        'Roguelike', 'hades-pc.jpg', 20, 0

    UNION ALL SELECT
        'Hollow Knight (PC)', 14.99, 'PC Games',
        'Explore the forgotten tunnels and kingdoms of Hallownest.',
        'Metroidvania', 'hollow-knight-pc.jpg', 20, 0

    -- Gaming Accessories (22)
    UNION ALL SELECT
        'Logitech G PRO X SUPERLIGHT 2 - Black', 139.99, 'Gaming Accessories',
        'Lightweight wireless gaming mouse for competitive play.',
        'Mouse', 'logitech-g-pro-x-superlight-2-black.jpg', 14, 1

    UNION ALL SELECT
        'Razer Basilisk V3 - Black', 59.99, 'Gaming Accessories',
        'Wired ergonomic mouse with a thumb rest and programmable controls.',
        'Mouse', 'razer-basilisk-v3-black.jpg', 14, 0

    UNION ALL SELECT
        'SteelSeries Apex Pro Mini', 149.99, 'Gaming Accessories',
        'Compact gaming keyboard with adjustable key actuation.',
        'Keyboard', 'steelseries-apex-pro-mini.jpg', 14, 0

    UNION ALL SELECT
        'HyperX Alloy Origins 60', 89.99, 'Gaming Accessories',
        'A 60 percent mechanical keyboard that leaves more space for mouse movement.',
        'Keyboard', 'hyperx-alloy-origins-60.jpg', 14, 0

    UNION ALL SELECT
        'Logitech G733 LIGHTSPEED - White', 119.99, 'Gaming Accessories',
        'Wireless gaming headset with a suspension strap and RGB lighting.',
        'Headset', 'logitech-g733-lightspeed-white.jpg', 14, 0

    UNION ALL SELECT
        'Sony PULSE Elite - White', 149.99, 'Gaming Accessories',
        'Wireless PlayStation headset with a retractable microphone.',
        'Headset', 'sony-pulse-elite-white.jpg', 14, 0

    UNION ALL SELECT
        'HyperX QuadCast S - Black', 129.99, 'Gaming Accessories',
        'USB microphone with RGB lighting and a shock mount.',
        'Streaming', 'hyperx-quadcast-s-black.jpg', 14, 1

    UNION ALL SELECT
        'Elgato Game Capture HD60 X', 149.99, 'Gaming Accessories',
        'External HDMI capture device for recording and streaming console gameplay.',
        'Streaming', 'elgato-game-capture-hd60-x.jpg', 14, 0

    UNION ALL SELECT
        'Elgato Stream Deck Mini', 59.99, 'Gaming Accessories',
        'Six customizable LCD keys for shortcuts and broadcast controls.',
        'Streaming', 'elgato-stream-deck-mini.jpg', 12, 0

    UNION ALL SELECT
        'Logitech G29 Driving Force', 249.99, 'Gaming Accessories',
        'Force-feedback racing wheel and pedals for PlayStation and PC.',
        'Racing', 'logitech-g29-driving-force.jpg', 12, 1

    UNION ALL SELECT
        'Thrustmaster TH8S Shifter Add-On', 69.99, 'Gaming Accessories',
        'H-pattern gear shifter for compatible racing setups.',
        'Racing', 'thrustmaster-th8s-shifter-add-on.jpg', 12, 0

    UNION ALL SELECT
        'Nintendo Switch Joy-Con Pair - Neon Blue and Red', 74.99, 'Gaming Accessories',
        'A pair of detachable controllers for Nintendo Switch.',
        'Controller', 'nintendo-switch-joy-con-pair-neon-blue-and-red.jpg', 12, 0

    UNION ALL SELECT
        'SanDisk 128 GB microSDXC for Nintendo Switch', 19.99, 'Gaming Accessories',
        'Expand Switch storage with a red Super Mushroom memory card.',
        'Storage', 'sandisk-128-gb-microsdxc-for-nintendo-switch.jpg', 12, 0

    UNION ALL SELECT
        'Razer Kishi V2 for Android', 79.99, 'Gaming Accessories',
        'Telescoping mobile controller for compatible Android phones.',
        'Controller', 'razer-kishi-v2-for-android.jpg', 12, 0

    UNION ALL SELECT
        'Dragon Shield Matte Black Sleeves - 100', 12.99, 'Gaming Accessories',
        'Protect standard-size trading cards with textured matte sleeves.',
        'Card supplies', 'dragon-shield-matte-black-sleeves-100.jpg', 12, 0

    UNION ALL SELECT
        'Ultimate Guard Boulder 100+ Clear', 14.99, 'Gaming Accessories',
        'Transparent deck case for storing and carrying sleeved cards.',
        'Card supplies', 'ultimate-guard-boulder-100-clear.jpg', 12, 0

    UNION ALL SELECT
        'Sony DualSense Edge', 189.99, 'Gaming Accessories',
        'Customize controls and stick sensitivity for PS5.',
        'Controller', 'sony-dualsense-edge.jpg', 15, 1

    UNION ALL SELECT
        'Xbox Elite Wireless Controller Series 2', 159.99, 'Gaming Accessories',
        'Tune stick tension and map rear paddles for Xbox and PC.',
        'Controller', 'xbox-elite-wireless-controller-series-2.jpg', 15, 0

    UNION ALL SELECT
        'Logitech G502 HERO', 44.99, 'Gaming Accessories',
        'Wired gaming mouse with programmable controls and adjustable weights.',
        'Mouse', 'logitech-g502-hero.jpg', 15, 0

    UNION ALL SELECT
        'Razer BlackShark V2 X for Xbox', 49.99, 'Gaming Accessories',
        'Wired over-ear headset in black with a boom microphone.',
        'Headset', 'razer-blackshark-v2-x-for-xbox.jpg', 15, 0

    UNION ALL SELECT
        'Elgato Wave:3', 139.99, 'Gaming Accessories',
        'USB condenser microphone for streaming and recording.',
        'Streaming', 'elgato-wave-3.jpg', 15, 0

    UNION ALL SELECT
        '8BitDo Ultimate 2C Wireless - Mint', 29.99, 'Gaming Accessories',
        'Mint wireless controller for Windows and Android.',
        'Controller', '8bitdo-ultimate-2c-wireless-mint.jpg', 15, 0

    -- Collectibles (22)
    UNION ALL SELECT
        'Persona 5 Futaba Sakura Nendoroid', 59.99, 'Collectibles',
        'Display the Phantom Thieves’ navigator with her signature glasses and headphones.',
        'Figure', 'persona-5-futaba-sakura-nendoroid.jpg', 8, 1

    UNION ALL SELECT
        'Persona 5 Makoto Niijima Nendoroid - Queen', 64.99, 'Collectibles',
        'Add the student council president in her Queen outfit to your lineup.',
        'Figure', 'persona-5-makoto-niijima-nendoroid-queen.jpg', 8, 0

    UNION ALL SELECT
        'Persona 5 Ann Takamaki Nendoroid - Panther', 64.99, 'Collectibles',
        'A poseable Panther figure in her red Phantom Thief suit.',
        'Figure', 'persona-5-ann-takamaki-nendoroid-panther.jpg', 8, 0

    UNION ALL SELECT
        'Persona 5 Yusuke Kitagawa Nendoroid - Fox', 64.99, 'Collectibles',
        'Display Fox with his white mask and sword.',
        'Figure', 'persona-5-yusuke-kitagawa-nendoroid-fox.jpg', 8, 0

    UNION ALL SELECT
        'Persona 5 Goro Akechi Nendoroid - Crow', 69.99, 'Collectibles',
        'A miniature of the detective in his white Phantom Thief uniform.',
        'Figure', 'persona-5-goro-akechi-nendoroid-crow.jpg', 8, 0

    UNION ALL SELECT
        'Persona 4 Teddie Nendoroid', 54.99, 'Collectibles',
        'Bring the red and white bear from the TV World to your shelf.',
        'Figure', 'persona-4-teddie-nendoroid.jpg', 8, 0

    UNION ALL SELECT
        'Eevee Sitting Cuties Plush', 16.99, 'Collectibles',
        'A seated Eevee with a fluffy cream collar and pointed ears.',
        'Plush', 'eevee-sitting-cuties-plush.jpg', 8, 0

    UNION ALL SELECT
        'Gengar Sitting Cuties Plush', 16.99, 'Collectibles',
        'A grinning purple Ghost-type companion for your desk.',
        'Plush', 'gengar-sitting-cuties-plush.jpg', 8, 1

    UNION ALL SELECT
        'Snorlax Sitting Cuties Plush', 18.99, 'Collectibles',
        'Give sleepy Snorlax a place to rest beside your monitor.',
        'Plush', 'snorlax-sitting-cuties-plush.jpg', 10, 0

    UNION ALL SELECT
        'Dragonite Sitting Cuties Plush', 18.99, 'Collectibles',
        'A soft orange Dragonite with small wings and curled antennae.',
        'Plush', 'dragonite-sitting-cuties-plush.jpg', 10, 0

    UNION ALL SELECT
        'Mew Sitting Cuties Plush', 16.99, 'Collectibles',
        'A pink Mew plush with blue eyes and a long tail.',
        'Plush', 'mew-sitting-cuties-plush.jpg', 10, 0

    UNION ALL SELECT
        'Bulbasaur Sitting Cuties Plush', 16.99, 'Collectibles',
        'A seated Kanto starter with a green bulb on its back.',
        'Plush', 'bulbasaur-sitting-cuties-plush.jpg', 10, 0

    UNION ALL SELECT
        'Link amiibo - Tears of the Kingdom', 19.99, 'Collectibles',
        'Link reaches forward with the power of his new arm.',
        'amiibo', 'link-amiibo-tears-of-the-kingdom.jpg', 10, 1

    UNION ALL SELECT
        'Zelda amiibo - Tears of the Kingdom', 19.99, 'Collectibles',
        'Princess Zelda holds the damaged Master Sword in this display figure.',
        'amiibo', 'zelda-amiibo-tears-of-the-kingdom.jpg', 10, 0

    UNION ALL SELECT
        'Ganondorf amiibo - Tears of the Kingdom', 24.99, 'Collectibles',
        'A wide-stance Ganondorf figure from Tears of the Kingdom.',
        'amiibo', 'ganondorf-amiibo-tears-of-the-kingdom.jpg', 10, 0

    UNION ALL SELECT
        'Cloud amiibo - Super Smash Bros.', 19.99, 'Collectibles',
        'Cloud Strife carries his Buster Sword in the Super Smash Bros. series.',
        'amiibo', 'cloud-amiibo-super-smash-bros.jpg', 10, 0

    UNION ALL SELECT
        'Persona 5 Joker Nendoroid', 59.99, 'Collectibles',
        'Pose the leader of the Phantom Thieves in his signature mask.',
        'Figure', 'persona-5-joker-nendoroid.jpg', 8, 1

    UNION ALL SELECT
        'Persona 5 Morgana Nendoroid', 54.99, 'Collectibles',
        'Add the Phantom Thieves’ feline guide to your display.',
        'Figure', 'persona-5-morgana-nendoroid.jpg', 8, 0

    UNION ALL SELECT
        'Persona 4 Yu Narukami Figure', 79.99, 'Collectibles',
        'Display the Investigation Team leader in his school uniform.',
        'Figure', 'persona-4-yu-narukami-figure.jpg', 8, 0

    UNION ALL SELECT
        'Persona 3 Reload Protagonist POP UP PARADE', 44.99, 'Collectibles',
        'A display figure of the blue-haired protagonist in uniform.',
        'Figure', 'persona-3-reload-protagonist-pop-up-parade.jpg', 8, 0

    UNION ALL SELECT
        'Hollow Knight Knight Plush', 29.99, 'Collectibles',
        'A soft version of the tiny explorer of Hallownest.',
        'Plush', 'hollow-knight-knight-plush.jpg', 8, 1

    UNION ALL SELECT
        'Pikachu Sitting Cuties Plush', 16.99, 'Collectibles',
        'A seated Pikachu plush for a desk or display shelf.',
        'Plush', 'pikachu-sitting-cuties-plush.jpg', 8, 0

) AS item
JOIN (
    SELECT name, MIN(category_id) AS category_id
    FROM categories
    GROUP BY name
    HAVING COUNT(*) = 1
) AS c ON c.name = item.collection_name
WHERE NOT EXISTS (
    SELECT 1 FROM products p
    WHERE p.name = item.name OR p.image_url = item.image_url
);

-- Only counts the final 72-item batch. A complete rerun should return zero.
SELECT ROW_COUNT() AS new_batch_products;

-- ============================================================
-- SECTION 8B: ACCESSORY VARIANTS
-- Match all five starter rows by original catalog data, never by assumed IDs.
-- If an original is missing or ambiguous, skip the entire conversion.
-- Existing orders and carts retain their product IDs. Run without concurrent edits.
SET @md_white = (
    SELECT CASE WHEN COUNT(*) = 1 THEN MIN(p.product_id) END
    FROM products p JOIN categories c ON c.category_id = p.category_id
    WHERE c.name = 'Gaming Accessories'
      AND p.name = 'Xbox Wireless Controller'
      AND p.image_url = 'xbox-controller.jpg'
      AND p.description = 'Official wireless controller for Xbox Series X|S.'
);
SET @md_blue = (
    SELECT CASE WHEN COUNT(*) = 1 THEN MIN(p.product_id) END
    FROM products p JOIN categories c ON c.category_id = p.category_id
    WHERE c.name = 'Gaming Accessories'
      AND p.name = 'Xbox Wireless Controller'
      AND p.image_url = 'xbox-controller.jpg'
      AND p.description = 'Official Xbox wireless controller with enhanced grip.'
);
SET @md_red = (
    SELECT CASE WHEN COUNT(*) = 1 THEN MIN(p.product_id) END
    FROM products p JOIN categories c ON c.category_id = p.category_id
    WHERE c.name = 'Gaming Accessories'
      AND p.name = 'Xbox Wireless Controller'
      AND p.image_url = 'xbox-controller.jpg'
      AND p.description = 'Premium Xbox controller for competitive gaming.'
);
SET @md_black = (
    SELECT CASE WHEN COUNT(*) = 1 THEN MIN(p.product_id) END
    FROM products p JOIN categories c ON c.category_id = p.category_id
    WHERE c.name = 'Gaming Accessories'
      AND p.name = 'Gaming Mousepad XL'
      AND p.image_url = 'xl-mousepad.jpg'
      AND p.description = 'Extra large mousepad for gaming setups.'
);
SET @md_map = (
    SELECT CASE WHEN COUNT(*) = 1 THEN MIN(p.product_id) END
    FROM products p JOIN categories c ON c.category_id = p.category_id
    WHERE c.name = 'Gaming Accessories'
      AND p.name = 'Gaming Mousepad XL'
      AND p.image_url = 'xl-mousepad.jpg'
      AND p.description = 'Professional XL mousepad for gaming.'
);

-- Do not introduce a conflicting name or filename on a customized store.
SET @md_ready = (
    SELECT COUNT(*) = 0 FROM products
    WHERE name IN ('Xbox Wireless Controller - Robot White', 'Xbox Wireless Controller - Shock Blue', 'Xbox Wireless Controller - Pulse Red', 'Gaming Mousepad XL - Classic Black', 'Gaming Mousepad XXL - World Map')
       OR image_url IN ('xbox-controller-shock-blue.jpg', 'xbox-controller-pulse-red.jpg', 'mousepad-xxl-world-map.jpg')
);
SET @md_ready = @md_ready AND @md_white IS NOT NULL AND
    @md_blue IS NOT NULL AND
    @md_red IS NOT NULL AND
    @md_black IS NOT NULL AND
    @md_map IS NOT NULL;

UPDATE products
SET name = CASE product_id
        WHEN @md_white THEN 'Xbox Wireless Controller - Robot White'
        WHEN @md_blue THEN 'Xbox Wireless Controller - Shock Blue'
        WHEN @md_red THEN 'Xbox Wireless Controller - Pulse Red'
        WHEN @md_black THEN 'Gaming Mousepad XL - Classic Black'
        WHEN @md_map THEN 'Gaming Mousepad XXL - World Map'
        ELSE name END,
    description = CASE product_id
        WHEN @md_white THEN 'Robot White controller with black accents for Xbox Series X|S.'
        WHEN @md_blue THEN 'Shock Blue controller with black thumbsticks and a hybrid D-pad for Xbox Series X|S.'
        WHEN @md_red THEN 'Pulse Red controller with contrasting black controls for Xbox Series X|S.'
        WHEN @md_black THEN 'An extended black surface with room for your keyboard and mouse.'
        WHEN @md_map THEN 'A dark world-map desk mat with a wide surface for your keyboard and mouse.'
        ELSE description END,
    image_url = CASE product_id
        WHEN @md_white THEN 'xbox-controller.jpg'
        WHEN @md_blue THEN 'xbox-controller-shock-blue.jpg'
        WHEN @md_red THEN 'xbox-controller-pulse-red.jpg'
        WHEN @md_black THEN 'xl-mousepad.jpg'
        WHEN @md_map THEN 'mousepad-xxl-world-map.jpg'
        ELSE image_url END
WHERE product_id IN (@md_white, @md_blue, @md_red, @md_black, @md_map)
  AND @md_ready = 1;

SELECT ROW_COUNT() AS variants_updated;

SELECT product_id, name, image_url, price, stock
FROM products
WHERE image_url IN ('xbox-controller.jpg', 'xbox-controller-shock-blue.jpg', 'xbox-controller-pulse-red.jpg', 'xl-mousepad.jpg', 'mousepad-xxl-world-map.jpg')
ORDER BY product_id;

SELECT image_url, COUNT(*) AS uses_per_photo
FROM products
GROUP BY image_url
HAVING COUNT(*) > 1;

SELECT COUNT(*) AS products, COUNT(DISTINCT image_url) AS unique_image_paths
FROM products;

-- ============================================================
-- SECTION 9: INVENTORY VERIFICATION
-- ============================================================

-- Display all categories and their product counts.
SELECT
    c.category_id,
    c.name AS category_name,
    COUNT(p.product_id) AS product_count
FROM categories c
LEFT JOIN products p
    ON c.category_id = p.category_id
GROUP BY c.category_id, c.name
ORDER BY c.category_id;

-- Display the total number of categories.
SELECT COUNT(*) AS total_categories
FROM categories;

-- Display the total number of products.
SELECT COUNT(*) AS total_products
FROM products;

-- Check for duplicate product names within each category.
SELECT
    category_id,
    name,
    COUNT(*) AS duplicate_count
FROM products
GROUP BY category_id, name
HAVING COUNT(*) > 1;

-- A clean installation should return no rows from either check.
SELECT name, COUNT(*) AS category_copies
FROM categories GROUP BY name HAVING COUNT(*) > 1;

SELECT p.product_id, p.name FROM products p
LEFT JOIN categories c ON c.category_id = p.category_id
WHERE c.category_id IS NULL;

-- Keep this last. Change to ROLLBACK for a preview.
COMMIT;
