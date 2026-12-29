-- =====================================================
-- MYTHIC DROP - EXPANDED INVENTORY
-- =====================================================
-- Adds new inventory to the existing Mythic Drop database.
-- Preserves existing products, customers, carts and orders.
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
-- Original inventory        :  62 products
-- Additional inventory      : 130 products
-- Expected initial total    : 192 products
-- Expected categories       :   8 categories
--
-- Execution instructions:
--   1. Initialize the original database if it does not exist.
--   2. Execute this expansion script.
--   3. Verify the inventory using the queries in Section 8.
--
-- Safety:
--   This script does not drop or truncate existing tables.
--   Existing products are preserved.
--   Duplicate checks allow sequential script reruns.
--   Product prices and stock quantities are demonstration data.
--
-- ============================================================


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
START TRANSACTION;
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

COMMIT;


-- =====================================================
-- SECTION 3: POKEMON VIDEO GAMES
-- =====================================================
START TRANSACTION;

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

COMMIT;

-- =====================================================
-- SECTION 4: HANDHELD CONSOLES
-- =====================================================
START TRANSACTION;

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

COMMIT;

-- =====================================================
-- SECTION 5: POKEMON TCG
-- =====================================================
START TRANSACTION;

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

COMMIT;
-- =====================================================
-- SECTION 6: YU-GI-OH! TCG
-- =====================================================
START TRANSACTION;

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

COMMIT;

-- =====================================================
-- SECTION 7: MAGIC: THE GATHERING
-- =====================================================
START TRANSACTION;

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

COMMIT;

-- ============================================================
-- SECTION 8: INVENTORY VERIFICATION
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

