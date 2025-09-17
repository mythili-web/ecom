-- Seed data for Payment Method Types and Regional Payment Methods
-- File: 05_payment_method_seed.sql

-- Payment Method Types
INSERT INTO payment_method_type (
  id, code, name, display_name, description, is_digital, requires_kyc, is_instant,
  logo_url, icon_url, is_active, supported_currencies, minimum_amount, maximum_amount,
  processing_time, fees, popularity, age_restriction, sort_order, created_at, updated_at,
  created_by_id, modified_by_id, category_id, security_level_id
) VALUES
-- Cash on Delivery
(1, 'COD', 'Cash on Delivery', 'Cash on Delivery', 'Pay with cash when your order is delivered', FALSE, FALSE, FALSE,
 NULL, NULL, TRUE, '["GBP"]', 0.00, 1000.00,
 'Upon delivery', '{"fee": 0.00}', 85, NULL, 1, NOW(), NOW(), 1, 1, NULL, NULL),

-- PayPal
(2, 'PAYPAL', 'PayPal', 'PayPal', 'Secure online payment through PayPal', TRUE, FALSE, TRUE,
 'https://www.paypalobjects.com/webstatic/en_US/i/buttons/PP_logo_h_100x26.png', NULL, TRUE, '["GBP","USD","EUR"]', 0.01, 5000.00,
 'Instant', '{"percentage": 2.9, "fixed": 0.30}', 95, 18, 2, NOW(), NOW(), 1, 1, NULL, NULL);

-- Regional Payment Methods for England (Country ID = 1)
INSERT INTO regional_payment_method (
  id, is_active, is_default, is_popular, display_order, local_name, local_description,
  minimum_amount, maximum_amount, daily_limit, monthly_limit, fees, promotional_offer,
  compliance_notes, kyc_required, tax_applicable, holiday_restrictions,
  country_id, state_id, city_id, payment_method_type_id, gateway_id
) VALUES
-- Cash on Delivery for England
(1, TRUE, FALSE, TRUE, 1, 'Cash on Delivery', 'Pay in cash when your order arrives at your doorstep',
 0.00, 500.00, 1000.00, 5000.00, '{"fee": 0.00}', 'Free delivery on orders over £50',
 'UK delivery regulations apply', FALSE, TRUE, '{"christmas": "extra_charge_5GBP"}',
 1, NULL, NULL, 1, NULL),

-- PayPal for England
(2, TRUE, TRUE, TRUE, 2, 'PayPal', 'Fast and secure payment through PayPal',
 0.01, 2500.00, 5000.00, 25000.00, '{"percentage": 2.9, "fixed": 0.30}', '3D Secure protection included',
 'PSD2 compliant', FALSE, TRUE, NULL,
 1, NULL, NULL, 2, NULL);