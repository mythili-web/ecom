import { ECOMMERCE_ROUTES } from 'app/config/ecom.constants';

export const PDP_CONSTANTS = {
  API_URL: '/api/product/details',
  // Use server-side user cart endpoints
  CART_API_URL: '/api/user/cart/items',
  CART_CREATE_API_URL: '/api/user/cart',
  CART_ITEMS_API_URL: '/api/user/cart/items',
  CART_UPDATE_API_URL: '/api/user/cart/items',
  CART_DELETE_API_URL: '/api/user/cart/items',
  CART_SUMMARY_API_URL: '/api/user/cart',
  CART_CLEAR_API_URL: '/api/user/cart',
  LOCAL_STORAGE_COUNTRY_ID: 'selectedCountryId',
  SESSION_STORAGE_COUNTRY_ID: 'selectedCountryId',
  COOKIE_COUNTRY_ID: 'selectedCountryId',
  DEFAULT_COUNTRY_ID: 1, // Default country ID (e.g., United States)
  LOCAL_STORAGE_GUEST_CART: 'guestCart',
  ROUTE_PRODUCT: '/product',
  ROUTE_CART: '/cart',
  ROUTE_LOGIN: ECOMMERCE_ROUTES.LOGIN,

  // UI Constants
  THUMBNAIL_HEIGHT: 400,
  THUMBNAIL_WIDTH: 60,
  MAIN_IMAGE_SIZE: 400,
  THUMBNAIL_VISIBLE_COUNT: 5,
  STAR_COUNT: 5,

  // Colors
  PRIMARY_COLOR: '#007bff',
  SUCCESS_COLOR: '#28a745',
  WARNING_COLOR: '#ffc107',
  DANGER_COLOR: '#dc3545',
  LIGHT_GRAY: '#eee',
  DARK_GRAY: '#888',
  GREEN_COLOR: '#34a853',
  WHITE_COLOR: '#fff',
  BLACK_COLOR: '#000',

  // Status codes
  SUCCESS_STATUS_CODE: 200,
  DEFAULT_QUANTITY: 1,
};
