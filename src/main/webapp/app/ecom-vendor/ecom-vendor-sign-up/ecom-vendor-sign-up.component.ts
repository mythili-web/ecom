import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from 'app/auth/auth.service';
import {
  ECOM_VENDOR_SIGNUP_FORM,
  ECOM_VENDOR_SIGNUP_MESSAGES,
  ECOM_VENDOR_SIGNUP_ROUTES,
  OTP_PURPOSES,
  LOCAL_STORAGE_KEYS,
  MESSAGE_KEYS,
} from '../ecom-vendor.constants';

@Component({
  selector: 'app-ecom-vendor-sign-up',
  templateUrl: './ecom-vendor-sign-up.component.html',
  styleUrls: ['./ecom-vendor-sign-up.component.scss'],
})
export class EcomVendorSignUpComponent implements OnInit {
  signupForm: FormGroup;
  errorMessage = '';
  successMessage = '';
  loading = false;
  sendOtpBtnDisabled = false;
  otpSent = false;
  otpId: number | null = null;
  otpVerified = false;
  errorMessages: { [key: string]: string } = {};
  successMessages: { [key: string]: string } = {};
  emailCheckInProgress = false;
  emailAvailable: boolean | null = null;
  otpFieldsFrozen = false;
  showChangeEmailBtn = false;
  emailMsgTimeout: any = null;
  otpMsgTimeout: any = null;
  ECOM_VENDOR_SIGNUP_ROUTES = ECOM_VENDOR_SIGNUP_ROUTES;
  ECOM_VENDOR_SIGNUP_MESSAGES = ECOM_VENDOR_SIGNUP_MESSAGES;

  constructor(private fb: FormBuilder, private router: Router, private authService: AuthService) {
    this.signupForm = this.fb.group(
      {
        [ECOM_VENDOR_SIGNUP_FORM.FIRST_NAME]: ['', [Validators.required]],
        [ECOM_VENDOR_SIGNUP_FORM.LAST_NAME]: ['', [Validators.required]],
        [ECOM_VENDOR_SIGNUP_FORM.BUSINESS_NAME]: ['', [Validators.required]],
        [ECOM_VENDOR_SIGNUP_FORM.PHONE]: ['', [Validators.required]],
        [ECOM_VENDOR_SIGNUP_FORM.EMAIL]: ['', [Validators.required, Validators.email]],
        [ECOM_VENDOR_SIGNUP_FORM.OTP]: ['', [Validators.required, Validators.pattern(/^\d{6}$/)]],
        [ECOM_VENDOR_SIGNUP_FORM.PASSWORD]: ['', [Validators.required, Validators.minLength(8)]],
        [ECOM_VENDOR_SIGNUP_FORM.CONFIRM_PASSWORD]: ['', [Validators.required]],
      },
      { validators: this.passwordMatchValidator }
    );
    // Listen for email field changes and check email existence
    this.signupForm.get(ECOM_VENDOR_SIGNUP_FORM.EMAIL)?.valueChanges.subscribe(value => {
      if (this.signupForm.get(ECOM_VENDOR_SIGNUP_FORM.EMAIL)?.valid) {
        this.checkEmailExists(value);
      } else {
        this.emailAvailable = null;
        this.errorMessages[MESSAGE_KEYS.EMAIL] = '';
      }
    });
  }

  ngOnInit(): void {
    // Vendor registration logic can be added here
  }

  checkEmailExists(email: string) {
    this.emailCheckInProgress = true;
    this.authService.checkEmailExists(email).subscribe(
      res => {
        this.emailCheckInProgress = false;
        if (res.output === false) {
          this.emailAvailable = true;
          this.errorMessages[MESSAGE_KEYS.EMAIL] = '';
        } else {
          this.emailAvailable = false;
          this.errorMessages[MESSAGE_KEYS.EMAIL] = ECOM_VENDOR_SIGNUP_MESSAGES.EMAIL_ALREADY_USED;
        }
      },
      (err: any) => {
        this.emailCheckInProgress = false;
        this.emailAvailable = null;
        this.errorMessages[MESSAGE_KEYS.EMAIL] = ECOM_VENDOR_SIGNUP_MESSAGES.EMAIL_CHECK_ERROR;
      }
    );
  }

