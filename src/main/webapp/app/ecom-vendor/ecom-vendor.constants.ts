import { VENDOR_ROUTE_PREFIX } from 'app/config/ecom.constants';
import { IconProp } from '@fortawesome/fontawesome-svg-core';

export const ECOM_VENDOR_SIGNIN_ROUTES = {
  SIGN_IN: `${VENDOR_ROUTE_PREFIX}/signin`,
  SIGN_UP: `${VENDOR_ROUTE_PREFIX}/signup`,
  VENDOR_MANAGEMENT: `${VENDOR_ROUTE_PREFIX}/management`,
  DASHBOARD: `${VENDOR_ROUTE_PREFIX}/management/dashboard`,
  USER_MANAGEMENT: `${VENDOR_ROUTE_PREFIX}/usermanagement`,
  FORGOT_PASSWORD: `${VENDOR_ROUTE_PREFIX}/forgot-password`,
};

export const VENDOR_ORDERS_ROUTES = {
  ORDERS: `${VENDOR_ROUTE_PREFIX}/orders`,
};

export const ECOM_VENDOR_SIGNIN_FORM = {
  EMAIL: 'email',
  PASSWORD: 'password',
};

export const ECOM_VENDOR_SIGNIN_MESSAGES = {
  INVALID_EMAIL: 'Please enter a valid email address.',
  REQUIRED_EMAIL: 'Email is required.',
  REQUIRED_PASSWORD: 'Password is required.',
  LOGIN_FAILED: 'Login failed. Please check your credentials.',
};

export const ECOM_VENDOR_SIGNUP_ROUTES = {
  SIGN_IN: `${VENDOR_ROUTE_PREFIX}/signin`,
  SIGN_UP: `${VENDOR_ROUTE_PREFIX}/signup`,
  VENDOR_MANAGEMENT: `${VENDOR_ROUTE_PREFIX}/management`,
};

export const OTP_PURPOSES = {
  REGISTRATION: 'REGISTRATION',
};

export const LOCAL_STORAGE_KEYS = {
  OTP_ID: 'otpId',
};

export const MESSAGE_KEYS = {
  EMAIL: 'email',
  OTP: 'otp',
};

export const ECOM_VENDOR_SIGNUP_FORM = {
  EMAIL: 'email',
  PASSWORD: 'password',
  CONFIRM_PASSWORD: 'confirmPassword',
  FIRST_NAME: 'firstName',
  LAST_NAME: 'lastName',
  BUSINESS_NAME: 'businessName',
  PHONE: 'phone',
  OTP: 'otp',
};

export const ECOM_VENDOR_SIGNUP_MESSAGES = {
  INVALID_EMAIL: 'Please enter a valid email address.',
  REQUIRED_EMAIL: 'Email is required.',
  REQUIRED_PASSWORD: 'Password is required.',
  PASSWORD_MISMATCH: 'Passwords do not match.',
  REQUIRED_FIRST_NAME: 'First name is required.',
  REQUIRED_LAST_NAME: 'Last name is required.',
  REQUIRED_BUSINESS_NAME: 'Business name is required.',
  REQUIRED_PHONE: 'Phone number is required.',
  REQUIRED_OTP: 'OTP is required.',
  INVALID_OTP: 'Please enter a valid 6-digit OTP.',
  OTP_SENT_SUCCESS: 'OTP sent successfully.',
  OTP_SEND_FAIL: 'Failed to send OTP.',
  EMAIL_ALREADY_USED: 'Email Already In Use',
  EMAIL_CHECK_ERROR: 'Error checking email.',
  OTP_SESSION_EXPIRED: 'OTP session expired. Please resend OTP.',
  SIGNUP_FAILED: 'Sign up failed. Please try again.',
  SIGNUP_SUCCESS: 'Account created successfully. Please sign in.',
};

export const VENDOR_CATEGORY_ROUTES = {
  LIST: `${VENDOR_ROUTE_PREFIX}/management/category/list`,
  CREATE: `${VENDOR_ROUTE_PREFIX}/management/category/create`,
};
