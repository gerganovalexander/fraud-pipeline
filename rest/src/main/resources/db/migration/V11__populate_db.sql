-- =====================================
-- Users
-- =====================================
INSERT INTO users (id, email, creation_timestamp)
VALUES
    ('11111111-1111-1111-1111-111111111111', 'alice@example.com', now()),
    ('22222222-2222-2222-2222-222222222222', 'bob@example.com', now()),
    ('33333333-3333-3333-3333-333333333333', 'carol@example.com', now()),
    ('44444444-4444-4444-4444-444444444444', 'dave@example.com', now()),
    ('55555555-5555-5555-5555-555555555555', 'eve@example.com', now());

-- =====================================
-- Blacklisted Countries
-- =====================================
INSERT INTO blacklisted_countries (id, country_code, country_name, creation_timestamp)
VALUES
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'NG', 'Nigeria', now()),
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'IR', 'Iran', now()),
    ('cccccccc-cccc-cccc-cccc-cccccccccccc', 'KP', 'North Korea', now());

-- =====================================
-- Transactions
-- =====================================
-- Alice: 2 initial transactions (last minute)
INSERT INTO transactions (id, user_id, amount, transaction_timestamp, country_code, latitude, longitude, creation_timestamp)
VALUES
    ('10000000-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 100.00, now() - interval '50 seconds', 'US', 40.7128, -74.0060, now()),
    ('10000000-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 200.00, now() - interval '40 seconds', 'US', 40.7128, -74.0060, now());

-- Bob: 1 transaction in US (to be combined with Postman to reach 3 countries)
INSERT INTO transactions (id, user_id, amount, transaction_timestamp, country_code, latitude, longitude, creation_timestamp)
VALUES
    ('20000000-0000-0000-0000-000000000001', '22222222-2222-2222-2222-222222222222', 150.00, now() - interval '9 minutes', 'US', 40.7128, -74.0060, now());

-- Carol: 3 transactions in same location (for distance rule, Postman will add distant one)
INSERT INTO transactions (id, user_id, amount, transaction_timestamp, country_code, latitude, longitude, creation_timestamp)
VALUES
    ('30000000-0000-0000-0000-000000000001', '33333333-3333-3333-3333-333333333333', 120.00, now() - interval '25 minutes', 'US', 34.0522, -118.2437, now()),
    ('30000000-0000-0000-0000-000000000002', '33333333-3333-3333-3333-333333333333', 130.00, now() - interval '20 minutes', 'US', 34.0522, -118.2437, now()),
    ('30000000-0000-0000-0000-000000000003', '33333333-3333-3333-3333-333333333333', 140.00, now() - interval '15 minutes', 'US', 34.0522, -118.2437, now());

