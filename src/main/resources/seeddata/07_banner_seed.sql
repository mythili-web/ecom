INSERT INTO banner (
    id, title, description, image_url, mobile_image_url, link_url, link_type, position,
    start_date, end_date, is_active, priority, click_count, impression_count,
    target_audience, device_type, category_id
) VALUES
-- Home Hero Banner (Main banner at top of homepage)
(1, 'Welcome to Our Store', 'Discover amazing products with great deals', 'https://images.unsplash.com/photo-1441986300917-64674bd600d8?w=1200&h=600&fit=crop&auto=format', 'https://images.unsplash.com/photo-1441986300917-64674bd600d8?w=600&h=800&fit=crop&auto=format', '/shop', 'PAGE', 'HOME_HERO', '2025-01-01 00:00:00', '2025-12-31 23:59:59', true, 1, 0, 0, 'ALL_USERS', 'ALL', NULL),

-- Home Secondary Banners (Below hero, max 2-4 typically)
(2, 'Electronics Sale', 'Up to 50% off on latest gadgets', 'https://images.unsplash.com/photo-1498049794561-7780e7231661?w=800&h=400&fit=crop&auto=format', 'https://images.unsplash.com/photo-1498049794561-7780e7231661?w=400&h=600&fit=crop&auto=format', '/shop/category/electronics', 'CATEGORY', 'HOME_SECONDARY', '2025-01-01 00:00:00', '2025-12-31 23:59:59', true, 2, 0, 0, 'ALL_USERS', 'ALL', 1),

(3, 'Fashion Collection', 'New arrivals in fashion', 'https://images.unsplash.com/photo-1445205170230-053b83016050?w=800&h=400&fit=crop&auto=format', 'https://images.unsplash.com/photo-1445205170230-053b83016050?w=400&h=600&fit=crop&auto=format', '/shop/category/fashion', 'CATEGORY', 'HOME_SECONDARY', '2025-01-01 00:00:00', '2025-12-31 23:59:59', true, 3, 0, 0, 'ALL_USERS', 'ALL', 2),

-- Category Top Banner (For category pages)
(4, 'Special Category Offer', 'Exclusive deals on this category', 'https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=800&h=400&fit=crop&auto=format', 'https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=400&h=600&fit=crop&auto=format', '/shop', 'PAGE', 'CATEGORY_TOP', '2025-01-01 00:00:00', '2025-12-31 23:59:59', true, 1, 0, 0, 'ALL_USERS', 'ALL', 1),

-- Product Sidebar Banner
(5, 'Related Products', 'You might also like', 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800&h=400&fit=crop&auto=format', 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=600&fit=crop&auto=format', '/shop', 'PAGE', 'PRODUCT_SIDEBAR', '2025-01-01 00:00:00', '2025-12-31 23:59:59', true, 1, 0, 0, 'ALL_USERS', 'ALL', NULL),

-- Checkout Banner
(6, 'Complete Your Purchase', 'Add these items to your cart', 'https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=800&h=400&fit=crop&auto=format', 'https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=400&h=600&fit=crop&auto=format', '/shop', 'PAGE', 'CHECKOUT', '2025-01-01 00:00:00', '2025-12-31 23:59:59', true, 1, 0, 0, 'ALL_USERS', 'ALL', NULL),

-- Popup Banner
(7, 'Limited Time Offer', 'Don''t miss this special promotion', 'https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=800&h=400&fit=crop&auto=format', 'https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=400&h=600&fit=crop&auto=format', '/shop', 'PAGE', 'POPUP', '2025-01-01 00:00:00', '2025-12-31 23:59:59', true, 1, 0, 0, 'ALL_USERS', 'ALL', NULL);