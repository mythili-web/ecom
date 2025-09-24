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
  CHECKOUT_ADDRESS: '/checkout/address',
  CHECKOUT_PAYMENT: '/checkout/payment',
  ORDERS: '/orders',
  ORDER_CONFIRMATION: '/order-confirmation',
  PROFILE: '/profile',
  USER_PROFILE: '/user/profile',
  USER_ORDERS: '/user/orders',
  USER_ADDRESSES: '/user/addresses',
  USER_SETTINGS: '/user/settings',
  WISHLIST: '/user/wishlist',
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
  LOGIN: '/login',
  SIGNIN: '/signin',
  MYPROFILE: '/myprofile',
};

// Vendor Route Prefix
export const VENDOR_ROUTE_PREFIX = '/vendor';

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
  ERROR_MESSAGE_TIMEOUT_SECONDS: 7,
  MAX_WISHLIST_ITEMS: 50,
  MAX_CART_ITEMS: 99,
  CURRENCY_SYMBOL: '$',
  CURRENCY_CODE: 'USD',
  DATE_FORMAT: 'MM/dd/yyyy',
  TIME_FORMAT: 'hh:mm a',
  PLACEHOLDER_IMAGE: '/content/images/placeholder-product.png',
  TAX_RATE: 0,
  FREE_SHIPPING_THRESHOLD: 50,
};

// Checkout Configuration
export const CHECKOUT_CONFIG = {
  PAGE_TITLE: 'Checkout',
  ORDER_SUMMARY_TITLE: 'Order Summary',
  ORDER_TOTAL_TITLE: 'Order Total',
  SHIPPING_INFO_TITLE: 'Shipping Information',
  SHIPPING_INFO_TEXT: 'Free standard shipping on all orders. Express delivery available at checkout.',
  SECURITY_INFO_TITLE: 'Secure Checkout',
  SECURITY_INFO_TEXT: 'Your payment information is encrypted and secure. We use industry-standard SSL encryption.',
  PROCEED_TO_ADDRESS_TEXT: 'Proceed to Payment',
  BACK_TO_CART_TEXT: 'Back to Cart',
  CONTINUE_SHOPPING_TEXT: 'Continue Shopping',
  EMPTY_CART_TITLE: 'No items to checkout',
  EMPTY_CART_TEXT: 'Your cart is empty. Add some items before proceeding to checkout.',
  LOADING_TEXT: 'Preparing your checkout...',
  QUANTITY_LABEL: 'Quantity:',
  SUBTOTAL_LABEL: 'Subtotal',
  SHIPPING_LABEL: 'Shipping',
  TAX_LABEL: 'Tax',
  TOTAL_LABEL: 'Total',
  FREE_SHIPPING_TEXT: 'Free',
};

// Address Configuration
export const ADDRESS_CONFIG = {
  PAGE_TITLE: 'Shipping Address',
  FORM_TITLE: 'Shipping Information',
  SAVE_BUTTON_TEXT: 'Save',
  BACK_BUTTON_TEXT: 'Back',
  LOADING_TEXT: 'Saving address...',
  FIRST_NAME_LABEL: 'First Name',
  LAST_NAME_LABEL: 'Last Name',
  NAME_LABEL: 'Name',
  EMAIL_LABEL: 'Email Address',
  PHONE_LABEL: 'Phone Number',
  ADDRESS_LINE_1_LABEL: 'Address Line 1',
  ADDRESS_LINE_2_LABEL: 'Address Line 2 (Optional)',
  CITY_LABEL: 'City',
  STATE_LABEL: 'State',
  ZIP_CODE_LABEL: 'ZIP Code',
  COUNTRY_LABEL: 'Country',
  ADDRESS_TYPE_LABEL: 'Address Type',
  DEFAULT_ADDRESS_LABEL: 'Set as default address',
  REQUIRED_FIELD_TEXT: 'This field is required',
  INVALID_EMAIL_TEXT: 'Please enter a valid email address',
  INVALID_PHONE_TEXT: 'Please enter a valid phone number',
  INVALID_ZIP_TEXT: 'Please enter a valid ZIP code',
};

// Order Confirmation Configuration
export const ORDER_CONFIRMATION_CONFIG = {
  TITLE: 'Order Confirmed!',
  SUBTITLE: 'Thank you for your purchase. Your order has been successfully placed.',
  ORDER_DETAILS_TITLE: 'Order Details',
  ORDER_NUMBER_LABEL: 'Order Number',
  ORDER_DATE_LABEL: 'Order Date',
  ESTIMATED_DELIVERY_LABEL: 'Estimated Delivery',
  NEXT_STEPS_TITLE: 'What would you like to do next?',
  GO_TO_ORDERS_BUTTON: 'Go to My Orders',
  CONTINUE_SHOPPING_BUTTON: 'Continue Shopping',
  ADDITIONAL_INFO_TITLE: "What's Next?",
  ADDITIONAL_INFO_ITEMS: [
    'You will receive an email confirmation shortly',
    'Track your order status in "My Orders"',
    'Contact customer support if you have any questions',
  ],
  DELIVERY_DAYS: 3,
  ORDER_PREFIX: 'ORD-',
};

// Payment Configuration
export const PAYMENT_CONFIG = {
  PAGE_TITLE: 'Secure Payment',
  PAYMENT_METHOD_TITLE: 'Payment Information',
  CARD_NUMBER_LABEL: 'Card Number',
  EXPIRY_DATE_LABEL: 'Expiry Date (MM/YY)',
  CVV_LABEL: 'CVV',
  CARDHOLDER_NAME_LABEL: 'Cardholder Name',
  SAVE_CARD_LABEL: 'Save this card for future purchases',
  PAY_NOW_TEXT: 'Pay Now',
  BACK_BUTTON_TEXT: 'Back to Address',
  PROCESSING_TEXT: 'Processing Payment...',
  DELIVERY_ADDRESS_TITLE: 'Delivery Address',
  ORDER_SUMMARY_TITLE: 'Order Summary',
  SUBTOTAL_LABEL: 'Subtotal',
  SHIPPING_LABEL: 'Shipping',
  TAX_LABEL: 'Tax',
  TOTAL_LABEL: 'Total',
  FREE_SHIPPING_TEXT: 'Free',
  INVALID_CARD_NUMBER: 'Please enter a valid card number',
  INVALID_EXPIRY_DATE: 'Please enter a valid expiry date (MM/YY)',
  INVALID_CVV: 'Please enter a valid CVV',
  INVALID_CARDHOLDER_NAME: 'Please enter the cardholder name',
};

// API Endpoints (if using microservices)
export const API_ENDPOINTS = {
  PRODUCTS: '/api/products',
  CART: '/api/user/cart',
  CHECKOUT: '/api/user/cart/checkout',
  ORDERS: '/api/orders',
  USERS: '/api/users',
  REVIEWS: '/api/reviews',
  CATEGORIES: '/api/categories',
  SEARCH: '/api/search',
  WISHLIST: '/api/wishlist',
  PAYMENTS: '/api/payments',
  SHIPPING: '/api/shipping',
};
