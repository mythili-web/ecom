-- filepath: d:\chandrika\ecom\src\main\resources\seeddata\09_shipping_seed.sql
-- Seed data for shipping and tracking tables

-- shipping_method (master/catalog)
INSERT INTO shipping_method (
    id, name, code, description, carrier, delivery_time, tracking_required, signature_required, insurance_available, is_active, sort_order, estimated_min_days, estimated_max_days, is_default, available_for_cod, max_weight, max_dimensions, service_level, created_at, created_by_id
) VALUES
    (1, 'Standard Shipping', 'STD', 'Standard ground shipping', 'LocalCarrier', '3-7 business days', TRUE, FALSE, FALSE, TRUE, 10, 3, 7, TRUE, TRUE, 30.0, '50x40x40', 'STANDARD', NOW(), 1),
    (2, 'Express Shipping', 'EXP', 'Faster delivery', 'FastShip', '1-3 business days', TRUE, TRUE, TRUE, TRUE, 5, 1, 3, FALSE, FALSE, 20.0, '40x30x30', 'EXPRESS', NOW(), 1),
    (3, 'DHL Express', 'DHL', 'International express (DHL)', 'DHL', '2-5 business days', TRUE, TRUE, TRUE, TRUE, 1, 2, 5, FALSE, FALSE, 30.0, '60x50x50', 'EXPRESS', NOW(), 1);

-- shipping_rate (configuration/lookup) -- country_id set to 1 (User 1 value for country_id)
INSERT INTO shipping_rate (
    id, shipping_method_id, country_id, state_id, city_id, min_weight, max_weight, min_order_value, max_order_value, rate, free_shipping_threshold, additional_item_rate, handling_fee, fuel_surcharge, is_active, priority, conditions, valid_from, valid_until, created_at, created_by_id
) VALUES
    (1, 1, 1, NULL, NULL, 0.0, 5.0, 0.0, NULL, 5.00, 50.00, 1.00, 0.50, 0.0, TRUE, 10, NULL, NOW(), NULL, NOW(), 1),
    (2, 1, 1, NULL, NULL, 5.01, 20.0, 0.0, NULL, 10.00, 150.00, 2.00, 1.00, 0.0, TRUE, 20, NULL, NOW(), NULL, NOW(), 1),
    (3, 2, 1, NULL, NULL, 0.0, 10.0, 0.0, NULL, 15.00, NULL, 3.00, 1.50, 0.0, TRUE, 5, NULL, NOW(), NULL, NOW(), 1),
    (4, 3, 1, NULL, NULL, 0.0, 30.0, 0.0, NULL, 25.00, NULL, 5.00, 2.50, 0.0, TRUE, 1, NULL, NOW(), NULL, NOW(), 1);
