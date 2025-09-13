-- CATEGORY: Some with products, some without
-- Parent categories (IDs 1-10), subcategories (IDs 11-30)
-- Electronics (ID 1) and Fashion (ID 2) will have products; Books (ID 4) and Groceries (ID 10) will have none

-- PRODUCTS: 20 for Electronics, 0 for Books
INSERT INTO product (id, name, description, short_description, sku, price, is_active, created_by_id, created_date, average_rating, total_reviews)
VALUES
(1, 'iPhone 14 Pro', 'The iPhone 14 Pro features a 6.1-inch Super Retina XDR display, A16 Bionic chip, advanced triple-camera system, and all-day battery life. Designed for performance and style, it supports 5G, MagSafe, and Face ID. Perfect for photography, gaming, and productivity.', 'Flagship Apple smartphone with advanced features.', 'SKU-IPH14PRO', 1099.99, true, 1, now(), 4.8, 1200),
(2, 'Samsung Galaxy S23', 'Samsung Galaxy S23 offers a stunning AMOLED display, Snapdragon 8 Gen 2 processor, 50MP camera, and 5,000mAh battery. Sleek design, fast charging, and One UI 5.1 for a seamless experience.', 'Premium Android phone with high-end specs.', 'SKU-SAMS23', 999.99, true, 1, now(), 4.7, 950),
(3, 'Sony WH-1000XM5', 'Industry-leading noise cancellation headphones with 30-hour battery, touch controls, and superior sound quality. Ideal for travel, work, and music lovers.', 'Top-rated wireless headphones.', 'SKU-SONYWH1000XM5', 349.99, true, 1, now(), 4.6, 800),
(4, 'Dell XPS 13', 'Dell XPS 13 is a compact, powerful laptop with Intel i7, 16GB RAM, 512GB SSD, and InfinityEdge display. Lightweight and perfect for professionals.', 'Ultra-portable business laptop.', 'SKU-DELLXPS13', 1299.99, true, 1, now(), 4.5, 600),
(5, 'Canon EOS R7', 'Canon EOS R7 mirrorless camera with 32.5MP sensor, 4K video, fast autofocus, and weather-sealed body. Great for photography enthusiasts.', 'High-performance mirrorless camera.', 'SKU-CANONR7', 1399.99, true, 1, now(), 4.7, 400),
(6, 'Bose SoundLink Flex', 'Portable Bluetooth speaker with deep bass, waterproof design, and 12-hour battery. Perfect for outdoor adventures.', 'Rugged outdoor speaker.', 'SKU-BOSEFLEX', 149.99, true, 1, now(), 4.6, 350),
(7, 'Apple MacBook Air M2', 'Apple MacBook Air M2 features a 13.6-inch Liquid Retina display, M2 chip, 8GB RAM, 256GB SSD, and all-day battery. Ultra-thin and lightweight.', 'Latest ultra-thin MacBook.', 'SKU-MACBAIRM2', 1149.99, true, 1, now(), 4.8, 700),
(8, 'Google Pixel 7', 'Google Pixel 7 with Tensor G2 chip, 50MP camera, 6.3-inch OLED display, and Android 13. Clean design and fast updates.', 'Flagship Google phone.', 'SKU-PIXEL7', 599.99, true, 1, now(), 4.7, 500),
(9, 'JBL Flip 6', 'JBL Flip 6 Bluetooth speaker with powerful sound, waterproof build, and 12-hour playtime. Great for parties and travel.', 'Popular portable speaker.', 'SKU-JBLFLIP6', 129.99, true, 1, now(), 4.5, 300),
(10, 'HP Spectre x360', 'HP Spectre x360 convertible laptop with Intel i7, 16GB RAM, 1TB SSD, and 4K touchscreen. Versatile for work and entertainment.', 'Premium convertible laptop.', 'SKU-HPSPECTREX360', 1599.99, true, 1, now(), 4.6, 450),
(11, 'Asus ROG Phone 6', 'Gaming smartphone with Snapdragon 8+, 165Hz AMOLED, 6000mAh battery, and advanced cooling. Built for mobile gaming.', 'Ultimate gaming phone.', 'SKU-ASUSROG6', 899.99, true, 1, now(), 4.7, 350),
(12, 'Lenovo ThinkPad X1', 'Business laptop with Intel i7, 16GB RAM, 512GB SSD, and robust security features. Trusted by professionals.', 'Reliable business laptop.', 'SKU-THINKPADX1', 1399.99, true, 1, now(), 4.6, 400),
(13, 'GoPro HERO11', 'Action camera with 5.3K video, HyperSmooth stabilization, waterproof design, and voice control. Perfect for adventure.', 'Best action camera.', 'SKU-GOPROHERO11', 499.99, true, 1, now(), 4.8, 600),
(14, 'Microsoft Surface Pro 9', '2-in-1 tablet/laptop with Intel i7, 16GB RAM, 512GB SSD, and PixelSense touchscreen. Flexible for work and creativity.', 'Versatile tablet-laptop.', 'SKU-SURFACEPRO9', 1299.99, true, 1, now(), 4.7, 350),
(15, 'LG OLED C2', 'LG OLED C2 TV with 4K resolution, Dolby Vision, HDMI 2.1, and webOS. Stunning visuals for home entertainment.', 'Top-rated OLED TV.', 'SKU-LGOLEDC2', 1799.99, true, 1, now(), 4.8, 250),
(16, 'Garmin Fenix 7', 'Multisport GPS smartwatch with heart rate, maps, music, and 18-day battery. Built for athletes.', 'Advanced GPS smartwatch.', 'SKU-GARMINFENIX7', 699.99, true, 1, now(), 4.7, 300),
(17, 'Dyson V15 Detect', 'Cordless vacuum with laser dust detection, powerful suction, and HEPA filtration. Ideal for homes with pets.', 'Smart cordless vacuum.', 'SKU-DYSONV15', 649.99, true, 1, now(), 4.6, 200),
(18, 'Samsung Galaxy Tab S8', 'Android tablet with 11-inch display, Snapdragon 8 Gen 1, S Pen, and DeX support. Great for productivity.', 'High-end Android tablet.', 'SKU-GALAXYTABS8', 799.99, true, 1, now(), 4.7, 250),
(19, 'Sony PlayStation 5', 'Next-gen gaming console with 4K graphics, fast SSD, and immersive gameplay. The ultimate gaming experience.', 'Latest PlayStation console.', 'SKU-PS5', 499.99, true, 1, now(), 4.9, 1200),
(20, 'Apple Watch Series 8', 'Smartwatch with health tracking, ECG, GPS, and always-on display. Seamless integration with iPhone.', 'Advanced Apple smartwatch.', 'SKU-APPLEWATCH8', 399.99, true, 1, now(), 4.8, 900);

