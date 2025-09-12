INSERT INTO role (
    id, code, name, display_name, description, category, level, is_active, is_default, requires_approval, permissions, restrictions, validity_period, max_users, current_users, can_be_revoked, revoke_reason, created_date, created_by_id
) VALUES
    (1, 'CUSTOMER', 'Customer', 'Product Customer', 'End user who purchases products', 'BUSINESS', 1, TRUE, TRUE, FALSE, '["VIEW_PRODUCTS","PLACE_ORDER"]', '[]', NULL, NULL, 0, TRUE, NULL, NOW(), 10),
    (2, 'VENDOR', 'Vendor', 'Product Vendor', 'User who sells products', 'BUSINESS', 2, TRUE, FALSE, TRUE, '["MANAGE_PRODUCTS","VIEW_ORDERS"]', '[]', NULL, NULL, 0, TRUE, NULL, NOW(), 10),
    (3, 'ADMIN', 'Administrator', 'System Administrator', 'User with full system access', 'SYSTEM', 10, TRUE, FALSE, FALSE, '["ALL_PERMISSIONS"]', '[]', NULL, NULL, 0, TRUE, NULL, NOW(), 10),
    (4, 'MODERATOR', 'Moderator', 'Support Moderator', 'User who moderates content and users', 'SUPPORT', 5, TRUE, FALSE, TRUE, '["MODERATE_USERS","MODERATE_CONTENT"]', '[]', NULL, NULL, 0, TRUE, NULL, NOW(), 10);
