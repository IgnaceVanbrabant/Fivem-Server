-- ============================================================================
-- Demo store catalog. This is showcase content for the portfolio site;
-- a real deployment would manage the catalog through the admin API instead.
-- Images are royalty-free Unsplash stock photography (cars/locations only —
-- no real people are used anywhere on the site).
-- ============================================================================

INSERT INTO store_categories (slug, name, description, sort_order) VALUES
    ('vehicles',      'Vehicles',      'Imported and custom vehicles delivered to your in-city garage.', 1),
    ('businesses',    'Businesses',    'Player-owned business licenses with full RP mechanics.', 2),
    ('melee-weapons', 'Melee Weapons', 'Cosmetic melee items for roleplay scenes.', 3),
    ('subscriptions', 'Subscriptions', 'Queue priority and cosmetic perks. Never pay-to-win.', 4);

INSERT INTO store_items (category_id, item_type, slug, name, description, price_cents, image_url, billing_period_days) VALUES
    -- Vehicles
    ((SELECT id FROM store_categories WHERE slug = 'vehicles'), 'CAR', 'sultan-classic', 'Sultan Classic',
     'A tuner icon. Comes with a personalised plate and garage slot.', 2499,
     'https://images.unsplash.com/photo-1552519507-da3b142c6e3d?w=1200&q=80', NULL),
    ((SELECT id FROM store_categories WHERE slug = 'vehicles'), 'CAR', 'coastal-cruiser', 'Coastal Cruiser',
     'Open-top cruiser built for the Del Perro sunset strip.', 2999,
     'https://images.unsplash.com/photo-1502877338535-766e1452684a?w=1200&q=80', NULL),
    ((SELECT id FROM store_categories WHERE slug = 'vehicles'), 'CAR', 'night-runner', 'Night Runner',
     'Blacked-out street racer with underglow options.', 3499,
     'https://images.unsplash.com/photo-1493238792000-8113da705763?w=1200&q=80', NULL),
    ((SELECT id FROM store_categories WHERE slug = 'vehicles'), 'CAR', 'dune-drifter', 'Dune Drifter',
     'Off-road build for Sandy Shores expeditions.', 1999,
     'https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?w=1200&q=80', NULL),

    -- Businesses
    ((SELECT id FROM store_categories WHERE slug = 'businesses'), 'BUSINESS', 'downtown-diner', 'Downtown Diner',
     'A fully scripted diner: hire staff, set menus, run events.', 7999,
     'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=1200&q=80', NULL),
    ((SELECT id FROM store_categories WHERE slug = 'businesses'), 'BUSINESS', 'harbor-garage', 'Harbor Mechanic Garage',
     'Vehicle repair and tuning shop with employee payroll.', 9999,
     'https://images.unsplash.com/photo-1486262715619-67b85e0b08d3?w=1200&q=80', NULL),
    ((SELECT id FROM store_categories WHERE slug = 'businesses'), 'BUSINESS', 'vinewood-club', 'Vinewood Nightclub',
     'Nightclub with DJ booth, security roster and door pricing.', 12999,
     'https://images.unsplash.com/photo-1566737236500-c8ac43014a67?w=1200&q=80', NULL),

    -- Melee weapons (cosmetic RP items)
    ((SELECT id FROM store_categories WHERE slug = 'melee-weapons'), 'MELEE', 'engraved-bat', 'Engraved Baseball Bat',
     'Cosmetic engraved bat skin for roleplay scenes.', 499,
     'https://images.unsplash.com/photo-1508344928928-7165b67de128?w=1200&q=80', NULL),
    ((SELECT id FROM store_categories WHERE slug = 'melee-weapons'), 'MELEE', 'antique-cane', 'Antique Cane',
     'A distinguished walking cane for your character.', 399,
     'https://images.unsplash.com/photo-1520045892732-304bc3ac5d8e?w=1200&q=80', NULL),

    -- Subscriptions (cosmetic / QoL only — deliberately not pay-to-win)
    ((SELECT id FROM store_categories WHERE slug = 'subscriptions'), 'SUBSCRIPTION', 'priority-bronze', 'Bronze Priority',
     'Queue priority tier 1 and a bronze name tag. No gameplay advantages.', 599,
     'https://images.unsplash.com/photo-1519245659620-e859806a8d3b?w=1200&q=80', 30),
    ((SELECT id FROM store_categories WHERE slug = 'subscriptions'), 'SUBSCRIPTION', 'priority-silver', 'Silver Priority',
     'Queue priority tier 2, silver tag and custom chat name colour.', 999,
     'https://images.unsplash.com/photo-1519681393784-d120267933ba?w=1200&q=80', 30),
    ((SELECT id FROM store_categories WHERE slug = 'subscriptions'), 'SUBSCRIPTION', 'priority-gold', 'Gold Priority',
     'Top queue priority, gold tag, chat colour and a monthly cosmetic crate.', 1499,
     'https://images.unsplash.com/photo-1518098268026-4e89f1a2cd8e?w=1200&q=80', 30);
