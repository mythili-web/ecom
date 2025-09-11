-- Seed data for England: Country, State, City
-- All tables now include explicit id values and created_by_id (admin user id = 1)

-- Country
INSERT INTO country (id, name, code, phone_code, currency, timezone, date_format, is_active, supported_payment_gateways, supported_languages, tax_rate, primary_auth_method, secondary_auth_method, phone_number_format, require_phone_verification, require_email_verification, allow_social_login, supported_social_providers, otp_length, otp_expiry_minutes, created_date, modified_date, created_by_id)
VALUES (1, 'England', 'ENG', '+44', 'GBP', 'Europe/London', 'dd/MM/yyyy', TRUE, '["Stripe","PayPal"]', '["en"]', 20.0, 'EMAIL', 'PHONE', '^\\+44[0-9]{10}$', TRUE, TRUE, TRUE, '["Google","Facebook"]', 6, 10, NOW(), NOW(), 1);

-- States (Counties)
INSERT INTO state (id, name, code, is_active, created_date, modified_date, created_by_id)
VALUES (1, 'Greater London', 'GLON', TRUE, NOW(), NOW(), 1),
       (2, 'West Midlands', 'WMID', TRUE, NOW(), NOW(), 1),
       (3, 'Greater Manchester', 'GMAN', TRUE, NOW(), NOW(), 1),
       (4, 'Merseyside', 'MERS', TRUE, NOW(), NOW(), 1),
       (5, 'Tyne and Wear', 'TYNE', TRUE, NOW(), NOW(), 1),
       (6, 'West Yorkshire', 'WYOR', TRUE, NOW(), NOW(), 1),
       (7, 'South Yorkshire', 'SYOR', TRUE, NOW(), NOW(), 1),
       (8, 'Hampshire', 'HAMP', TRUE, NOW(), NOW(), 1),
       (9, 'Kent', 'KENT', TRUE, NOW(), NOW(), 1),
       (10, 'Surrey', 'SURR', TRUE, NOW(), NOW(), 1),
       (11, 'Essex', 'ESSE', TRUE, NOW(), NOW(), 1);

-- Cities
INSERT INTO city (id, name, code, is_active, delivery_available, cod_available, created_date, modified_date, created_by_id)
VALUES (1, 'London', 'LON', TRUE, TRUE, TRUE, NOW(), NOW(), 1),
       (2, 'Birmingham', 'BIR', TRUE, TRUE, TRUE, NOW(), NOW(), 1),
       (3, 'Manchester', 'MAN', TRUE, TRUE, TRUE, NOW(), NOW(), 1),
       (4, 'Liverpool', 'LIV', TRUE, TRUE, TRUE, NOW(), NOW(), 1),
       (5, 'Newcastle', 'NEWC', TRUE, TRUE, TRUE, NOW(), NOW(), 1),
       (6, 'Leeds', 'LEED', TRUE, TRUE, TRUE, NOW(), NOW(), 1),
       (7, 'Sheffield', 'SHEF', TRUE, TRUE, TRUE, NOW(), NOW(), 1),
       (8, 'Southampton', 'SOUT', TRUE, TRUE, TRUE, NOW(), NOW(), 1),
       (9, 'Portsmouth', 'PORT', TRUE, TRUE, TRUE, NOW(), NOW(), 1),
       (10, 'Maidstone', 'MAID', TRUE, TRUE, TRUE, NOW(), NOW(), 1),
       (11, 'Guildford', 'GUIL', TRUE, TRUE, TRUE, NOW(), NOW(), 1),
       (12, 'Chelmsford', 'CHEL', TRUE, TRUE, TRUE, NOW(), NOW(), 1);
