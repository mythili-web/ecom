import { ECOMMERCE_ROUTES } from 'app/config/ecom.constants';
import { VENDOR_ROUTE_PREFIX } from 'app/config/ecom.constants';

export const FORGOT_PASSWORD_ROUTES = {
  FORGOT_PASSWORD: '/forgot-password',
  SIGNIN: ECOMMERCE_ROUTES.SIGNIN,
  VENDOR_SIGNIN: `${VENDOR_ROUTE_PREFIX}/signin`,
  VENDOR_SIGNUP: `${VENDOR_ROUTE_PREFIX}/signup`,
};

export const FORGOT_PASSWORD_FORM = {
  EMAIL: 'email',
  OTP: 'otp',
  PASSWORD: 'password',
  CONFIRM_PASSWORD: 'confirmPassword',
};

export const FORGOT_PASSWORD_STEPS = {
  EMAIL_INPUT: 'email',
  OTP_INPUT: 'otp',
  PASSWORD_RESET: 'password',
  SUCCESS: 'success',
};

export const FORGOT_PASSWORD_MESSAGES = {
  REQUIRED_EMAIL: 'Email is required.',
  INVALID_EMAIL: 'Please enter a valid email address.',
  EMAIL_NOT_REGISTERED: 'Email ID not registered. Please create account.',
  OTP_SENT_SUCCESS: 'OTP sent successfully to your email.',
  REQUIRED_OTP: 'OTP is required.',
  INVALID_OTP: 'Please enter a valid 6-digit OTP.',
  OTP_VERIFIED_SUCCESS: 'OTP verified successfully.',
  REQUIRED_PASSWORD: 'Password is required.',
  PASSWORD_MIN_LENGTH: 'Password must be at least 8 characters long.',
  REQUIRED_CONFIRM_PASSWORD: 'Confirm password is required.',
  PASSWORD_MISMATCH: 'Passwords do not match.',
  PASSWORD_RESET_SUCCESS: 'Password reset successfully.',
  SOMETHING_WENT_WRONG: 'Something went wrong. Please try again.',
  LOADING_CHECK_EMAIL: 'Checking email...',
  LOADING_SEND_OTP: 'Sending OTP...',
  LOADING_VERIFY_OTP: 'Verifying OTP...',
  LOADING_RESET_PASSWORD: 'Resetting password...',
};

export const FORGOT_PASSWORD_API_ENDPOINTS = {
  CHECK_EMAIL: '/api/auth/check-email',
  SEND_OTP: '/api/send-otp-to-email',
  VERIFY_OTP: '/api/verify-email-otp',
  RESET_PASSWORD: '/api/auth/reset-password',
};

export const FORGOT_PASSWORD_STORAGE_KEYS = {
  OTP_ID: 'forgot_password_otp_id',
  EMAIL: 'forgot_password_email',
  STEP: 'forgot_password_step',
};

export const FORGOT_PASSWORD_UI = {
  MESSAGE_TIMEOUT: 7000, // 7 seconds in milliseconds
};

export const OTP_PURPOSE = {
  PASSWORD_RESET: 'PASSWORD_RESET',
};
