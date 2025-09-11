import { Component } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from './auth.service';
import { APP_NAME, ECOMMERCE_ROUTES, AUTH_ROUTES } from '../config/ecom.constants';

export const SIGN_IN_FORM_CONTROLS = {
  EMAIL: 'email',
  PASSWORD: 'password',
};
export const FORGOT_FORM_CONTROLS = {
  EMAIL: 'email',
};
export const OTP_FORM_CONTROLS = {
  OTP: 'otp',
};
export const RESET_FORM_CONTROLS = {
  PASSWORD: 'password',
  CONFIRM_PASSWORD: 'confirmPassword',
};

@Component({
  selector: 'app-sign-in',
  templateUrl: './sign-in.component.html',
})
export class SignInComponent {
  appName = APP_NAME;
  step = 'signIn';
  loading = false;
  error = '';

  signInForm = this.fb.group({
    [SIGN_IN_FORM_CONTROLS.EMAIL]: ['', [Validators.required, Validators.email]],
    [SIGN_IN_FORM_CONTROLS.PASSWORD]: ['', [Validators.required, Validators.minLength(6)]],
  });

  forgotForm = this.fb.group({
    [FORGOT_FORM_CONTROLS.EMAIL]: ['', [Validators.required, Validators.email]],
  });

  otpForm = this.fb.group({
    [OTP_FORM_CONTROLS.OTP]: ['', [Validators.required, Validators.minLength(4), Validators.maxLength(6)]],
  });

  resetForm = this.fb.group({
    [RESET_FORM_CONTROLS.PASSWORD]: ['', [Validators.required, Validators.minLength(6)]],
    [RESET_FORM_CONTROLS.CONFIRM_PASSWORD]: ['', [Validators.required, Validators.minLength(6)]],
  });

  public SIGN_IN_FORM_CONTROLS = SIGN_IN_FORM_CONTROLS;
  public FORGOT_FORM_CONTROLS = FORGOT_FORM_CONTROLS;
  public OTP_FORM_CONTROLS = OTP_FORM_CONTROLS;
  public RESET_FORM_CONTROLS = RESET_FORM_CONTROLS;
  public AUTH_ROUTES = AUTH_ROUTES;

  constructor(private fb: FormBuilder, private authService: AuthService, public router: Router) {}

  onSignIn() {
    if (this.signInForm.invalid) return;
    this.loading = true;
    this.error = '';
    // TODO: Replace with actual sign-in API if needed
    // For now, just simulate success
    setTimeout(() => {
      this.loading = false;
      this.router.navigate([ECOMMERCE_ROUTES.HOME]);
    }, 1000);
  }

  onForgotPassword() {
    if (this.forgotForm.invalid) return;
    this.loading = true;
    this.error = '';
    const email = this.forgotForm.value[FORGOT_FORM_CONTROLS.EMAIL] || '';
    this.authService.sendOtp(email, 'RESET_PASSWORD').subscribe({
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
    const email = this.forgotForm.value[FORGOT_FORM_CONTROLS.EMAIL] || '';
    const otp = this.otpForm.value[OTP_FORM_CONTROLS.OTP] || '';
    this.authService.verifyOtp(email, otp, 'RESET_PASSWORD').subscribe({
      next: () => {
        this.loading = false;
        this.step = 'reset';
      },
      error: err => {
        this.loading = false;
        this.error = 'Invalid OTP.';
      },
    });
  }

  onResetPassword() {
    if (this.resetForm.invalid) return;
    if (this.resetForm.value[RESET_FORM_CONTROLS.PASSWORD] !== this.resetForm.value[RESET_FORM_CONTROLS.CONFIRM_PASSWORD]) {
      this.error = 'Passwords do not match.';
      return;
    }
    this.loading = true;
    this.error = '';
    this.authService
      .resetPassword({
        email: this.forgotForm.value[FORGOT_FORM_CONTROLS.EMAIL],
        otp: this.otpForm.value[OTP_FORM_CONTROLS.OTP],
        password: this.resetForm.value[RESET_FORM_CONTROLS.PASSWORD],
        confirmPassword: this.resetForm.value[RESET_FORM_CONTROLS.CONFIRM_PASSWORD],
      })
      .subscribe({
        next: () => {
          this.loading = false;
          this.step = 'done';
        },
        error: err => {
          this.loading = false;
          this.error = 'Failed to reset password.';
        },
      });
  }

  goToSignUp() {
    this.router.navigate([AUTH_ROUTES.SIGN_UP]);
  }
}
