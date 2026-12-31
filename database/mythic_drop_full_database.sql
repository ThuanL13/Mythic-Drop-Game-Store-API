-- ============================================================
-- MYTHIC DROP | Smoky Ink & Jade
-- Complete fresh-install catalog database for MySQL 8.x
-- Source: ThuanL13/Mythic-Drop-Game-Store-API, master
-- Commit: 7eba1fb542f5a9f8f0b09f088d4428ae0eec657a
-- Consolidates database/create_database_videogamestore.sql,
-- database/expand_mythic_drop_demo_demo_inventory.sql (including section 8B),
-- and database/migrations/V121_V123__safe_schema_upgrade.sql.
--
-- 7 tables | 9 categories | 264 products | 264 distinct image filenames
-- This is a CLEAN catalog initializer, NOT a backup or a migration
-- for an existing store. Prices and stock are the repository seed values.
-- No customer records, passwords, password hashes, carts or orders seeded.
--
-- SAFETY: Import only into a fresh schema. The default schema below is
-- separate from the application's existing videogamestore database.
-- Stop on the FIRST error. Do not enable continue-on-error.
-- If mythic_drop_demo_demo exists, choose a new unused name in BOTH lines.
-- Do not import over any schema containing data you want to keep.
-- No DROP, DELETE, TRUNCATE, or disabling of foreign keys is needed.
-- DDL implicitly commits in MySQL; catalog inserts use one transaction.
-- Set the backend run configuration environment variable
-- DB_NAME=mythic_drop_demo_demo to use this schema.
-- Register a new customer through the application after setup.
-- ============================================================

CREATE DATABASE mythic_drop_demo_demo
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE mythic_drop_demo_demo;
SET NAMES utf8mb4;

-- 1. Database structure with the latest schema migration applied.

CREATE TABLE users (
    user_id INT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    hashed_password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id),
    CONSTRAINT uq_users_username UNIQUE (username)
) ENGINE=InnoDB;