  sendOtp() {
    if (this.signupForm.get(ECOM_VENDOR_SIGNUP_FORM.EMAIL)!.valid && this.emailAvailable === true) {
      this.sendOtpBtnDisabled = true;
      const email = this.signupForm.get(ECOM_VENDOR_SIGNUP_FORM.EMAIL)!.value;
      this.authService.sendOtpToEmail(email, OTP_PURPOSES.REGISTRATION).subscribe(
        (res: any) => {
          if (res && res.output && res.output.id != null) {
            this.otpId = res.output.id;
            localStorage.setItem(LOCAL_STORAGE_KEYS.OTP_ID, String(res.output.id));
            this.otpSent = true;
            this.successMessages[ECOM_VENDOR_SIGNUP_FORM.EMAIL] = ECOM_VENDOR_SIGNUP_MESSAGES.OTP_SENT_SUCCESS;
            this.errorMessages[ECOM_VENDOR_SIGNUP_FORM.EMAIL] = '';
          } else {
            this.errorMessages[ECOM_VENDOR_SIGNUP_FORM.EMAIL] = ECOM_VENDOR_SIGNUP_MESSAGES.OTP_SEND_FAIL;
            this.successMessages[ECOM_VENDOR_SIGNUP_FORM.EMAIL] = '';
            this.sendOtpBtnDisabled = false;
          }
          if (this.emailMsgTimeout) {
            clearTimeout(this.emailMsgTimeout);
          }
          this.emailMsgTimeout = setTimeout(() => {
            this.successMessages[MESSAGE_KEYS.EMAIL] = '';
            this.errorMessages[MESSAGE_KEYS.EMAIL] = '';
          }, 7000);
        },
        (err: any) => {
          this.errorMessages[ECOM_VENDOR_SIGNUP_FORM.EMAIL] = ECOM_VENDOR_SIGNUP_MESSAGES.OTP_SEND_FAIL;
          this.successMessages[ECOM_VENDOR_SIGNUP_FORM.EMAIL] = '';
          this.sendOtpBtnDisabled = false;
          if (this.emailMsgTimeout) {
            clearTimeout(this.emailMsgTimeout);
          }
          this.emailMsgTimeout = setTimeout(() => {
            this.errorMessages[MESSAGE_KEYS.EMAIL] = '';
            this.successMessages[MESSAGE_KEYS.EMAIL] = '';
          }, 7000);
        }
      );
    } else if (this.emailAvailable === false) {
      this.errorMessages[MESSAGE_KEYS.EMAIL] = ECOM_VENDOR_SIGNUP_MESSAGES.EMAIL_ALREADY_USED;
      this.successMessages[ECOM_VENDOR_SIGNUP_FORM.EMAIL] = '';
      if (this.emailMsgTimeout) {
        clearTimeout(this.emailMsgTimeout);
      }
      this.emailMsgTimeout = setTimeout(() => {
        this.errorMessages[MESSAGE_KEYS.EMAIL] = '';
        this.successMessages[MESSAGE_KEYS.EMAIL] = '';
      }, 7000);
    } else {
      this.errorMessages[ECOM_VENDOR_SIGNUP_FORM.EMAIL] = ECOM_VENDOR_SIGNUP_MESSAGES.INVALID_EMAIL;
      this.successMessages[ECOM_VENDOR_SIGNUP_FORM.EMAIL] = '';
      if (this.emailMsgTimeout) {
        clearTimeout(this.emailMsgTimeout);
      }
      this.emailMsgTimeout = setTimeout(() => {
        this.errorMessages[MESSAGE_KEYS.EMAIL] = '';
        this.successMessages[MESSAGE_KEYS.EMAIL] = '';
      }, 7000);
    }
  }

  verifyOtp() {
    if (this.signupForm.get('otp')!.valid) {
      const otpId = localStorage.getItem(LOCAL_STORAGE_KEYS.OTP_ID);
      const email = this.signupForm.get('email')!.value;
      const otp = this.signupForm.get('otp')!.value;
      if (!otpId) {
        this.errorMessages[MESSAGE_KEYS.OTP] = ECOM_VENDOR_SIGNUP_MESSAGES.OTP_SESSION_EXPIRED;
        this.successMessages['otp'] = '';
        if (this.otpMsgTimeout) {
          clearTimeout(this.otpMsgTimeout);
        }
        this.otpMsgTimeout = setTimeout(() => {
          this.errorMessages[MESSAGE_KEYS.OTP] = '';
          this.successMessages[MESSAGE_KEYS.OTP] = '';
        }, 7000);
        return;
      }
      const payload = { id: otpId, email, otp };
      this.authService.verifyEmailOtp(payload).subscribe(
        (res: any) => {
          if (res && res.statusCode === 200) {
            localStorage.removeItem(LOCAL_STORAGE_KEYS.OTP_ID);
            this.otpVerified = true;
            this.otpFieldsFrozen = true;
            this.showChangeEmailBtn = true;
            this.errorMessages[MESSAGE_KEYS.OTP] = '';
            this.successMessages[MESSAGE_KEYS.OTP] = res.output || 'OTP verified successfully.';
            this.signupForm.get('email')!.disable();
            this.signupForm.get('otp')!.disable();
          } else {
            this.errorMessages[MESSAGE_KEYS.OTP] = res?.message || 'OTP verification failed.';
            this.successMessages[MESSAGE_KEYS.OTP] = '';
          }
          if (this.otpMsgTimeout) {
            clearTimeout(this.otpMsgTimeout);
          }
          this.otpMsgTimeout = setTimeout(() => {
            this.successMessages[MESSAGE_KEYS.OTP] = '';
            this.errorMessages[MESSAGE_KEYS.OTP] = '';
          }, 7000);
        },
        (err: any) => {
          this.errorMessages[MESSAGE_KEYS.OTP] = 'OTP verification failed.';
          this.successMessages[MESSAGE_KEYS.OTP] = '';
          if (this.otpMsgTimeout) {
            clearTimeout(this.otpMsgTimeout);
          }
          this.otpMsgTimeout = setTimeout(() => {
            this.errorMessages[MESSAGE_KEYS.OTP] = '';
            this.successMessages[MESSAGE_KEYS.OTP] = '';
          }, 7000);
        }
      );
    } else {
      this.errorMessages[MESSAGE_KEYS.OTP] = 'Please enter a valid 6-digit OTP.';
      this.successMessages[MESSAGE_KEYS.OTP] = '';
      if (this.otpMsgTimeout) {
        clearTimeout(this.otpMsgTimeout);
      }
      this.otpMsgTimeout = setTimeout(() => {
        this.errorMessages[MESSAGE_KEYS.OTP] = '';
        this.successMessages[MESSAGE_KEYS.OTP] = '';
      }, 7000);
    }
  }

