-- Seed data for category table
-- Parent categories
INSERT INTO category (id, name, description, slug, is_active, category_type, created_date, parent)
VALUES
(1, 'Electronics', 'Electronic devices and gadgets', 'electronics', true, 'PRODUCT_CATEGORY', now(), NULL),
(2, 'Fashion', 'Clothing and accessories', 'fashion', true, 'PRODUCT_CATEGORY', now(), NULL),
(3, 'Home & Kitchen', 'Home appliances and kitchenware', 'home-kitchen', true, 'PRODUCT_CATEGORY', now(), NULL),
(4, 'Books', 'Books and literature', 'books', true, 'PRODUCT_CATEGORY', now(), NULL),
(5, 'Sports', 'Sports equipment and accessories', 'sports', true, 'PRODUCT_CATEGORY', now(), NULL),
(6, 'Beauty', 'Beauty and personal care', 'beauty', true, 'PRODUCT_CATEGORY', now(), NULL),
(7, 'Toys', 'Toys and games', 'toys', true, 'PRODUCT_CATEGORY', now(), NULL),
(8, 'Automotive', 'Automotive parts and accessories', 'automotive', true, 'PRODUCT_CATEGORY', now(), NULL),
(9, 'Health', 'Health and wellness products', 'health', true, 'PRODUCT_CATEGORY', now(), NULL),
(10, 'Groceries', 'Grocery and food items', 'groceries', true, 'PRODUCT_CATEGORY', now(), NULL);

-- Subcategories for each parent
-- Electronics
INSERT INTO category (id, name, description, slug, is_active, category_type, created_date, parent)
VALUES
(11, 'Mobile Phones', 'Smartphones and accessories', 'mobile-phones', true, 'PRODUCT_CATEGORY', now(), 1),
(12, 'Laptops', 'Laptops and notebooks', 'laptops', true, 'PRODUCT_CATEGORY', now(), 1),
(13, 'Cameras', 'Digital cameras and accessories', 'cameras', true, 'PRODUCT_CATEGORY', now(), 1),
(14, 'Audio', 'Headphones and speakers', 'audio', true, 'PRODUCT_CATEGORY', now(), 1);

-- Fashion
INSERT INTO category (id, name, description, slug, is_active, category_type, created_date, parent)
VALUES
(15, 'Men Clothing', 'Men clothing and fashion', 'men-clothing', true, 'PRODUCT_CATEGORY', now(), 2),
(16, 'Women Clothing', 'Women clothing and fashion', 'women-clothing', true, 'PRODUCT_CATEGORY', now(), 2),
(17, 'Footwear', 'Shoes and sandals', 'footwear', true, 'PRODUCT_CATEGORY', now(), 2),
(18, 'Accessories', 'Fashion accessories', 'fashion-accessories', true, 'PRODUCT_CATEGORY', now(), 2);

-- Home & Kitchen
INSERT INTO category (id, name, description, slug, is_active, category_type, created_date, parent)
VALUES
(19, 'Furniture', 'Home furniture', 'furniture', true, 'PRODUCT_CATEGORY', now(), 3),
(20, 'Cookware', 'Kitchen cookware', 'cookware', true, 'PRODUCT_CATEGORY', now(), 3),
(21, 'Decor', 'Home decor', 'decor', true, 'PRODUCT_CATEGORY', now(), 3);

-- Books
INSERT INTO category (id, name, description, slug, is_active, category_type, created_date, parent)
VALUES
(22, 'Fiction', 'Fiction books', 'fiction', true, 'PRODUCT_CATEGORY', now(), 4),
(23, 'Non-Fiction', 'Non-fiction books', 'non-fiction', true, 'PRODUCT_CATEGORY', now(), 4),
(24, 'Children', 'Children books', 'children-books', true, 'PRODUCT_CATEGORY', now(), 4);

-- Sports
INSERT INTO category (id, name, description, slug, is_active, category_type, created_date, parent)
VALUES
(25, 'Fitness', 'Fitness equipment', 'fitness', true, 'PRODUCT_CATEGORY', now(), 5),
(26, 'Outdoor', 'Outdoor sports', 'outdoor-sports', true, 'PRODUCT_CATEGORY', now(), 5),
(27, 'Team Sports', 'Team sports equipment', 'team-sports', true, 'PRODUCT_CATEGORY', now(), 5);

-- Beauty
INSERT INTO category (id, name, description, slug, is_active, category_type, created_date, parent)
VALUES
(28, 'Skincare', 'Skincare products', 'skincare', true, 'PRODUCT_CATEGORY', now(), 6),
(29, 'Haircare', 'Haircare products', 'haircare', true, 'PRODUCT_CATEGORY', now(), 6),
(30, 'Makeup', 'Makeup products', 'makeup', true, 'PRODUCT_CATEGORY', now(), 6);

-- Toys
INSERT INTO category (id, name, description, slug, is_active, category_type, created_date, parent)
VALUES
(31, 'Educational', 'Educational toys', 'educational-toys', true, 'PRODUCT_CATEGORY', now(), 7),
(32, 'Action Figures', 'Action figures', 'action-figures', true, 'PRODUCT_CATEGORY', now(), 7),
(33, 'Board Games', 'Board games', 'board-games', true, 'PRODUCT_CATEGORY', now(), 7);

-- Automotive
INSERT INTO category (id, name, description, slug, is_active, category_type, created_date, parent)
VALUES
(34, 'Car Accessories', 'Car accessories', 'car-accessories', true, 'PRODUCT_CATEGORY', now(), 8),
(35, 'Motorbike Accessories', 'Motorbike accessories', 'motorbike-accessories', true, 'PRODUCT_CATEGORY', now(), 8),
(36, 'Oils & Fluids', 'Oils and fluids', 'oils-fluids', true, 'PRODUCT_CATEGORY', now(), 8);

-- Health
INSERT INTO category (id, name, description, slug, is_active, category_type, created_date, parent)
VALUES
(37, 'Supplements', 'Health supplements', 'supplements', true, 'PRODUCT_CATEGORY', now(), 9),
(38, 'Medical Devices', 'Medical devices', 'medical-devices', true, 'PRODUCT_CATEGORY', now(), 9),
(39, 'Personal Care', 'Personal care health', 'personal-care-health', true, 'PRODUCT_CATEGORY', now(), 9);

-- Groceries
INSERT INTO category (id, name, description, slug, is_active, category_type, created_date, parent)
VALUES
(40, 'Beverages', 'Beverages and drinks', 'beverages', true, 'PRODUCT_CATEGORY', now(), 10),
(41, 'Snacks', 'Snacks and munchies', 'snacks', true, 'PRODUCT_CATEGORY', now(), 10),
(42, 'Staples', 'Staple food items', 'staples', true, 'PRODUCT_CATEGORY', now(), 10);

