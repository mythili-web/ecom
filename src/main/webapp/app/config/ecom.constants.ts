// E-commerce application constants
// Application Name
export const APP_NAME = 'ShettyMart';

// Company Information
export const COMPANY_INFO = {
  NAME: 'Your E-commerce Store',
  TAGLINE: 'Your one-stop shop for quality products at unbeatable prices.',
  PHONE: '+1-800-123-4567',
  EMAIL: 'info@yourecomstore.com',
  ADDRESS: '123 Commerce Street, Business District, City, State 12345',
  SUPPORT_HOURS: 'Mon-Fri 9AM-6PM EST',
};

// E-commerce Routes
export const ECOMMERCE_ROUTES = {
  HOME: '/',
  PRODUCTS: '/products',
  SHOP: '/shop',
  CATEGORIES: '/categories',
  CATEGORIES_MEN: '/categories/men',
  CATEGORIES_WOMEN: '/categories/women',
  CATEGORIES_ELECTRONICS: '/categories/electronics',
  CATEGORIES_HOME_GARDEN: '/categories/home-garden',
  CATEGORIES_SPORTS: '/categories/sports',
  CART: '/cart',
  VIEWCART: '/viewcart',
  CHECKOUT: '/checkout',
  ORDERS: '/orders',
  PROFILE: '/profile',
  USER_PROFILE: '/user/profile',
  USER_ORDERS: '/user/orders',
  USER_ADDRESSES: '/user/addresses',
  USER_SETTINGS: '/user/settings',
  WISHLIST: '/wishlist',
  CONTACT: '/contact',
  ABOUT: '/about',
  FAQ: '/faq',
  PRIVACY: '/privacy',
  TERMS: '/terms',
  SHIPPING: '/shipping',
  RETURNS: '/returns',
  SEARCH: '/search',
  DEALS: '/deals',
  NEW_ARRIVALS: '/new-arrivals',
  BEST_SELLERS: '/best-sellers',
  SALE: '/sale',
};

// Authentication Routes
export const AUTH_ROUTES = {};

// Social Media Links
export const SOCIAL_LINKS = {
  FACEBOOK: 'https://facebook.com/yourecomstore',
  TWITTER: 'https://twitter.com/yourecomstore',
  INSTAGRAM: 'https://instagram.com/yourecomstore',
  LINKEDIN: 'https://linkedin.com/company/yourecomstore',
  YOUTUBE: 'https://youtube.com/yourecomstore',
  PINTEREST: 'https://pinterest.com/yourecomstore',
};

// Feature Flags for controlling application behavior
export const FEATURE_FLAGS = {
  ENABLE_WISHLIST: true,
  ENABLE_REVIEWS: true,
  ENABLE_RECOMMENDATIONS: true,
  ENABLE_LIVE_CHAT: false,
  ENABLE_SOCIAL_LOGIN: true,
  ENABLE_GUEST_CHECKOUT: true,
  ENABLE_MULTI_CURRENCY: false,
  ENABLE_MULTI_LANGUAGE: true,
  ENABLE_NEWSLETTER: true,
  ENABLE_LOYALTY_PROGRAM: false,
  USE_MICROSERVICES_PRODUCTS: false,
  USE_MICROSERVICES_CART: false,
  USE_MICROSERVICES_ORDERS: false,
  USE_MICROSERVICES_USERS: false,
  ENABLE_INVENTORY_TRACKING: true,
  ENABLE_PRODUCT_COMPARISON: true,
  ENABLE_ADVANCED_SEARCH: true,
  ENABLE_BULK_OPERATIONS: false,
};

// Product Categories
export const PRODUCT_CATEGORIES = {
  ELECTRONICS: 'electronics',
  CLOTHING: 'clothing',
  HOME_GARDEN: 'home-garden',
  SPORTS: 'sports',
  BOOKS: 'books',
  TOYS: 'toys',
  HEALTH_BEAUTY: 'health-beauty',
  AUTOMOTIVE: 'automotive',
  FOOD_BEVERAGES: 'food-beverages',
  OFFICE_SUPPLIES: 'office-supplies',
};

// Payment Methods
export const PAYMENT_METHODS = {
  CREDIT_CARD: 'credit-card',
  DEBIT_CARD: 'debit-card',
  PAYPAL: 'paypal',
  STRIPE: 'stripe',
  APPLE_PAY: 'apple-pay',
  GOOGLE_PAY: 'google-pay',
  BANK_TRANSFER: 'bank-transfer',
  CASH_ON_DELIVERY: 'cash-on-delivery',
};

// Shipping Options
export const SHIPPING_OPTIONS = {
  STANDARD: {
    id: 'standard',
    name: 'Standard Shipping',
    price: 5.99,
    days: '5-7 business days',
  },
  EXPRESS: {
    id: 'express',
    name: 'Express Shipping',
    price: 12.99,
    days: '2-3 business days',
  },
  OVERNIGHT: {
    id: 'overnight',
    name: 'Overnight Shipping',
    price: 24.99,
    days: '1 business day',
  },
  FREE: {
    id: 'free',
    name: 'Free Shipping',
    price: 0,
    days: '7-10 business days',
    minOrder: 50,
  },
};

// Order Status Constants
export const ORDER_STATUS = {
  PENDING: 'pending',
  CONFIRMED: 'confirmed',
  PROCESSING: 'processing',
  SHIPPED: 'shipped',
  DELIVERED: 'delivered',
  CANCELLED: 'cancelled',
  REFUNDED: 'refunded',
};

// UI Configuration
export const UI_CONFIG = {
  ITEMS_PER_PAGE: 12,
  MAX_SEARCH_RESULTS: 100,
  PAGINATION_SIZE: 5,
  CART_TIMEOUT_MINUTES: 30,
  SESSION_TIMEOUT_MINUTES: 60,
  MAX_WISHLIST_ITEMS: 50,
  MAX_CART_ITEMS: 99,
  CURRENCY_SYMBOL: '$',
  CURRENCY_CODE: 'USD',
  DATE_FORMAT: 'MM/dd/yyyy',
  TIME_FORMAT: 'hh:mm a',
  PLACEHOLDER_IMAGE: '/content/images/placeholder-product.png',
  TAX_RATE: 0.08,
  FREE_SHIPPING_THRESHOLD: 50,
};

// API Endpoints (if using microservices)
export const API_ENDPOINTS = {
  PRODUCTS: '/api/products',
  CART: '/api/user/cart',
  ORDERS: '/api/orders',
  USERS: '/api/users',
  REVIEWS: '/api/reviews',
  CATEGORIES: '/api/categories',
  SEARCH: '/api/search',
  WISHLIST: '/api/wishlist',
  PAYMENTS: '/api/payments',
  SHIPPING: '/api/shipping',
};
