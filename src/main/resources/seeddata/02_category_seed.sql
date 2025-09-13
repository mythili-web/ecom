INSERT INTO category (id, name, description, slug, created_by_id, is_active, category_type, created_date, parent_id)
VALUES
(1, 'Electronics', 'Electronic devices and gadgets', 'electronics', 1, true, 'PRODUCT_CATEGORY', now(), NULL),
(2, 'Fashion', 'Clothing and accessories', 'fashion', 1, true, 'PRODUCT_CATEGORY', now(), NULL),
(3, 'Home & Kitchen', 'Home appliances and kitchenware', 'home-kitchen', 1, true, 'PRODUCT_CATEGORY', now(), NULL),
(4, 'Books', 'Books and literature', 'books', 1, true, 'PRODUCT_CATEGORY', now(), NULL),
(5, 'Sports', 'Sports equipment and accessories', 'sports', 1, true, 'PRODUCT_CATEGORY', now(), NULL),
(6, 'Beauty', 'Beauty and personal care', 'beauty', 1, true, 'PRODUCT_CATEGORY', now(), NULL),
(7, 'Toys', 'Toys and games', 'toys', 1, true, 'PRODUCT_CATEGORY', now(), NULL),
(8, 'Automotive', 'Automotive parts and accessories', 'automotive', 1, true, 'PRODUCT_CATEGORY', now(), NULL),
(9, 'Health', 'Health and wellness products', 'health', 1, true, 'PRODUCT_CATEGORY', now(), NULL),
(10, 'Groceries', 'Grocery and food items', 'groceries', 1, true, 'PRODUCT_CATEGORY', now(), NULL);

INSERT INTO category (id, name, description, slug, created_by_id, is_active, category_type, created_date, parent_id)
VALUES
(11, 'Mobile Phones', 'Smartphones and accessories', 'mobile-phones', 1, true, 'PRODUCT_CATEGORY', now(), 1),
(12, 'Laptops', 'Laptops and notebooks', 'laptops', 1, true, 'PRODUCT_CATEGORY', now(), 1),
(13, 'Cameras', 'Digital cameras and accessories', 'cameras', 1, true, 'PRODUCT_CATEGORY', now(), 1),
(14, 'Audio', 'Headphones and speakers', 'audio', 1, true, 'PRODUCT_CATEGORY', now(), 1);

INSERT INTO category (id, name, description, slug, created_by_id, is_active, category_type, created_date, parent_id)
VALUES
(15, 'Men Clothing', 'Men clothing and fashion', 'men-clothing', 1, true, 'PRODUCT_CATEGORY', now(), 2),
(16, 'Women Clothing', 'Women clothing and fashion', 'women-clothing', 1, true, 'PRODUCT_CATEGORY', now(), 2),
(17, 'Footwear', 'Shoes and sandals', 'footwear', 1, true, 'PRODUCT_CATEGORY', now(), 2),
(18, 'Accessories', 'Fashion accessories', 'fashion-accessories', 1, true, 'PRODUCT_CATEGORY', now(), 2);

INSERT INTO category (id, name, description, slug, created_by_id, is_active, category_type, created_date, parent_id)
VALUES
(19, 'Furniture', 'Home furniture', 'furniture', 1, true, 'PRODUCT_CATEGORY', now(), 3),
(20, 'Cookware', 'Kitchen cookware', 'cookware', 1, true, 'PRODUCT_CATEGORY', now(), 3),
(21, 'Decor', 'Home decor', 'decor', 1, true, 'PRODUCT_CATEGORY', now(), 3);

INSERT INTO category (id, name, description, slug, created_by_id, is_active, category_type, created_date, parent_id)
VALUES
(22, 'Fiction', 'Fiction books', 'fiction', 1, true, 'PRODUCT_CATEGORY', now(), 4),
(23, 'Non-Fiction', 'Non-fiction books', 'non-fiction', 1, true, 'PRODUCT_CATEGORY', now(), 4),
(24, 'Children', 'Children books', 'children-books', 1, true, 'PRODUCT_CATEGORY', now(), 4);

INSERT INTO category (id, name, description, slug, created_by_id, is_active, category_type, created_date, parent_id)
VALUES
(25, 'Fitness', 'Fitness equipment', 'fitness', 1, true, 'PRODUCT_CATEGORY', now(), 5),
(26, 'Outdoor', 'Outdoor sports', 'outdoor-sports', 1, true, 'PRODUCT_CATEGORY', now(), 5),
(27, 'Team Sports', 'Team sports equipment', 'team-sports', 1, true, 'PRODUCT_CATEGORY', now(), 5);

INSERT INTO category (id, name, description, slug, created_by_id, is_active, category_type, created_date, parent_id)
VALUES
(28, 'Skincare', 'Skincare products', 'skincare', 1, true, 'PRODUCT_CATEGORY', now(), 6),
(29, 'Haircare', 'Haircare products', 'haircare', 1, true, 'PRODUCT_CATEGORY', now(), 6),
(30, 'Makeup', 'Makeup products', 'makeup', 1, true, 'PRODUCT_CATEGORY', now(), 6);

INSERT INTO category (id, name, description, slug, created_by_id, is_active, category_type, created_date, parent_id)
VALUES
(31, 'Educational', 'Educational toys', 'educational-toys', 1, true, 'PRODUCT_CATEGORY', now(), 7),
(32, 'Action Figures', 'Action figures', 'action-figures', 1, true, 'PRODUCT_CATEGORY', now(), 7),
(33, 'Board Games', 'Board games', 'board-games', 1, true, 'PRODUCT_CATEGORY', now(), 7);

INSERT INTO category (id, name, description, slug, created_by_id, is_active, category_type, created_date, parent_id)
VALUES
(34, 'Car Accessories', 'Car accessories', 'car-accessories', 1, true, 'PRODUCT_CATEGORY', now(), 8),
(35, 'Motorbike Accessories', 'Motorbike accessories', 'motorbike-accessories', 1, true, 'PRODUCT_CATEGORY', now(), 8),
(36, 'Oils & Fluids', 'Oils and fluids', 'oils-fluids', 1, true, 'PRODUCT_CATEGORY', now(), 8);

INSERT INTO category (id, name, description, slug, created_by_id, is_active, category_type, created_date, parent_id)
VALUES
(37, 'Supplements', 'Health supplements', 'supplements', 1, true, 'PRODUCT_CATEGORY', now(), 9),
(38, 'Medical Devices', 'Medical devices', 'medical-devices', 1, true, 'PRODUCT_CATEGORY', now(), 9),
(39, 'Personal Care', 'Personal care health', 'personal-care-health', 1, true, 'PRODUCT_CATEGORY', now(), 9);

INSERT INTO category (id, name, description, slug, created_by_id, is_active, category_type, created_date, parent_id)
VALUES
(40, 'Beverages', 'Beverages and drinks', 'beverages', 1, true, 'PRODUCT_CATEGORY', now(), 10),
(41, 'Snacks', 'Snacks and munchies', 'snacks', 1, true, 'PRODUCT_CATEGORY', now(), 10),
(42, 'Staples', 'Staple food items', 'staples', 1, true, 'PRODUCT_CATEGORY', now(), 10);

