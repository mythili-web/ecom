import { ECOMMERCE_ROUTES } from 'app/config/ecom.constants';

export const SIGN_UP_FORM = {
  FIRST_NAME: 'firstName',
  LAST_NAME: 'lastName',
  EMAIL: 'email',
  OTP: 'otp',
  PASSWORD: 'password',
  CONFIRM_PASSWORD: 'confirmPassword',
};

export const SIGN_UP_MESSAGES = {
  INVALID_EMAIL: 'Please enter a valid email address.',
  REQUIRED_EMAIL: 'Email is required.',
  REQUIRED_FIRST_NAME: 'First name is required.',
  REQUIRED_LAST_NAME: 'Last name is required.',
  REQUIRED_OTP: 'OTP is required.',
  INVALID_OTP: 'Please enter a valid 6-digit OTP.',
  REQUIRED_PASSWORD: 'Password is required.',
  REQUIRED_CONFIRM_PASSWORD: 'Confirm password is required.',
  PASSWORD_MISMATCH: 'Passwords do not match.',
  OTP_SENT_SUCCESS: 'OTP sent successfully.',
  OTP_SEND_FAIL: 'Failed to send OTP.',
  EMAIL_ALREADY_USED: 'Email Already In Use',
  EMAIL_CHECK_ERROR: 'Error checking email.',
  OTP_SESSION_EXPIRED: 'OTP session expired. Please resend OTP.',
};

export const SIGN_UP_ROUTES = {
  SIGN_UP: '/signup',
  SIGN_IN: ECOMMERCE_ROUTES.SIGNIN,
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
