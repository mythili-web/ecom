import { ECOMMERCE_ROUTES } from 'app/config/ecom.constants';

export const SIGNIN_ROUTES = {
  LOGIN: ECOMMERCE_ROUTES.SIGNIN,
  FORGOT_PASSWORD: '/forgot-password',
  CREATE_ACCOUNT: '/register',
};

export const SIGNIN_FORM = {
  EMAIL: 'email',
  PASSWORD: 'password',
};

export const SIGNIN_MESSAGES = {
  INVALID_EMAIL: 'Please enter a valid email address.',
  REQUIRED_EMAIL: 'Email is required.',
  REQUIRED_PASSWORD: 'Password is required.',
  LOGIN_FAILED: 'Login failed. Please check your credentials.',
};