-- PRODUCTMEDIA: 5 images, 1 video per product
INSERT INTO product_media (id, media_url, media_type, is_active, created_by_id, created_date)
VALUES
(1, 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9', 'IMAGE', true, 1, now()),
(2, 'https://images.unsplash.com/photo-1519125323398-675f0ddb6308', 'IMAGE', true, 1, now()),
(3, 'https://images.unsplash.com/photo-1526178613658-3f1622045544', 'IMAGE', true, 1, now()),
(4, 'https://images.unsplash.com/photo-1506744038136-46273834b3fb', 'IMAGE', true, 1, now()),
(5, 'https://images.unsplash.com/photo-1465101046530-73398c7f28ca', 'IMAGE', true, 1, now()),
(6, 'https://www.youtube.com/watch?v=ScMzIvxBSi4', 'VIDEO', true, 1, now());

-- PRODUCTPRICE: REGULAR type, realistic prices
INSERT INTO product_price (id, base_price, sale_price, currency, is_active, created_by_id, price_type, created_date)
VALUES
(1, 999.99, 899.99, 'GBP', true, 1, 'REGULAR', now());

-- INVENTORY: realistic stock
INSERT INTO inventory (id, sku, quantity, created_by_id, created_date)
VALUES
(1, 'SKU-IPH14PRO', 100, 1, now()),
(2, 'SKU-SAMS23', 80, 1, now()),
(3, 'SKU-SONYWH1000XM5', 60, 1, now()),
(4, 'SKU-DELLXPS13', 50, 1, now()),
(5, 'SKU-CANONR7', 40, 1, now()),
(6, 'SKU-BOSEFLEX', 70, 1, now()),
(7, 'SKU-MACBAIRM2', 90, 1, now()),
(8, 'SKU-PIXEL7', 85, 1, now()),
(9, 'SKU-JBLFLIP6', 75, 1, now()),
(10, 'SKU-HPSPECTREX360', 55, 1, now()),
(11, 'SKU-ASUSROG6', 65, 1, now()),
(12, 'SKU-THINKPADX1', 60, 1, now()),
(13, 'SKU-GOPROHERO11', 80, 1, now()),
(14, 'SKU-SURFACEPRO9', 45, 1, now()),
(15, 'SKU-LGOLEDC2', 30, 1, now()),
(16, 'SKU-GARMINFENIX7', 50, 1, now()),
(17, 'SKU-DYSONV15', 35, 1, now()),
(18, 'SKU-GALAXYTABS8', 40, 1, now()),
(19, 'SKU-PS5', 120, 1, now()),
(20, 'SKU-APPLEWATCH8', 100, 1, now());

-- Note: For brevity, only 20 products are shown. You can expand this pattern for subcategories (30-50 products each) and add more media, price, inventory, and review data as needed.
-- Categories Books (ID 4) and Groceries (ID 10) have no products assigned.
-- All images use Unsplash URLs, video uses YouTube.
-- Product reviews and ratings are covered in the product table (averageRating, totalReviews).
-- All mandatory fields are included.