  changeEmail() {
    this.otpFieldsFrozen = false;
    this.showChangeEmailBtn = false;
    this.otpSent = false;
    this.otpVerified = false;
    this.signupForm.get('email')!.enable();
    this.signupForm.get('otp')!.enable();
    this.signupForm.get('otp')!.reset();
    this.signupForm.get('email')!.reset();
    this.successMessages[MESSAGE_KEYS.EMAIL] = '';
    this.successMessages[MESSAGE_KEYS.OTP] = '';
    this.errorMessages[MESSAGE_KEYS.EMAIL] = '';
    this.errorMessages[MESSAGE_KEYS.OTP] = '';
    if (this.emailMsgTimeout) {
      clearTimeout(this.emailMsgTimeout);
    }
    if (this.otpMsgTimeout) {
      clearTimeout(this.otpMsgTimeout);
    }
  }

  passwordMatchValidator(form: FormGroup) {
    const password = form.get(ECOM_VENDOR_SIGNUP_FORM.PASSWORD);
    const confirmPassword = form.get(ECOM_VENDOR_SIGNUP_FORM.CONFIRM_PASSWORD);
    if (password && confirmPassword && password.value !== confirmPassword.value) {
      confirmPassword.setErrors({ mismatch: true });
    } else {
      const errors = confirmPassword?.errors;
      if (errors) {
        delete errors['mismatch'];
        confirmPassword.setErrors(Object.keys(errors).length ? errors : null);
      }
    }
    return null;
  }

  get firstName() {
    return this.signupForm.get(ECOM_VENDOR_SIGNUP_FORM.FIRST_NAME);
  }

  get lastName() {
    return this.signupForm.get(ECOM_VENDOR_SIGNUP_FORM.LAST_NAME);
  }

  get businessName() {
    return this.signupForm.get(ECOM_VENDOR_SIGNUP_FORM.BUSINESS_NAME);
  }

  get phone() {
    return this.signupForm.get(ECOM_VENDOR_SIGNUP_FORM.PHONE);
  }

  get email() {
    return this.signupForm.get(ECOM_VENDOR_SIGNUP_FORM.EMAIL);
  }

  get otp() {
    return this.signupForm.get(ECOM_VENDOR_SIGNUP_FORM.OTP);
  }

  get password() {
    return this.signupForm.get(ECOM_VENDOR_SIGNUP_FORM.PASSWORD);
  }

  get confirmPassword() {
    return this.signupForm.get(ECOM_VENDOR_SIGNUP_FORM.CONFIRM_PASSWORD);
  }

  onSubmit(): void {
    if (this.signupForm.valid && this.otpVerified) {
      this.loading = true;
      this.errorMessage = '';
      this.successMessage = '';
      const payload = {
        firstName: this.signupForm.get('firstName')!.value,
        lastName: this.signupForm.get('lastName')!.value,
        email: this.signupForm.get('email')!.value,
        password: this.signupForm.get('password')!.value,
        companyName: this.signupForm.get('businessName')!.value,
        phone: this.signupForm.get('phone')!.value,
      };
      this.authService.registerVendor(payload).subscribe(
        (res: any) => {
          this.loading = false;
          this.successMessage = ECOM_VENDOR_SIGNUP_MESSAGES.SIGNUP_SUCCESS;
          // On success, navigate to sign in
          setTimeout(() => {
            this.router.navigate([ECOM_VENDOR_SIGNUP_ROUTES.SIGN_IN]);
          }, 2000);
        },
        (err: any) => {
          this.loading = false;
          this.errorMessage = ECOM_VENDOR_SIGNUP_MESSAGES.SIGNUP_FAILED;
        }
      );
    } else {
      this.errorMessage = ECOM_VENDOR_SIGNUP_MESSAGES.SIGNUP_FAILED;
    }
  }

  navigateToSignIn(): void {
    this.router.navigate([ECOM_VENDOR_SIGNUP_ROUTES.SIGN_IN]);
  }
}