CREATE TABLE profiles (
    user_id INT NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(200) NOT NULL,
    address VARCHAR(200) NOT NULL,
    city VARCHAR(50) NOT NULL,
    state VARCHAR(50) NOT NULL,
    zip VARCHAR(20) NOT NULL,
    PRIMARY KEY (user_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB;

CREATE TABLE categories (
    category_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    PRIMARY KEY (category_id)
) ENGINE=InnoDB;

CREATE TABLE products (
    product_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    category_id INT NOT NULL,
    description TEXT,
    subcategory VARCHAR(20),
    image_url VARCHAR(200),
    stock INT NOT NULL DEFAULT 0,
    featured BOOL NOT NULL DEFAULT 0,
    PRIMARY KEY (product_id),
    FOREIGN KEY (category_id) REFERENCES categories(category_id)
) ENGINE=InnoDB;

CREATE TABLE orders (
    order_id INT NOT NULL AUTO_INCREMENT,
    user_id INT NOT NULL,
    date DATETIME NOT NULL,
    address VARCHAR(200) NOT NULL,
    city VARCHAR(50) NOT NULL,
    state VARCHAR(50) NOT NULL,
    zip VARCHAR(20) NOT NULL,
    shipping_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    PRIMARY KEY (order_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB;

CREATE TABLE order_line_items (
    order_line_item_id INT NOT NULL AUTO_INCREMENT,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    sales_price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL,
    discount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    PRIMARY KEY (order_line_item_id),
    FOREIGN KEY (order_id) REFERENCES orders(order_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
) ENGINE=InnoDB;

CREATE TABLE shopping_cart (
    cart_item_id INT NOT NULL AUTO_INCREMENT,
    user_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    PRIMARY KEY (cart_item_id),
    UNIQUE KEY uq_cart_user_product (user_id, product_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
) ENGINE=InnoDB;

-- 2. Complete catalog seed (fresh-install IDs).
START TRANSACTION;

INSERT INTO categories (category_id, name, description)
VALUES
    (1, 'Console Games', 'Latest games for PlayStation, Xbox, and Nintendo platforms.'),
    (2, 'PC Games', 'Digital and physical PC gaming titles for all genres.'),
    (3, 'Gaming Accessories', 'Controllers, headsets, and gear to enhance your gaming experience.'),
    (4, 'Handheld Consoles', 'Portable gaming systems from Nintendo, Sony, Valve and ASUS.'),
    (5, 'Gunpla Model Kits', 'Gundam model kits including EG, HG, RG, MG, PG and SD grades.'),
    (6, 'Pokémon TCG', 'Pokemon trading card booster packs, boxes, bundles and Elite Trainer Boxes.'),
    (7, 'Yu-Gi-Oh! TCG', 'Yu-Gi-Oh! booster packs, booster boxes, structure decks and collectible tins.'),
    (8, 'Magic: The Gathering', 'Magic trading card boosters, booster boxes and Commander decks.'),
    (9, 'Collectibles', 'Figures and plush toys inspired by games.');

-- Console Games: 63 products.
INSERT INTO products (product_id, name, price, category_id, description, subcategory, image_url, stock, featured)
VALUES
    (1, 'The Legend of Zelda: Breath of the Wild', 59.99, 1, 'Open-world adventure game for Nintendo Switch.', 'Adventure', 'zelda-botw.jpg', 50, 1),
    (2, 'God of War', 49.99, 1, 'Epic Norse mythology action-adventure for PlayStation.', 'Action', 'god-of-war.jpg', 40, 1),
    (3, 'Halo Infinite', 59.99, 1, 'Master Chief returns in this sci-fi shooter for Xbox.', 'Shooter', 'halo-infinite.jpg', 35, 0),
    (4, 'Super Mario Odyssey', 54.99, 1, 'Mario''s globe-trotting adventure on Nintendo Switch.', 'Adventure', 'mario-odyssey.jpg', 45, 1),
    (5, 'Spider-Man: Miles Morales', 49.99, 1, 'Swing through New York as the new Spider-Man.', 'Action', 'spiderman-miles.jpg', 30, 0),
    (6, 'Forza Horizon 5', 59.99, 1, 'Open-world racing across beautiful Mexico landscapes.', 'Racing', 'forza-horizon-5.jpg', 25, 1),
    (7, 'Animal Crossing: New Horizons', 54.99, 1, 'Build your perfect island paradise with friends.', 'Simulation', 'animal-crossing.jpg', 60, 0),
    (8, 'The Last of Us Part II', 39.99, 1, 'Post-apocalyptic survival adventure continues.', 'Action', 'last-of-us-2.jpg', 20, 0),
    (9, 'Mario Kart World', 89.99, 1, 'The ultimate kart racing experience on Switch.', 'Racing', 'mario-kart-8.jpg', 70, 1),
    (10, 'Gears 5', 29.99, 1, 'Third-person shooter with intense combat action.', 'Shooter', 'gears-5.jpg', 25, 0),
    (11, 'Metroid Dread', 59.99, 1, 'Return of Samus in this atmospheric action game.', 'Action', 'metroid-dread.jpg', 30, 0),
    (12, 'Horizon Forbidden West', 69.99, 1, 'Explore a beautiful post-apocalyptic world.', 'RPG', 'horizon-forbidden.jpg', 35, 1),
    (13, 'Elden Ring', 59.99, 1, 'FromSoftware''s open-world dark fantasy epic.', 'RPG', 'elden-ring.jpg', 40, 1),
    (14, 'FIFA 24', 69.99, 1, 'The latest soccer simulation with updated teams.', 'Sports', 'fifa-24.jpg', 50, 0),
    (15, 'Call of Duty: Modern Warfare III', 69.99, 1, 'Military first-person shooter with multiplayer.', 'Shooter', 'cod-mw3.jpg', 45, 0),
    (16, 'Assassin''s Creed Mirage', 49.99, 1, 'Return to the roots of the stealth action series.', 'Action', 'ac-mirage.jpg', 30, 0),
    (17, 'Hogwarts Legacy', 59.99, 1, 'Experience magic in the wizarding world RPG.', 'RPG', 'hogwarts-legacy.jpg', 40, 1),
    (18, 'Resident Evil 4', 59.99, 1, 'Remake of the survival horror classic.', 'Action', 're4-remake.jpg', 35, 0),
    (19, 'Street Fighter 6', 59.99, 1, 'The legendary fighting series returns stronger.', 'Fighting', 'street-fighter-6.jpg', 25, 0),
    (20, 'Starfield', 69.99, 1, 'Bethesda''s epic space exploration RPG.', 'RPG', 'starfield.jpg', 30, 1),
    (93, 'Pokémon Red Version', 79.99, 1, 'Pre-owned Game Boy cartridge. Explore the Kanto region and become a Pokemon Champion.', 'Game Boy', 'pokemon-red.jpg', 8, 1),
    (94, 'Pokémon Blue Version', 74.99, 1, 'Pre-owned Game Boy cartridge featuring the original Kanto adventure.', 'Game Boy', 'pokemon-blue.jpg', 8, 0),
    (95, 'Pokémon Yellow Version', 89.99, 1, 'Pre-owned Game Boy cartridge featuring Pikachu as your starting partner.', 'Game Boy', 'pokemon-yellow.jpg', 6, 0),
    (96, 'Pokémon Crystal Version', 149.99, 1, 'Pre-owned Game Boy Color cartridge featuring the Johto region and Suicune.', 'Game Boy Color', 'pokemon-crystal.jpg', 5, 1),
    (97, 'Pokémon Ruby Version', 89.99, 1, 'Pre-owned Game Boy Advance cartridge featuring the Hoenn region and Groudon.', 'Game Boy Advance', 'pokemon-ruby.jpg', 8, 0),
    (98, 'Pokémon Sapphire Version', 89.99, 1, 'Pre-owned Game Boy Advance cartridge featuring the Hoenn region and Kyogre.', 'Game Boy Advance', 'pokemon-sapphire.jpg', 8, 0),
    (99, 'Pokémon Emerald Version', 199.99, 1, 'Pre-owned Game Boy Advance cartridge featuring Rayquaza and the Battle Frontier.', 'Game Boy Advance', 'pokemon-emerald.jpg', 5, 1),
    (100, 'Pokémon FireRed Version', 129.99, 1, 'Pre-owned Game Boy Advance remake of the original Pokemon Red adventure.', 'Game Boy Advance', 'pokemon-firered.jpg', 7, 1),
    (101, 'Pokémon Platinum Version', 139.99, 1, 'Pre-owned Nintendo DS game featuring the Sinnoh region and Distortion World.', 'Nintendo DS', 'pokemon-platinum.jpg', 6, 1),
    (102, 'Pokémon HeartGold Version', 159.99, 1, 'Pre-owned Nintendo DS remake featuring Johto, Kanto and Ho-Oh.', 'Nintendo DS', 'pokemon-heartgold.jpg', 5, 1),
    (103, 'Pokémon SoulSilver Version', 159.99, 1, 'Pre-owned Nintendo DS remake featuring Johto, Kanto and Lugia.', 'Nintendo DS', 'pokemon-soulsilver.jpg', 5, 1),
    (104, 'Pokémon Black Version', 89.99, 1, 'Pre-owned Nintendo DS game featuring the Unova region and Reshiram.', 'Nintendo DS', 'pokemon-black.jpg', 8, 0),
    (105, 'Pokémon White Version', 89.99, 1, 'Pre-owned Nintendo DS game featuring the Unova region and Zekrom.', 'Nintendo DS', 'pokemon-white.jpg', 8, 0),
    (106, 'Pokémon Black 2 Version', 149.99, 1, 'Pre-owned Nintendo DS sequel featuring an expanded Unova adventure.', 'Nintendo DS', 'pokemon-black-2.jpg', 5, 1),
    (107, 'Pokémon X', 39.99, 1, 'Pre-owned Nintendo 3DS game featuring the Kalos region and Mega Evolution.', 'Nintendo 3DS', 'pokemon-x.jpg', 15, 0),
    (108, 'Pokémon Y', 39.99, 1, 'Pre-owned Nintendo 3DS game featuring Kalos and the legendary Pokemon Yveltal.', 'Nintendo 3DS', 'pokemon-y.jpg', 15, 0),
    (109, 'Pokémon Omega Ruby', 49.99, 1, 'Pre-owned Nintendo 3DS remake of Pokemon Ruby with Mega Evolution.', 'Nintendo 3DS', 'pokemon-omega-ruby.jpg', 12, 0),
    (110, 'Pokémon Alpha Sapphire', 49.99, 1, 'Pre-owned Nintendo 3DS remake of Pokemon Sapphire with updated gameplay.', 'Nintendo 3DS', 'pokemon-alpha-sapphire.jpg', 12, 0),
    (111, 'Pokémon Ultra Sun', 49.99, 1, 'Pre-owned Nintendo 3DS game featuring an expanded Alola adventure.', 'Nintendo 3DS', 'pokemon-ultra-sun.jpg', 10, 0),
    (112, 'Pokémon Sword', 59.99, 1, 'New physical Nintendo Switch game featuring the Galar region and Zacian.', 'Nintendo Switch', 'pokemon-sword.jpg', 25, 0),
    (113, 'Pokémon Shield', 59.99, 1, 'New physical Nintendo Switch game featuring the Galar region and Zamazenta.', 'Nintendo Switch', 'pokemon-shield.jpg', 25, 0),
    (114, 'Pokémon Scarlet', 59.99, 1, 'New physical Nintendo Switch game featuring an open-world Paldea adventure.', 'Nintendo Switch', 'pokemon-scarlet.jpg', 30, 1),
    (115, 'Pokémon Violet', 59.99, 1, 'New physical Nintendo Switch game featuring Paldea and the legendary Miraidon.', 'Nintendo Switch', 'pokemon-violet.jpg', 30, 1),
    (116, 'Pokémon Legends: Arceus', 59.99, 1, 'New physical Nintendo Switch game featuring the ancient Hisui region.', 'Nintendo Switch', 'pokemon-legends-arceus.jpg', 25, 1),
    (117, 'Pokémon Legends: Z-A', 59.99, 1, 'New physical Nintendo Switch game featuring Lumiose City and Mega Evolution.', 'Nintendo Switch', 'pokemon-legends-za.jpg', 35, 1),
    (193, 'Persona Q2: New Cinema Labyrinth (3DS)', 49.99, 1, 'Map movie-themed labyrinths with heroes from across the Persona series.', 'Dungeon crawler', 'persona-q2-new-cinema-labyrinth-3ds.jpg', 18, 1),
    (194, 'Persona 5: Dancing in Starlight (PS4)', 29.99, 1, 'Take the Phantom Thieves to the dance floor in the Velvet Room.', 'Rhythm', 'persona-5-dancing-in-starlight-ps4.jpg', 18, 0),
    (195, 'Persona 3: Dancing in Moonlight (PS4)', 29.99, 1, 'Dance with the SEES team to remixes from Persona 3.', 'Rhythm', 'persona-3-dancing-in-moonlight-ps4.jpg', 18, 0),
    (196, 'Persona 4: Dancing All Night - Disco Fever Edition (PS Vita)', 34.99, 1, 'Follow the Investigation Team into the Midnight Stage.', 'Rhythm', 'persona-4-dancing-all-night-disco-fever-edition-ps-vita.jpg', 18, 0),
    (197, 'Final Fantasy VII Rebirth (PS5)', 49.99, 1, 'Travel beyond Midgar with Cloud and his allies in pursuit of Sephiroth.', 'Action RPG', 'final-fantasy-vii-rebirth-ps5.jpg', 18, 1),
    (198, 'Final Fantasy XVI (PS5)', 39.99, 1, 'Wield the powers of the Eikons in the war for Valisthea.', 'Action RPG', 'final-fantasy-xvi-ps5.jpg', 18, 0),
    (199, 'Fire Emblem: Three Houses (Switch)', 49.99, 1, 'Choose a house and lead its students in tactical battles.', 'Strategy', 'fire-emblem-three-houses-switch.jpg', 18, 0),
    (200, 'Xenoblade Chronicles 3 (Switch)', 49.99, 1, 'Unite soldiers from opposing nations on a journey across Aionios.', 'JRPG', 'xenoblade-chronicles-3-switch.jpg', 18, 0),
    (201, 'The Legend of Zelda: Tears of the Kingdom (Switch)', 59.99, 1, 'Build machines and explore the skies and depths of Hyrule.', 'Adventure', 'the-legend-of-zelda-tears-of-the-kingdom-switch.jpg', 20, 1),
    (202, 'Super Mario Bros. Wonder (Switch)', 49.99, 1, 'Discover Wonder Flowers that transform the courses of the Flower Kingdom.', 'Platformer', 'super-mario-bros-wonder-switch.jpg', 20, 0),
    (203, 'Persona 3 Reload (PS5)', 49.99, 1, 'Explore Tartarus after midnight and build friendships by day.', 'JRPG', 'persona-3-reload-ps5.jpg', 20, 1),
    (204, 'Persona 5 Royal (PS5)', 39.99, 1, 'Lead the Phantom Thieves through Tokyo and the Metaverse.', 'JRPG', 'persona-5-royal-ps5.jpg', 20, 1),
    (205, 'Persona 5 Strikers (PS4)', 29.99, 1, 'Travel across Japan in a fast-paced Phantom Thieves reunion.', 'Action RPG', 'persona-5-strikers-ps4.jpg', 20, 0),
    (206, 'Persona 5 Tactica (Switch)', 29.99, 1, 'Plan turn-based ambushes and rescue allies in a strange kingdom.', 'Strategy', 'persona-5-tactica-switch.jpg', 20, 0),
    (207, 'Persona 4 Arena Ultimax (Switch)', 24.99, 1, 'Face off with fighters from Persona 3 and Persona 4.', 'Fighting', 'persona-4-arena-ultimax-switch.jpg', 20, 0),
    (208, 'Persona Q: Shadow of the Labyrinth (3DS)', 39.99, 1, 'Map dungeons with a team drawn from two Persona casts.', 'Dungeon crawler', 'persona-q-shadow-of-the-labyrinth-3ds.jpg', 20, 0),
    (209, 'Metaphor: ReFantazio Launch Edition (PS5)', 54.99, 1, 'Build alliances in a royal tournament across Euchronia.', 'JRPG', 'metaphor-refantazio-launch-edition-ps5.jpg', 20, 1),
    (210, 'Shin Megami Tensei V: Vengeance (Switch)', 44.99, 1, 'Recruit demons and choose a path through a ruined Tokyo.', 'JRPG', 'shin-megami-tensei-v-vengeance-switch.jpg', 20, 0);

-- PC Games: 29 products.
INSERT INTO products (product_id, name, price, category_id, description, subcategory, image_url, stock, featured)
VALUES
    (21, 'Cyberpunk 2077', 29.99, 2, 'Futuristic open-world RPG in Night City.', 'RPG', 'cyberpunk-2077.jpg', 100, 0),
    (22, 'The Witcher 3: Wild Hunt', 19.99, 2, 'Epic fantasy RPG with hundreds of hours of content.', 'RPG', 'witcher-3.jpg', 150, 1),
    (23, 'Counter-Strike 2', 0, 2, 'Free-to-play competitive tactical shooter.', 'Shooter', 'counter-strike-2.jpg', 999, 1),
    (24, 'Baldur''s Gate 3', 59.99, 2, 'Turn-based RPG based on Dungeons & Dragons.', 'RPG', 'baldurs-gate-3.jpg', 75, 1),
    (25, 'Minecraft Java Edition', 26.95, 2, 'Build and explore infinite procedural worlds.', 'Simulation', 'minecraft.jpg', 200, 1),
    (26, 'Grand Theft Auto V', 19.99, 2, 'Open-world crime saga in Los Santos.', 'Action', 'gta-5.jpg', 120, 0),
    (27, 'Red Dead Redemption 2', 39.99, 2, 'Western epic from Rockstar Games.', 'Action', 'rdr2.jpg', 80, 0),
    (28, 'Apex Legends', 0, 2, 'Free battle royale with unique legend abilities.', 'Shooter', 'apex-legends.jpg', 999, 0),
    (29, 'Fortnite', 0, 2, 'Popular battle royale with building mechanics.', 'Shooter', 'fortnite.jpg', 999, 0),
    (30, 'League of Legends', 0, 2, 'World''s most popular MOBA game.', 'Strategy', 'league-legends.jpg', 999, 1),
    (31, 'World of Warcraft', 14.99, 2, 'Legendary MMORPG with subscription model.', 'RPG', 'world-of-warcraft.jpg', 500, 0),
    (32, 'Overwatch 2', 0, 2, 'Team-based hero shooter from Blizzard.', 'Shooter', 'overwatch-2.jpg', 999, 0),
    (33, 'Diablo IV', 69.99, 2, 'Action RPG with dark gothic atmosphere.', 'Action', 'diablo-4.jpg', 60, 1),
    (34, 'Age of Empires IV', 39.99, 2, 'Real-time strategy through historical ages.', 'Strategy', 'age-empires-4.jpg', 40, 0),
    (35, 'Total War: Warhammer III', 59.99, 2, 'Fantasy strategy with massive battles.', 'Strategy', 'total-war-wh3.jpg', 35, 0),
    (36, 'Cities: Skylines', 29.99, 2, 'City-building simulation game.', 'Simulation', 'cities-skylines.jpg', 80, 0),
    (37, 'Stardew Valley', 14.99, 2, 'Relaxing farming simulation RPG.', 'Simulation', 'stardew-valley.jpg', 150, 1),
    (38, 'Among Us', 4.99, 2, 'Social deduction game with crewmates and impostors.', 'Puzzle', 'among-us.jpg', 200, 0),
    (39, 'Fall Guys', 0, 2, 'Colorful battle royale party game.', 'Action', 'fall-guys.jpg', 999, 0),
    (211, 'NieR:Automata (PC)', 29.99, 2, 'Fight machine lifeforms as androids on a deserted Earth.', 'Action RPG', 'nier-automata-pc.jpg', 20, 0),
    (212, 'Sekiro: Shadows Die Twice (PC)', 39.99, 2, 'Master deflections and prosthetic tools as a shinobi in Ashina.', 'Action', 'sekiro-shadows-die-twice-pc.jpg', 20, 0),
    (213, 'Dark Souls III (PC)', 39.99, 2, 'Hunt the Lords of Cinder across the ruins of Lothric.', 'Action RPG', 'dark-souls-iii-pc.jpg', 20, 0),
    (214, 'Hades II (PC)', 29.99, 2, 'Learn witchcraft as Melinoë and challenge the Titan of Time.', 'Roguelike', 'hades-ii-pc.jpg', 20, 1),
    (215, 'Celeste (PC)', 19.99, 2, 'Help Madeline scale a mountain with precise jumps and air dashes.', 'Platformer', 'celeste-pc.jpg', 20, 0),
    (216, 'Slay the Spire (PC)', 24.99, 2, 'Build a deck, collect relics and choose a path up the Spire.', 'Deckbuilder', 'slay-the-spire-pc.jpg', 20, 0),
    (217, 'Persona 4 Golden (PC)', 19.99, 2, 'Investigate mysterious disappearances in the town of Inaba.', 'JRPG', 'persona-4-golden-pc.jpg', 20, 1),
    (218, 'Persona 3 Portable (PC)', 19.99, 2, 'Choose a protagonist and confront the Dark Hour.', 'JRPG', 'persona-3-portable-pc.jpg', 20, 0),
    (219, 'Hades (PC)', 24.99, 2, 'Fight your way out of the Underworld with gifts from Olympus.', 'Roguelike', 'hades-pc.jpg', 20, 0),
    (220, 'Hollow Knight (PC)', 14.99, 2, 'Explore the forgotten tunnels and kingdoms of Hallownest.', 'Metroidvania', 'hollow-knight-pc.jpg', 20, 0);

-- Gaming Accessories: 45 products.
INSERT INTO products (product_id, name, price, category_id, description, subcategory, image_url, stock, featured)
VALUES
    (40, 'Xbox Wireless Controller - Robot White', 59.99, 3, 'Robot White controller with black accents for Xbox Series X|S.', 'Controller', 'xbox-controller.jpg', 50, 1),
    (41, 'PlayStation 5 DualSense Controller', 69.99, 3, 'Advanced controller with haptic feedback.', 'Controller', 'ps5-controller.jpg', 40, 1),
    (42, 'Nintendo Pro Controller', 69.99, 3, 'Professional controller for Nintendo Switch.', 'Controller', 'switch-pro-controller.jpg', 30, 0),
    (43, 'SteelSeries Arctis 7P Headset', 149.99, 3, 'Wireless gaming headset with surround sound.', 'Audio', 'steelseries-headset.jpg', 35, 1),
    (44, 'Razer DeathAdder V3 Gaming Mouse', 79.99, 3, 'Ergonomic gaming mouse with precision sensor.', 'Peripheral', 'razer-mouse.jpg', 60, 0),
    (45, 'Corsair K95 RGB Mechanical Keyboard', 199.99, 3, 'Premium mechanical keyboard with RGB lighting.', 'Peripheral', 'corsair-keyboard.jpg', 25, 1),
    (46, 'ASUS ROG Gaming Monitor 27"', 299.99, 3, '144Hz gaming monitor with G-Sync support.', 'Display', 'asus-monitor.jpg', 20, 1),
    (47, 'Elgato Stream Deck', 149.99, 3, 'Customizable control panel for content creators.', 'Streaming', 'elgato-streamdeck.jpg', 30, 0),
    (48, 'Blue Yeti USB Microphone', 99.99, 3, 'Professional USB microphone for streaming.', 'Audio', 'blue-yeti-mic.jpg', 40, 0),
    (49, 'Logitech C920 HD Webcam', 79.99, 3, 'Full HD webcam for streaming and video calls.', 'Streaming', 'logitech-webcam.jpg', 50, 0),
    (50, 'Gaming Chair RGB', 299.99, 3, 'Ergonomic gaming chair with RGB lighting.', 'Furniture', 'gaming-chair.jpg', 15, 1),
    (51, 'HyperX Cloud II Headset', 89.99, 3, 'Professional gaming headset with 7.1 surround.', 'Audio', 'hyperx-headset.jpg', 45, 0),
    (52, 'PlayStation 5 Charging Station', 29.99, 3, 'Dual charging dock for PS5 controllers.', 'Accessory', 'ps5-charging-station.jpg', 60, 0),
    (53, 'Xbox Series X Cooling Stand', 39.99, 3, 'Vertical stand with cooling fans for Xbox.', 'Accessory', 'xbox-cooling-stand.jpg', 35, 0),
    (54, 'Nintendo Switch Carrying Case', 24.99, 3, 'Protective carrying case for Switch console.', 'Accessory', 'switch-case.jpg', 80, 0),
    (55, 'Gaming Mousepad XL - Classic Black', 19.99, 3, 'An extended black surface with room for your keyboard and mouse.', 'Peripheral', 'xl-mousepad.jpg', 100, 0),
    (56, 'Cable Management Kit', 14.99, 3, 'Organize your gaming setup cables.', 'Accessory', 'cable-management.jpg', 75, 0),
    (57, 'LED Strip Lights RGB', 29.99, 3, 'Programmable RGB lighting for gaming rooms.', 'Lighting', 'led-strips.jpg', 90, 1),
    (58, 'Gaming Desk 55"', 199.99, 3, 'Spacious gaming desk with cable management.', 'Furniture', 'gaming-desk.jpg', 12, 0),
    (59, 'VR Headset Stand', 24.99, 3, 'Display stand for VR headsets and controllers.', 'Accessory', 'vr-stand.jpg', 40, 0),
    (60, 'Xbox Wireless Controller - Shock Blue', 64.99, 3, 'Shock Blue controller with black thumbsticks and a hybrid D-pad for Xbox Series X|S.', 'Controller', 'xbox-controller-shock-blue.jpg', 50, 0),
    (61, 'Xbox Wireless Controller - Pulse Red', 64.99, 3, 'Pulse Red controller with contrasting black controls for Xbox Series X|S.', 'Controller', 'xbox-controller-pulse-red.jpg', 50, 0),
    (62, 'Gaming Mousepad XXL - World Map', 19.99, 3, 'A dark world-map desk mat with a wide surface for your keyboard and mouse.', 'Peripheral', 'mousepad-xxl-world-map.jpg', 100, 1),
    (221, 'Logitech G PRO X SUPERLIGHT 2 - Black', 139.99, 3, 'Lightweight wireless gaming mouse for competitive play.', 'Mouse', 'logitech-g-pro-x-superlight-2-black.jpg', 14, 1),
    (222, 'Razer Basilisk V3 - Black', 59.99, 3, 'Wired ergonomic mouse with a thumb rest and programmable controls.', 'Mouse', 'razer-basilisk-v3-black.jpg', 14, 0),
    (223, 'SteelSeries Apex Pro Mini', 149.99, 3, 'Compact gaming keyboard with adjustable key actuation.', 'Keyboard', 'steelseries-apex-pro-mini.jpg', 14, 0),
    (224, 'HyperX Alloy Origins 60', 89.99, 3, 'A 60 percent mechanical keyboard that leaves more space for mouse movement.', 'Keyboard', 'hyperx-alloy-origins-60.jpg', 14, 0),
    (225, 'Logitech G733 LIGHTSPEED - White', 119.99, 3, 'Wireless gaming headset with a suspension strap and RGB lighting.', 'Headset', 'logitech-g733-lightspeed-white.jpg', 14, 0),
    (226, 'Sony PULSE Elite - White', 149.99, 3, 'Wireless PlayStation headset with a retractable microphone.', 'Headset', 'sony-pulse-elite-white.jpg', 14, 0),
    (227, 'HyperX QuadCast S - Black', 129.99, 3, 'USB microphone with RGB lighting and a shock mount.', 'Streaming', 'hyperx-quadcast-s-black.jpg', 14, 1),
    (228, 'Elgato Game Capture HD60 X', 149.99, 3, 'External HDMI capture device for recording and streaming console gameplay.', 'Streaming', 'elgato-game-capture-hd60-x.jpg', 14, 0),
    (229, 'Elgato Stream Deck Mini', 59.99, 3, 'Six customizable LCD keys for shortcuts and broadcast controls.', 'Streaming', 'elgato-stream-deck-mini.jpg', 12, 0),
    (230, 'Logitech G29 Driving Force', 249.99, 3, 'Force-feedback racing wheel and pedals for PlayStation and PC.', 'Racing', 'logitech-g29-driving-force.jpg', 12, 1),
    (231, 'Thrustmaster TH8S Shifter Add-On', 69.99, 3, 'H-pattern gear shifter for compatible racing setups.', 'Racing', 'thrustmaster-th8s-shifter-add-on.jpg', 12, 0),
    (232, 'Nintendo Switch Joy-Con Pair - Neon Blue and Red', 74.99, 3, 'A pair of detachable controllers for Nintendo Switch.', 'Controller', 'nintendo-switch-joy-con-pair-neon-blue-and-red.jpg', 12, 0),
    (233, 'SanDisk 128 GB microSDXC for Nintendo Switch', 19.99, 3, 'Expand Switch storage with a red Super Mushroom memory card.', 'Storage', 'sandisk-128-gb-microsdxc-for-nintendo-switch.jpg', 12, 0),
    (234, 'Razer Kishi V2 for Android', 79.99, 3, 'Telescoping mobile controller for compatible Android phones.', 'Controller', 'razer-kishi-v2-for-android.jpg', 12, 0),
    (235, 'Dragon Shield Matte Black Sleeves - 100', 12.99, 3, 'Protect standard-size trading cards with textured matte sleeves.', 'Card supplies', 'dragon-shield-matte-black-sleeves-100.jpg', 12, 0),
    (236, 'Ultimate Guard Boulder 100+ Clear', 14.99, 3, 'Transparent deck case for storing and carrying sleeved cards.', 'Card supplies', 'ultimate-guard-boulder-100-clear.jpg', 12, 0),
    (237, 'Sony DualSense Edge', 189.99, 3, 'Customize controls and stick sensitivity for PS5.', 'Controller', 'sony-dualsense-edge.jpg', 15, 1),
    (238, 'Xbox Elite Wireless Controller Series 2', 159.99, 3, 'Tune stick tension and map rear paddles for Xbox and PC.', 'Controller', 'xbox-elite-wireless-controller-series-2.jpg', 15, 0),
    (239, 'Logitech G502 HERO', 44.99, 3, 'Wired gaming mouse with programmable controls and adjustable weights.', 'Mouse', 'logitech-g502-hero.jpg', 15, 0),
    (240, 'Razer BlackShark V2 X for Xbox', 49.99, 3, 'Wired over-ear headset in black with a boom microphone.', 'Headset', 'razer-blackshark-v2-x-for-xbox.jpg', 15, 0),
    (241, 'Elgato Wave:3', 139.99, 3, 'USB condenser microphone for streaming and recording.', 'Streaming', 'elgato-wave-3.jpg', 15, 0),
    (242, '8BitDo Ultimate 2C Wireless - Mint', 29.99, 3, 'Mint wireless controller for Windows and Android.', 'Controller', '8bitdo-ultimate-2c-wireless-mint.jpg', 15, 0);

-- Handheld Consoles: 15 products.
INSERT INTO products (product_id, name, price, category_id, description, subcategory, image_url, stock, featured)
VALUES
    (118, 'Nintendo Game Boy', 89.99, 4, 'Pre-owned original Nintendo handheld console with a monochrome display.', 'Nintendo', 'nintendo-game-boy.jpg', 8, 0),
    (119, 'Nintendo Game Boy Color', 99.99, 4, 'Pre-owned handheld console with a color display and classic Game Boy compatibility.', 'Nintendo', 'nintendo-game-boy-color.jpg', 10, 1),
    (120, 'Nintendo Game Boy Advance', 109.99, 4, 'Pre-owned 32-bit handheld console supporting Game Boy Advance cartridges.', 'Nintendo', 'nintendo-game-boy-advance.jpg', 10, 0),
    (121, 'Nintendo Game Boy Advance SP', 139.99, 4, 'Pre-owned folding handheld console with an illuminated screen and rechargeable battery.', 'Nintendo', 'nintendo-game-boy-advance-sp.jpg', 8, 1),
    (122, 'Nintendo DS Lite', 79.99, 4, 'Pre-owned dual-screen handheld console with Nintendo DS and Game Boy Advance support.', 'Nintendo', 'nintendo-ds-lite.jpg', 12, 0),
    (123, 'Nintendo DSi', 89.99, 4, 'Pre-owned dual-screen handheld console featuring built-in cameras.', 'Nintendo', 'nintendo-dsi.jpg', 10, 0),
    (124, 'Nintendo 3DS', 149.99, 4, 'Pre-owned handheld console featuring glasses-free 3D gaming and Nintendo DS compatibility.', 'Nintendo', 'nintendo-3ds.jpg', 8, 0),
    (125, 'New Nintendo 3DS XL', 249.99, 4, 'Pre-owned enhanced Nintendo 3DS system with larger screens and improved processing power.', 'Nintendo', 'new-nintendo-3ds-xl.jpg', 6, 1),
    (126, 'Nintendo Switch Lite', 199.99, 4, 'New compact Nintendo Switch system designed for handheld gaming.', 'Nintendo', 'nintendo-switch-lite.jpg', 20, 1),
    (127, 'Nintendo Switch OLED', 349.99, 4, 'New hybrid gaming console featuring a seven-inch OLED display and TV docking support.', 'Nintendo', 'nintendo-switch-oled.jpg', 15, 1),
    (128, 'Sony PSP 3000', 119.99, 4, 'Pre-owned PlayStation Portable system supporting UMD games and digital media.', 'Sony', 'sony-psp-3000.jpg', 10, 0),
    (129, 'Sony PlayStation Vita', 189.99, 4, 'Pre-owned PlayStation handheld console featuring dual analog sticks and touchscreen controls.', 'Sony', 'sony-playstation-vita.jpg', 8, 1),
    (130, 'Valve Steam Deck LCD 256GB', 399.99, 4, 'Handheld gaming PC featuring a seven-inch LCD display and 256GB SSD storage.', 'Valve', 'valve-steam-deck-lcd.jpg', 12, 0),
    (131, 'Valve Steam Deck OLED 512GB', 549.99, 4, 'Handheld gaming PC featuring a 7.4-inch OLED display and 512GB SSD storage.', 'Valve', 'valve-steam-deck-oled.jpg', 10, 1),
    (132, 'ASUS ROG Ally Z1 Extreme', 599.99, 4, 'Windows handheld gaming PC featuring an AMD Ryzen Z1 Extreme processor and 120Hz display.', 'ASUS', 'asus-rog-ally-z1-extreme.jpg', 10, 1);

-- Gunpla Model Kits: 30 products.
INSERT INTO products (product_id, name, price, category_id, description, subcategory, image_url, stock, featured)
VALUES
    (63, 'EG RX-78-2 Gundam 1/144', 9.99, 5, 'Bandai Spirits Entry Grade RX-78-2 Gundam. Beginner-friendly 1/144 scale model kit.', 'EG', 'gunpla-eg-rx-78-2.jpg', 40, 1),
    (64, 'EG Strike Gundam 1/144', 10.99, 5, 'Bandai Spirits Entry Grade Strike Gundam from Gundam SEED.', 'EG', 'gunpla-eg-strike.jpg', 35, 0),
    (65, 'EG Nu Gundam 1/144', 12.99, 5, 'Bandai Spirits Entry Grade Nu Gundam from Chars Counterattack.', 'EG', 'gunpla-eg-nu.jpg', 30, 0),
    (66, 'HG RX-78-2 Gundam Revive 1/144', 16.99, 5, 'High Grade Universal Century RX-78-2 Gundam with updated articulation.', 'HG', 'gunpla-hg-rx-78-2-revive.jpg', 30, 0),
    (67, 'HG Gundam Aerial 1/144', 19.99, 5, 'Bandai Spirits High Grade Gundam Aerial from The Witch from Mercury.', 'HG', 'gunpla-hg-aerial.jpg', 35, 1),
    (68, 'HG Gundam Aerial Rebuild 1/144', 22.99, 5, 'High Grade upgraded Gundam Aerial Rebuild from The Witch from Mercury.', 'HG', 'gunpla-hg-aerial-rebuild.jpg', 25, 0),
    (69, 'HG Gundam Calibarn 1/144', 24.99, 5, 'High Grade Gundam Calibarn with distinctive weapon and armor design.', 'HG', 'gunpla-hg-calibarn.jpg', 25, 1),
    (70, 'HG Gundam Barbatos 1/144', 17.99, 5, 'High Grade Gundam Barbatos from Iron-Blooded Orphans.', 'HG', 'gunpla-hg-barbatos.jpg', 30, 0),
    (71, 'HG Gundam Barbatos Lupus Rex 1/144', 21.99, 5, 'High Grade Barbatos Lupus Rex with distinctive claws and tail weapon.', 'HG', 'gunpla-hg-barbatos-lupus-rex.jpg', 20, 0),
    (72, 'HG Gundam Lfrith 1/144', 19.99, 5, 'High Grade Gundam Lfrith from The Witch from Mercury Prologue.', 'HG', 'gunpla-hg-lfrith.jpg', 25, 0),
    (73, 'HG Unicorn Gundam Destroy Mode 1/144', 26.99, 5, 'High Grade Unicorn Gundam featuring its Destroy Mode armor.', 'HG', 'gunpla-hg-unicorn-destroy.jpg', 20, 0),
    (74, 'HG Sinanju 1/144', 29.99, 5, 'High Grade Sinanju from Mobile Suit Gundam Unicorn.', 'HG', 'gunpla-hg-sinanju.jpg', 15, 0),
    (75, 'RG RX-78-2 Gundam 2.0 1/144', 39.99, 5, 'Real Grade RX-78-2 Gundam 2.0 with updated construction and articulation.', 'RG', 'gunpla-rg-rx-78-2-20.jpg', 25, 1),
    (76, 'RG Nu Gundam 1/144', 54.99, 5, 'Real Grade Nu Gundam featuring detailed armor and fin funnels.', 'RG', 'gunpla-rg-nu.jpg', 20, 1),
    (77, 'RG Hi-Nu Gundam 1/144', 64.99, 5, 'Real Grade Hi-Nu Gundam with detailed armor and fin funnel equipment.', 'RG', 'gunpla-rg-hi-nu.jpg', 15, 1),
    (78, 'RG Sazabi 1/144', 59.99, 5, 'Real Grade Sazabi from Chars Counterattack with detailed red armor.', 'RG', 'gunpla-rg-sazabi.jpg', 15, 0),
    (79, 'RG Unicorn Gundam 1/144', 49.99, 5, 'Real Grade Unicorn Gundam with transformation features.', 'RG', 'gunpla-rg-unicorn.jpg', 20, 0),
    (80, 'RG Wing Gundam Zero EW 1/144', 34.99, 5, 'Real Grade Wing Gundam Zero from Gundam Wing Endless Waltz.', 'RG', 'gunpla-rg-wing-zero-ew.jpg', 20, 0),
    (81, 'MG RX-78-2 Gundam 3.0 1/100', 59.99, 5, 'Master Grade RX-78-2 Gundam 3.0 with detailed armor and internal structure.', 'MG', 'gunpla-mg-rx-78-2-30.jpg', 15, 0),
    (82, 'MG Gundam Barbatos 1/100', 64.99, 5, 'Master Grade Gundam Barbatos with a detailed Gundam Frame.', 'MG', 'gunpla-mg-barbatos.jpg', 20, 1),
    (83, 'MG Freedom Gundam 2.0 1/100', 54.99, 5, 'Master Grade Freedom Gundam from Gundam SEED with articulated wings.', 'MG', 'gunpla-mg-freedom-20.jpg', 15, 0),
    (84, 'MG Wing Gundam Zero EW Ver.Ka 1/100', 74.99, 5, 'Master Grade Wing Gundam Zero Endless Waltz Ver.Ka.', 'MG', 'gunpla-mg-wing-zero-ver-ka.jpg', 12, 0),
    (85, 'MG Nu Gundam Ver.Ka 1/100', 79.99, 5, 'Master Grade Nu Gundam Ver.Ka with detailed armor and fin funnels.', 'MG', 'gunpla-mg-nu-ver-ka.jpg', 12, 0),
    (86, 'MG Sazabi Ver.Ka 1/100', 89.99, 5, 'Master Grade Sazabi Ver.Ka featuring detailed mechanical construction.', 'MG', 'gunpla-mg-sazabi-ver-ka.jpg', 10, 1),
    (87, 'PG Unleashed RX-78-2 Gundam 1/60', 299.99, 5, 'Premium Perfect Grade Unleashed RX-78-2 Gundam with layered construction.', 'PG', 'gunpla-pg-unleashed-rx-78-2.jpg', 5, 1),
    (88, 'PG Unicorn Gundam 1/60', 249.99, 5, 'Perfect Grade Unicorn Gundam with large-scale transforming armor.', 'PG', 'gunpla-pg-unicorn.jpg', 5, 0),
    (89, 'PG Strike Gundam 1/60', 199.99, 5, 'Perfect Grade Strike Gundam with detailed mechanical construction.', 'PG', 'gunpla-pg-strike.jpg', 6, 0),
    (90, 'SD RX-78-2 Gundam EX Standard', 8.99, 5, 'Super Deformed RX-78-2 Gundam with compact stylized proportions.', 'SD', 'gunpla-sd-rx-78-2.jpg', 40, 0),
    (91, 'SD Gundam Aerial EX Standard', 9.99, 5, 'Super Deformed Gundam Aerial from The Witch from Mercury.', 'SD', 'gunpla-sd-aerial.jpg', 35, 0),
    (92, 'SD Gundam Barbatos EX Standard', 8.99, 5, 'Super Deformed Gundam Barbatos from Iron-Blooded Orphans.', 'SD', 'gunpla-sd-barbatos.jpg', 35, 0);

-- Pokémon TCG: 20 products.
INSERT INTO products (product_id, name, price, category_id, description, subcategory, image_url, stock, featured)
VALUES
    (133, 'Pokemon TCG Scarlet & Violet Booster Pack', 4.49, 6, 'Sealed booster pack from the Scarlet & Violet base expansion featuring Pokemon ex cards.', 'Booster Pack', 'pokemon-tcg-scarlet-violet-pack.jpg', 100, 0),
    (134, 'Pokemon TCG Paldea Evolved Booster Pack', 4.99, 6, 'Sealed booster pack featuring Pokemon from the Paldea region and illustration rare cards.', 'Booster Pack', 'pokemon-tcg-paldea-evolved-pack.jpg', 80, 0),
    (135, 'Pokemon TCG Obsidian Flames Booster Pack', 4.49, 6, 'Sealed booster pack from the expansion featuring type-shifted Tera Pokemon ex.', 'Booster Pack', 'pokemon-tcg-obsidian-flames-pack.jpg', 80, 0),
    (136, 'Pokemon TCG 151 Booster Pack', 12.99, 6, 'Individual sealed booster pack celebrating the original 151 Kanto Pokemon.', 'Booster Pack', 'pokemon-tcg-151-pack.jpg', 50, 1),
    (137, 'Pokemon TCG Paradox Rift Booster Pack', 4.49, 6, 'Sealed booster pack featuring Ancient and Future Pokemon from the Paradox Rift expansion.', 'Booster Pack', 'pokemon-tcg-paradox-rift-pack.jpg', 80, 0),
    (138, 'Pokemon TCG Paldean Fates Booster Pack', 7.99, 6, 'Individual sealed booster pack from the expansion featuring Shiny Pokemon.', 'Booster Pack', 'pokemon-tcg-paldean-fates-pack.jpg', 60, 1),
    (139, 'Pokemon TCG Temporal Forces Booster Pack', 4.49, 6, 'Sealed booster pack featuring Ancient and Future Pokemon and ACE SPEC cards.', 'Booster Pack', 'pokemon-tcg-temporal-forces-pack.jpg', 80, 0),
    (140, 'Pokemon TCG Twilight Masquerade Booster Pack', 5.99, 6, 'Sealed booster pack featuring Pokemon from Kitakami and the Twilight Masquerade expansion.', 'Booster Pack', 'pokemon-tcg-twilight-masquerade-pack.jpg', 70, 1),
    (141, 'Pokemon TCG Shrouded Fable Booster Pack', 4.99, 6, 'Individual sealed booster pack featuring Pecharunt and the Loyal Three.', 'Booster Pack', 'pokemon-tcg-shrouded-fable-pack.jpg', 60, 0),
    (142, 'Pokemon TCG Stellar Crown Booster Pack', 4.49, 6, 'Sealed booster pack from the expansion featuring Stellar Tera Pokemon ex.', 'Booster Pack', 'pokemon-tcg-stellar-crown-pack.jpg', 90, 0),
    (143, 'Pokemon TCG Surging Sparks Booster Pack', 6.99, 6, 'Sealed booster pack from the expansion featuring Stellar Tera Pikachu ex.', 'Booster Pack', 'pokemon-tcg-surging-sparks-pack.jpg', 80, 1),
    (144, 'Pokemon TCG Prismatic Evolutions Booster Pack', 9.99, 6, 'Individual sealed booster pack from the expansion celebrating Eevee and its Evolutions.', 'Booster Pack', 'pokemon-tcg-prismatic-evolutions-pack.jpg', 60, 1),
    (145, 'Pokemon TCG Paldea Evolved Booster Box', 149.99, 6, 'Factory-sealed booster display containing 36 Paldea Evolved booster packs.', 'Booster Box', 'pokemon-tcg-paldea-evolved-box.jpg', 12, 0),
    (146, 'Pokemon TCG Twilight Masquerade Booster Box', 159.99, 6, 'Factory-sealed booster display containing 36 Twilight Masquerade booster packs.', 'Booster Box', 'pokemon-tcg-twilight-masquerade-box.jpg', 12, 1),
    (147, 'Pokemon TCG Surging Sparks Booster Box', 179.99, 6, 'Factory-sealed booster display containing 36 Surging Sparks booster packs.', 'Booster Box', 'pokemon-tcg-surging-sparks-box.jpg', 15, 1),
    (148, 'Pokemon TCG 151 Booster Bundle', 49.99, 6, 'Factory-sealed bundle containing six Pokemon 151 booster packs.', 'Booster Bundle', 'pokemon-tcg-151-bundle.jpg', 25, 1),
    (149, 'Pokemon TCG Prismatic Evolutions Booster Bundle', 39.99, 6, 'Factory-sealed bundle containing six Prismatic Evolutions booster packs.', 'Booster Bundle', 'pokemon-tcg-prismatic-evolutions-bundle.jpg', 30, 1),
    (150, 'Pokemon TCG Paldean Fates Elite Trainer Box', 59.99, 6, 'Sealed Elite Trainer Box containing nine booster packs, a promo card and gameplay accessories.', 'Elite Trainer Box', 'pokemon-tcg-paldean-fates-etb.jpg', 20, 0),
    (151, 'Pokemon TCG Surging Sparks Elite Trainer Box', 54.99, 6, 'Sealed Elite Trainer Box containing nine booster packs, a promo card, sleeves and gameplay accessories.', 'Elite Trainer Box', 'pokemon-tcg-surging-sparks-etb.jpg', 25, 1),
    (152, 'Pokemon TCG Prismatic Evolutions Elite Trainer Box', 79.99, 6, 'Sealed Elite Trainer Box containing nine booster packs, an Eevee promo card and gameplay accessories.', 'Elite Trainer Box', 'pokemon-tcg-prismatic-evolutions-etb.jpg', 20, 1);

-- Yu-Gi-Oh! TCG: 20 products.
INSERT INTO products (product_id, name, price, category_id, description, subcategory, image_url, stock, featured)
VALUES
    (153, 'Yu-Gi-Oh! Legend of Blue Eyes White Dragon Booster Pack', 5.99, 7, 'Sealed anniversary reprint booster pack featuring classic cards from the original Yu-Gi-Oh! expansion.', 'Booster Pack', 'yugioh-legend-blue-eyes-pack.jpg', 80, 1),
    (154, 'Yu-Gi-Oh! Metal Raiders Booster Pack', 4.99, 7, 'Sealed anniversary reprint booster pack featuring classic monsters, traps and fusion cards.', 'Booster Pack', 'yugioh-metal-raiders-pack.jpg', 70, 0),
    (155, 'Yu-Gi-Oh! Spell Ruler Booster Pack', 4.49, 7, 'Sealed anniversary reprint booster pack featuring classic spell cards and Toon monsters.', 'Booster Pack', 'yugioh-spell-ruler-pack.jpg', 70, 0),
    (156, 'Yu-Gi-Oh! Pharaoh''s Servant Booster Pack', 4.49, 7, 'Sealed anniversary reprint booster pack featuring classic monsters and powerful trap cards.', 'Booster Pack', 'yugioh-pharaohs-servant-pack.jpg', 60, 0),
    (157, 'Yu-Gi-Oh! Invasion of Chaos Booster Pack', 5.99, 7, 'Sealed anniversary reprint booster pack featuring iconic Chaos monsters.', 'Booster Pack', 'yugioh-invasion-of-chaos-pack.jpg', 60, 1),
    (158, 'Yu-Gi-Oh! Age of Overlord Booster Pack', 5.49, 7, 'Sealed booster pack featuring new strategies and support for existing archetypes.', 'Booster Pack', 'yugioh-age-of-overlord-pack.jpg', 80, 1),
    (159, 'Yu-Gi-Oh! Phantom Nightmare Booster Pack', 4.49, 7, 'Sealed booster pack introducing new archetypes and support for established strategies.', 'Booster Pack', 'yugioh-phantom-nightmare-pack.jpg', 80, 0),
    (160, 'Yu-Gi-Oh! Legacy of Destruction Booster Pack', 4.49, 7, 'Sealed booster pack featuring new cards inspired by classic monsters and modern strategies.', 'Booster Pack', 'yugioh-legacy-of-destruction-pack.jpg', 80, 0),
    (161, 'Yu-Gi-Oh! The Infinite Forbidden Booster Pack', 4.99, 7, 'Sealed booster pack featuring Exodia-themed support and new competitive strategies.', 'Booster Pack', 'yugioh-infinite-forbidden-pack.jpg', 90, 1),
    (162, 'Yu-Gi-Oh! Rage of the Abyss Booster Pack', 4.99, 7, 'Sealed booster pack featuring WATER monster support and additional archetype cards.', 'Booster Pack', 'yugioh-rage-of-the-abyss-pack.jpg', 90, 0),
    (163, 'Yu-Gi-Oh! 25th Anniversary Rarity Collection Booster Pack', 7.99, 7, 'Sealed specialty booster pack featuring popular cards in multiple foil rarities.', 'Booster Pack', 'yugioh-rarity-collection-pack.jpg', 70, 1),
    (164, 'Yu-Gi-Oh! Quarter Century Bonanza Booster Pack', 6.99, 7, 'Sealed specialty booster pack featuring collectible foil cards and nostalgic reprints.', 'Booster Pack', 'yugioh-quarter-century-bonanza-pack.jpg', 80, 1),
    (165, 'Yu-Gi-Oh! Age of Overlord Booster Box', 99.99, 7, 'Factory-sealed booster display containing 24 Age of Overlord booster packs.', 'Booster Box', 'yugioh-age-of-overlord-box.jpg', 15, 1),
    (166, 'Yu-Gi-Oh! Legacy of Destruction Booster Box', 79.99, 7, 'Factory-sealed booster display containing 24 Legacy of Destruction booster packs.', 'Booster Box', 'yugioh-legacy-of-destruction-box.jpg', 15, 0),
    (167, 'Yu-Gi-Oh! The Infinite Forbidden Booster Box', 89.99, 7, 'Factory-sealed booster display containing 24 The Infinite Forbidden booster packs.', 'Booster Box', 'yugioh-infinite-forbidden-box.jpg', 20, 1),
    (168, 'Yu-Gi-Oh! Rage of the Abyss Booster Box', 89.99, 7, 'Factory-sealed booster display containing 24 Rage of the Abyss booster packs.', 'Booster Box', 'yugioh-rage-of-the-abyss-box.jpg', 20, 0),
    (169, 'Yu-Gi-Oh! Albaz Strike Structure Deck', 14.99, 7, 'Sealed preconstructed structure deck featuring Fallen of Albaz and Fusion-based strategies.', 'Structure Deck', 'yugioh-albaz-strike-deck.jpg', 30, 0),
    (170, 'Yu-Gi-Oh! Fire Kings Structure Deck', 12.99, 7, 'Sealed preconstructed structure deck featuring Fire King monsters and destruction-based strategies.', 'Structure Deck', 'yugioh-fire-kings-deck.jpg', 35, 0),
    (171, 'Yu-Gi-Oh! Blue-Eyes White Destiny Structure Deck', 14.99, 7, 'Sealed preconstructed structure deck featuring Blue-Eyes White Dragon and supporting cards.', 'Structure Deck', 'yugioh-blue-eyes-white-destiny-deck.jpg', 40, 1),
    (172, 'Yu-Gi-Oh! 2024 Tin: Dueling Mirrors', 24.99, 7, 'Sealed anniversary collectible tin containing three Mega-Packs featuring reprinted cards.', 'Collectible Tin', 'yugioh-2024-dueling-mirrors-tin.jpg', 30, 1);

-- Magic: The Gathering: 20 products.
INSERT INTO products (product_id, name, price, category_id, description, subcategory, image_url, stock, featured)
VALUES
    (173, 'MTG Murders at Karlov Manor Play Booster', 4.99, 8, 'Sealed Play Booster featuring mysteries, detectives and investigations on Ravnica.', 'Play Booster', 'mtg-karlov-manor-play-booster.jpg', 80, 0),
    (174, 'MTG Outlaws of Thunder Junction Play Booster', 4.99, 8, 'Sealed Play Booster featuring outlaws, frontier adventures and Western-inspired fantasy.', 'Play Booster', 'mtg-thunder-junction-play-booster.jpg', 80, 0),
    (175, 'MTG Modern Horizons 3 Play Booster', 9.99, 8, 'Sealed Play Booster featuring powerful cards designed for the Modern format.', 'Play Booster', 'mtg-modern-horizons-3-play-booster.jpg', 60, 1),
    (176, 'MTG Bloomburrow Play Booster', 5.49, 8, 'Sealed Play Booster featuring woodland creatures and animal-themed fantasy adventures.', 'Play Booster', 'mtg-bloomburrow-play-booster.jpg', 90, 1),
    (177, 'MTG Duskmourn: House of Horror Play Booster', 5.49, 8, 'Sealed Play Booster featuring supernatural creatures and horror-inspired cards.', 'Play Booster', 'mtg-duskmourn-play-booster.jpg', 80, 0),
    (178, 'MTG Foundations Play Booster', 5.49, 8, 'Sealed Play Booster featuring classic Magic cards and new cards for players of all experience levels.', 'Play Booster', 'mtg-foundations-play-booster.jpg', 100, 1),
    (179, 'MTG Aetherdrift Play Booster', 4.99, 8, 'Sealed Play Booster featuring vehicles, racing teams and a multiversal racing competition.', 'Play Booster', 'mtg-aetherdrift-play-booster.jpg', 80, 0),
    (180, 'MTG Final Fantasy Play Booster', 7.99, 8, 'Sealed Universes Beyond Play Booster featuring characters, creatures and locations from Final Fantasy.', 'Play Booster', 'mtg-final-fantasy-play-booster.jpg', 100, 1),
    (181, 'MTG Modern Horizons 3 Collector Booster', 39.99, 8, 'Sealed premium booster featuring foil cards and special card treatments from Modern Horizons 3.', 'Collector Booster', 'mtg-modern-horizons-3-collector-booster.jpg', 30, 1),
    (182, 'MTG Bloomburrow Collector Booster', 24.99, 8, 'Sealed premium booster featuring foil cards and alternate artwork from Bloomburrow.', 'Collector Booster', 'mtg-bloomburrow-collector-booster.jpg', 40, 1),
    (183, 'MTG Duskmourn: House of Horror Collector Booster', 24.99, 8, 'Sealed premium booster featuring foil cards and special horror-themed card treatments.', 'Collector Booster', 'mtg-duskmourn-collector-booster.jpg', 40, 0),
    (184, 'MTG Final Fantasy Collector Booster', 49.99, 8, 'Sealed premium Universes Beyond booster featuring foil cards and collectible Final Fantasy artwork.', 'Collector Booster', 'mtg-final-fantasy-collector-booster.jpg', 25, 1),
    (185, 'MTG Bloomburrow Play Booster Box', 139.99, 8, 'Factory-sealed booster display containing 36 Bloomburrow Play Boosters.', 'Booster Box', 'mtg-bloomburrow-play-booster-box.jpg', 15, 1),
    (186, 'MTG Duskmourn: House of Horror Play Booster Box', 139.99, 8, 'Factory-sealed booster display containing 36 Duskmourn Play Boosters.', 'Booster Box', 'mtg-duskmourn-play-booster-box.jpg', 15, 0),
    (187, 'MTG Foundations Play Booster Box', 149.99, 8, 'Factory-sealed booster display containing 36 Foundations Play Boosters.', 'Booster Box', 'mtg-foundations-play-booster-box.jpg', 20, 1),
    (188, 'MTG Final Fantasy Play Booster Box', 189.99, 8, 'Factory-sealed booster display containing 30 Final Fantasy Play Boosters.', 'Booster Box', 'mtg-final-fantasy-play-booster-box.jpg', 20, 1),
    (189, 'MTG Bloomburrow Family Matters Commander Deck', 49.99, 8, 'Sealed 100-card Commander deck featuring creature tokens and offspring strategies.', 'Commander Deck', 'mtg-bloomburrow-family-matters-deck.jpg', 20, 0),
    (190, 'MTG Bloomburrow Peace Offering Commander Deck', 49.99, 8, 'Sealed 100-card Commander deck featuring political gameplay and shared resources.', 'Commander Deck', 'mtg-bloomburrow-peace-offering-deck.jpg', 20, 0),
    (191, 'MTG Final Fantasy Counter Blitz Commander Deck', 69.99, 8, 'Sealed 100-card Commander deck inspired by Final Fantasy X and counter-based strategies.', 'Commander Deck', 'mtg-final-fantasy-counter-blitz-deck.jpg', 25, 1),
    (192, 'MTG Final Fantasy Revival Trance Commander Deck', 69.99, 8, 'Sealed 100-card Commander deck inspired by Final Fantasy VI and graveyard strategies.', 'Commander Deck', 'mtg-final-fantasy-revival-trance-deck.jpg', 25, 1);

-- Collectibles: 22 products.
INSERT INTO products (product_id, name, price, category_id, description, subcategory, image_url, stock, featured)
VALUES
    (243, 'Persona 5 Futaba Sakura Nendoroid', 59.99, 9, 'Display the Phantom Thieves’ navigator with her signature glasses and headphones.', 'Figure', 'persona-5-futaba-sakura-nendoroid.jpg', 8, 1),
    (244, 'Persona 5 Makoto Niijima Nendoroid - Queen', 64.99, 9, 'Add the student council president in her Queen outfit to your lineup.', 'Figure', 'persona-5-makoto-niijima-nendoroid-queen.jpg', 8, 0),
    (245, 'Persona 5 Ann Takamaki Nendoroid - Panther', 64.99, 9, 'A poseable Panther figure in her red Phantom Thief suit.', 'Figure', 'persona-5-ann-takamaki-nendoroid-panther.jpg', 8, 0),
    (246, 'Persona 5 Yusuke Kitagawa Nendoroid - Fox', 64.99, 9, 'Display Fox with his white mask and sword.', 'Figure', 'persona-5-yusuke-kitagawa-nendoroid-fox.jpg', 8, 0),
    (247, 'Persona 5 Goro Akechi Nendoroid - Crow', 69.99, 9, 'A miniature of the detective in his white Phantom Thief uniform.', 'Figure', 'persona-5-goro-akechi-nendoroid-crow.jpg', 8, 0),
    (248, 'Persona 4 Teddie Nendoroid', 54.99, 9, 'Bring the red and white bear from the TV World to your shelf.', 'Figure', 'persona-4-teddie-nendoroid.jpg', 8, 0),
    (249, 'Eevee Sitting Cuties Plush', 16.99, 9, 'A seated Eevee with a fluffy cream collar and pointed ears.', 'Plush', 'eevee-sitting-cuties-plush.jpg', 8, 0),
    (250, 'Gengar Sitting Cuties Plush', 16.99, 9, 'A grinning purple Ghost-type companion for your desk.', 'Plush', 'gengar-sitting-cuties-plush.jpg', 8, 1),
    (251, 'Snorlax Sitting Cuties Plush', 18.99, 9, 'Give sleepy Snorlax a place to rest beside your monitor.', 'Plush', 'snorlax-sitting-cuties-plush.jpg', 10, 0),
    (252, 'Dragonite Sitting Cuties Plush', 18.99, 9, 'A soft orange Dragonite with small wings and curled antennae.', 'Plush', 'dragonite-sitting-cuties-plush.jpg', 10, 0),
    (253, 'Mew Sitting Cuties Plush', 16.99, 9, 'A pink Mew plush with blue eyes and a long tail.', 'Plush', 'mew-sitting-cuties-plush.jpg', 10, 0),
    (254, 'Bulbasaur Sitting Cuties Plush', 16.99, 9, 'A seated Kanto starter with a green bulb on its back.', 'Plush', 'bulbasaur-sitting-cuties-plush.jpg', 10, 0),
    (255, 'Link amiibo - Tears of the Kingdom', 19.99, 9, 'Link reaches forward with the power of his new arm.', 'amiibo', 'link-amiibo-tears-of-the-kingdom.jpg', 10, 1),
    (256, 'Zelda amiibo - Tears of the Kingdom', 19.99, 9, 'Princess Zelda holds the damaged Master Sword in this display figure.', 'amiibo', 'zelda-amiibo-tears-of-the-kingdom.jpg', 10, 0),
    (257, 'Ganondorf amiibo - Tears of the Kingdom', 24.99, 9, 'A wide-stance Ganondorf figure from Tears of the Kingdom.', 'amiibo', 'ganondorf-amiibo-tears-of-the-kingdom.jpg', 10, 0),
    (258, 'Cloud amiibo - Super Smash Bros.', 19.99, 9, 'Cloud Strife carries his Buster Sword in the Super Smash Bros. series.', 'amiibo', 'cloud-amiibo-super-smash-bros.jpg', 10, 0),
    (259, 'Persona 5 Joker Nendoroid', 59.99, 9, 'Pose the leader of the Phantom Thieves in his signature mask.', 'Figure', 'persona-5-joker-nendoroid.jpg', 8, 1),
    (260, 'Persona 5 Morgana Nendoroid', 54.99, 9, 'Add the Phantom Thieves’ feline guide to your display.', 'Figure', 'persona-5-morgana-nendoroid.jpg', 8, 0),
    (261, 'Persona 4 Yu Narukami Figure', 79.99, 9, 'Display the Investigation Team leader in his school uniform.', 'Figure', 'persona-4-yu-narukami-figure.jpg', 8, 0),
    (262, 'Persona 3 Reload Protagonist POP UP PARADE', 44.99, 9, 'A display figure of the blue-haired protagonist in uniform.', 'Figure', 'persona-3-reload-protagonist-pop-up-parade.jpg', 8, 0),
    (263, 'Hollow Knight Knight Plush', 29.99, 9, 'A soft version of the tiny explorer of Hallownest.', 'Plush', 'hollow-knight-knight-plush.jpg', 8, 1),
    (264, 'Pikachu Sitting Cuties Plush', 16.99, 9, 'A seated Pikachu plush for a desk or display shelf.', 'Plush', 'pikachu-sitting-cuties-plush.jpg', 8, 0);

COMMIT;

-- 3. Read-only post-import verification (expected: 7, 9, 264, 264).
SELECT COUNT(*) AS total_tables
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_TYPE = 'BASE TABLE';
SELECT COUNT(*) AS total_categories FROM categories;
SELECT COUNT(*) AS total_products,
       COUNT(DISTINCT image_url) AS distinct_image_filenames
FROM products;

SELECT c.category_id, c.name AS category_name, COUNT(p.product_id) AS product_count
FROM categories c LEFT JOIN products p ON p.category_id = c.category_id
GROUP BY c.category_id, c.name ORDER BY c.category_id;

-- Every query below should return zero rows.
SELECT name, COUNT(*) AS copies FROM categories GROUP BY name HAVING COUNT(*) > 1;
SELECT category_id, name, COUNT(*) AS copies FROM products
GROUP BY category_id, name HAVING COUNT(*) > 1;
SELECT image_url, COUNT(*) AS copies FROM products
GROUP BY image_url HAVING COUNT(*) > 1;
SELECT p.product_id FROM products p LEFT JOIN categories c ON p.category_id = c.category_id
WHERE c.category_id IS NULL;
SELECT product_id FROM products WHERE price < 0 OR stock < 0 OR featured NOT IN (0,1)
OR image_url IS NULL OR image_url = '';

-- Every count below should be zero on a new installation.
SELECT 'users' AS table_name, COUNT(*) AS row_count FROM users
UNION ALL SELECT 'profiles', COUNT(*) FROM profiles
UNION ALL SELECT 'shopping_cart', COUNT(*) FROM shopping_cart
UNION ALL SELECT 'orders', COUNT(*) FROM orders
UNION ALL SELECT 'order_line_items', COUNT(*) FROM order_line_items;
