-- ==========================================================
-- V2: Seed default products and an initial admin user
-- ==========================================================

INSERT INTO product (name, category, active) VALUES
    ('Wheat',  'Grain',      TRUE),
    ('Maize',  'Grain',      TRUE),
    ('Potato', 'Vegetable',  TRUE),
    ('Onion',  'Vegetable',  TRUE),
    ('Tomato', 'Vegetable',  TRUE),
    ('Chilli', 'Vegetable',  TRUE);

-- Default admin: username=admin / password=admin123
-- Password below is a BCrypt hash of "admin123" — change it before going anywhere near production.
INSERT INTO admin (username, password, role) VALUES
    ('admin', '$2b$10$GR3S9sT2CWIkFJKcqyg01ed2hA6FUu4XALymaA0AHIped99.mIpnG', 'ADMIN');
