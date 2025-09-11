import { Component } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { AuthService } from './auth.service';
import { APP_NAME, ECOMMERCE_ROUTES, AUTH_ROUTES } from '../config/ecom.constants';

export const SIGN_UP_FORM_CONTROLS = {
  FIRST_NAME: 'firstName',
  LAST_NAME: 'lastName',
  EMAIL: 'email',
};
export const OTP_FORM_CONTROLS = {
  OTP: 'otp',
};
export const PASSWORD_FORM_CONTROLS = {
  PASSWORD: 'password',
  CONFIRM_PASSWORD: 'confirmPassword',
};

@Component({
  selector: 'app-sign-up',
  templateUrl: './sign-up.component.html',
})
export class SignUpComponent {
  appName = APP_NAME;
  step = 'signUp';
  loading = false;
  error = '';

  signUpForm = this.fb.group({
    [SIGN_UP_FORM_CONTROLS.FIRST_NAME]: ['', [Validators.required]],
    [SIGN_UP_FORM_CONTROLS.LAST_NAME]: ['', [Validators.required]],
    [SIGN_UP_FORM_CONTROLS.EMAIL]: ['', [Validators.required, Validators.email]],
  });

  otpForm = this.fb.group({
    [OTP_FORM_CONTROLS.OTP]: ['', [Validators.required, Validators.minLength(4), Validators.maxLength(6)]],
  });

  passwordForm = this.fb.group({
    [PASSWORD_FORM_CONTROLS.PASSWORD]: ['', [Validators.required, Validators.minLength(6)]],
    [PASSWORD_FORM_CONTROLS.CONFIRM_PASSWORD]: ['', [Validators.required, Validators.minLength(6)]],
  });

  public SIGN_UP_FORM_CONTROLS = SIGN_UP_FORM_CONTROLS;
  public OTP_FORM_CONTROLS = OTP_FORM_CONTROLS;
  public PASSWORD_FORM_CONTROLS = PASSWORD_FORM_CONTROLS;
  public AUTH_ROUTES = AUTH_ROUTES;

  constructor(private fb: FormBuilder, private authService: AuthService, public router: Router) {}

  onSignUp() {
    if (this.signUpForm.invalid) return;
    this.loading = true;
    this.error = '';
    const email = this.signUpForm.value[SIGN_UP_FORM_CONTROLS.EMAIL] || '';
    this.authService.sendOtp(email, 'REGISTRATION').subscribe({
      next: () => {
        this.loading = false;
        this.step = 'otp';
      },
      error: err => {
        this.loading = false;
        this.error = 'Failed to send OTP.';
      },
    });
  }

  onVerifyOtp() {
    if (this.otpForm.invalid) return;
    this.loading = true;
    this.error = '';
    const email = this.signUpForm.value[SIGN_UP_FORM_CONTROLS.EMAIL] || '';
    const otp = this.otpForm.value[OTP_FORM_CONTROLS.OTP] || '';
    this.authService.verifyOtp(email, otp, 'REGISTRATION').subscribe({
      next: () => {
        this.loading = false;
        this.step = 'password';
      },
      error: err => {
        this.loading = false;
        this.error = 'Invalid OTP.';
      },
    });
  }

  onRegister() {
    if (this.passwordForm.invalid) return;
    if (this.passwordForm.value[PASSWORD_FORM_CONTROLS.PASSWORD] !== this.passwordForm.value[PASSWORD_FORM_CONTROLS.CONFIRM_PASSWORD]) {
      this.error = 'Passwords do not match.';
      return;
    }
    this.loading = true;
    this.error = '';
    this.authService
      .registerUser({
        firstName: this.signUpForm.value[SIGN_UP_FORM_CONTROLS.FIRST_NAME],
        lastName: this.signUpForm.value[SIGN_UP_FORM_CONTROLS.LAST_NAME],
        email: this.signUpForm.value[SIGN_UP_FORM_CONTROLS.EMAIL],
        otp: this.otpForm.value[OTP_FORM_CONTROLS.OTP],
        password: this.passwordForm.value[PASSWORD_FORM_CONTROLS.PASSWORD],
        confirmPassword: this.passwordForm.value[PASSWORD_FORM_CONTROLS.CONFIRM_PASSWORD],
      })
      .subscribe({
        next: () => {
          this.loading = false;
          this.step = 'done';
          setTimeout(() => {
            this.router.navigate([AUTH_ROUTES.SIGN_IN]);
          }, 1500);
        },
        error: err => {
          this.loading = false;
          this.error = 'Failed to register.';
        },
      });
  }
}
