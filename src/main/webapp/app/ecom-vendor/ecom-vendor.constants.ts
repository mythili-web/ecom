export const ECOM_VENDOR_SIGNIN_ROUTES = {
  SIGN_IN: '/vendor/signin',
  SIGN_UP: '/vendor/signup',
  VENDOR_MANAGEMENT: '/vendor/management',
  FORGOT_PASSWORD: '/vendor/forgot-password',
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
  SIGN_IN: '/vendor/signin',
  SIGN_UP: '/vendor/signup',
  VENDOR_MANAGEMENT: '/vendor/management',
};

export const ECOM_VENDOR_SIGNUP_FORM = {
  EMAIL: 'email',
  PASSWORD: 'password',
  CONFIRM_PASSWORD: 'confirmPassword',
  FIRST_NAME: 'firstName',
  LAST_NAME: 'lastName',
  BUSINESS_NAME: 'businessName',
};

export const ECOM_VENDOR_SIGNUP_MESSAGES = {
  INVALID_EMAIL: 'Please enter a valid email address.',
  REQUIRED_EMAIL: 'Email is required.',
  REQUIRED_PASSWORD: 'Password is required.',
  PASSWORD_MISMATCH: 'Passwords do not match.',
  REQUIRED_FIRST_NAME: 'First name is required.',
  REQUIRED_LAST_NAME: 'Last name is required.',
  REQUIRED_BUSINESS_NAME: 'Business name is required.',
  SIGNUP_FAILED: 'Sign up failed. Please try again.',
  SIGNUP_SUCCESS: 'Account created successfully. Please sign in.',
};
