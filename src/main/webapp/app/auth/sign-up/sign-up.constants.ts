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
};

export const SIGN_UP_ROUTES = {
  SIGN_UP: '/auth/sign-up',
  SIGN_IN: '/signin',
};
