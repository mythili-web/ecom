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

       
       -- Pincodes (sample seed data)
INSERT INTO pincode (
  id, code, area, district, is_active, delivery_available, express_delivery_available, same_day_delivery_available,
  cod_available, standard_delivery_days, express_delivery_days, same_day_delivery_cutoff, is_urban, service_level,
  last_mile_partner, hub_distance, standard_delivery_charge, express_delivery_charge, same_day_delivery_charge,
  free_delivery_threshold, cod_charge, latitude, longitude, delivery_restrictions, special_instructions, blacklisted_categories,
  holiday_delivery, weekend_delivery, delivery_time_slots, high_risk_area, security_deposit, verification_required,
  average_delivery_rating, delivery_attempts, successful_deliveries, rto_rate, customer_complaint_rate, created_date, modified_date, created_by_id, modified_by_id, city_id)
VALUES
  (1001, 'SW1A1AA', 'Westminster', 'City of Westminster', TRUE, TRUE, TRUE, TRUE, TRUE, 2, 1, '18:00', TRUE, 'STANDARD', 'DHL', 5.2, 4.50, 9.99, 19.99, 50.00, 2.00, 51.5010, -0.1416, NULL, NULL, NULL, TRUE, TRUE, '09:00-18:00', FALSE, 0.00, TRUE, 4.8, 120, 118, 1.5, 0.02, NOW(), NOW(), 1, 1, 1),
  (1002, 'B11AA', 'City Centre', 'Birmingham', TRUE, TRUE, TRUE, FALSE, TRUE, 3, 1, '17:00', TRUE, 'STANDARD', 'Royal Mail', 12.0, 3.99, 7.99, 15.99, 40.00, 1.50, 52.4862, -1.8904, NULL, 'Leave at reception if not available', NULL, TRUE, TRUE, '09:00-17:00', FALSE, 0.00, TRUE, 4.5, 90, 88, 2.0, 0.03, NOW(), NOW(), 1, 1, 2),
  (1003, 'M11AE', 'Central', 'Manchester', TRUE, TRUE, TRUE, TRUE, TRUE, 2, 1, '19:00', TRUE, 'STANDARD', 'Hermes', 8.5, 3.50, 8.50, 18.00, 35.00, 1.75, 53.4808, -2.2426, NULL, NULL, NULL, TRUE, FALSE, '10:00-20:00', FALSE, 0.00, TRUE, 4.6, 75, 73, 1.8, 0.025, NOW(), NOW(), 1, 1, 3),
  (1004, 'L11AA', 'City Centre', 'Liverpool', TRUE, TRUE, FALSE, FALSE, TRUE, 4, 0, NULL, TRUE, 'STANDARD', 'DHL', 15.0, 4.00, 0.00, 0.00, 30.00, 2.00, 53.4084, -2.9916, 'No large appliances', NULL, NULL, TRUE, TRUE, '09:00-17:00', TRUE, 0.00, TRUE, 4.2, 60, 58, 3.0, 0.05, NOW(), NOW(), 1, 1, 4),
  (1005, 'NE11AA', 'Newcastle Centre', 'Newcastle upon Tyne', TRUE, TRUE, FALSE, FALSE, TRUE, 5, 0, NULL, TRUE, 'STANDARD', 'Royal Mail', 25.0, 5.00, 0.00, 0.00, 60.00, 3.00, 54.9783, -1.6178, NULL, NULL, NULL, TRUE, TRUE, '09:00-16:00', TRUE, 0.00, TRUE, 4.0, 40, 38, 4.0, 0.06, NOW(), NOW(), 1, 1, 5),
  (1006, 'LS11AA', 'Leeds City', 'Leeds', TRUE, TRUE, TRUE, FALSE, TRUE, 3, 1, '17:30', TRUE, 'STANDARD', 'DHL', 18.2, 4.25, 8.00, 18.00, 45.00, 1.80, 53.8008, -1.5491, NULL, 'Contact before delivery on weekends', NULL, TRUE, TRUE, '09:00-17:30', FALSE, 0.00, TRUE, 4.4, 85, 83, 2.2, 0.03, NOW(), NOW(), 1, 1, 6);

-- end of pincodes sample
