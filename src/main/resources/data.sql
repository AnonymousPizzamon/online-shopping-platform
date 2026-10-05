-- Seed data. Owned by R5 (Alden).
--
-- Runs on every startup, after Hibernate has created the tables
-- (spring.jpa.defer-datasource-initialization=true), so every insert must be
-- safe to repeat: ON CONFLICT DO NOTHING keeps edits made through the app.
--
-- Items are seeded by catalog/CatalogSeedData and demo orders by
-- order/DemoOrderSeedData, because both need Java to build their rows.

-- Every account's password is "password". The hash is BCrypt, matching the
-- PasswordEncoder bean in SecurityConfig.
INSERT INTO users (username, password, name, role) VALUES
    ('shopper', '$2a$10$T880aJ02NcJ0kU/y5e4qmudpUFykRpLMg7t5qASmWhhAdBruU5O7C', 'Sam Shopper',   'USER'),
    ('admin',   '$2a$10$T880aJ02NcJ0kU/y5e4qmudpUFykRpLMg7t5qASmWhhAdBruU5O7C', 'Store Admin',   'ADMIN'),
    ('taylor',  '$2a$10$T880aJ02NcJ0kU/y5e4qmudpUFykRpLMg7t5qASmWhhAdBruU5O7C', 'Taylor Nguyen', 'USER'),
    ('jordan',  '$2a$10$T880aJ02NcJ0kU/y5e4qmudpUFykRpLMg7t5qASmWhhAdBruU5O7C', 'Jordan Lee',    'USER')
ON CONFLICT (username) DO NOTHING;

INSERT INTO discount_codes (code, percent_off) VALUES
    ('TEAM9',  10),
    ('SAVE20', 20)
ON CONFLICT (code) DO NOTHING;
