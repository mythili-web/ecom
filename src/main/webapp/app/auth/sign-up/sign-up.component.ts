import { Component, OnInit } from '@angular/core';
import { AuthService } from '../auth.service';
import { Router } from '@angular/router';
import { AccountService } from 'app/core/auth/account.service';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ERROR_MESSAGES } from '../error-messages.constants';
import { SIGN_UP_FORM, SIGN_UP_MESSAGES, SIGN_UP_ROUTES } from './sign-up.constants';

@Component({
  selector: 'sys-sign-up',
  templateUrl: './sign-up.component.html',
  styleUrls: ['./sign-up.component.scss'],
})
export class SignUpComponent implements OnInit {
  sendOtpBtnDisabled = false;
  signUpForm: FormGroup;
  otpSent: boolean = false; // ensures hidden by default
  otpId: number | null = null; // ensures hidden by default
  otpVerified = false;
  errorMessages: { [key: string]: string } = {};
  successMessages: { [key: string]: string } = {};
  showSuccessPopup = false;
  popupCountdown = 5;
  popupInterval: any = null;
  emailMsgTimeout: any = null;
  otpMsgTimeout: any = null;
  emailCheckInProgress = false;
  emailAvailable: boolean | null = null;
  otpFieldsFrozen = false; // Add this flag to freeze fields
  showChangeEmailBtn = false; // Add this flag to show Change Email button

  constructor(private fb: FormBuilder, private authService: AuthService, private router: Router, private accountService: AccountService) {
    this.signUpForm = this.fb.group(
      {
        [SIGN_UP_FORM.FIRST_NAME]: ['', [Validators.required, Validators.maxLength(30)]],
        [SIGN_UP_FORM.LAST_NAME]: ['', [Validators.required, Validators.maxLength(30)]],
        [SIGN_UP_FORM.EMAIL]: ['', [Validators.required, Validators.email]],
        [SIGN_UP_FORM.OTP]: ['', [Validators.required, Validators.pattern(/^\d{6}$/)]],
        [SIGN_UP_FORM.PASSWORD]: ['', [Validators.required, Validators.minLength(8)]],
        [SIGN_UP_FORM.CONFIRM_PASSWORD]: ['', [Validators.required]],
      },
      { validators: this.passwordMatchValidator }
    );
    // Listen for email field changes and check email existence
    this.signUpForm.get(SIGN_UP_FORM.EMAIL)?.valueChanges.subscribe(value => {
      if (this.signUpForm.get(SIGN_UP_FORM.EMAIL)?.valid) {
        this.checkEmailExists(value);
      } else {
        this.emailAvailable = null;
        this.errorMessages[SIGN_UP_FORM.EMAIL] = '';
      }
    });
  }

  ngOnInit(): void {
    // If already authenticated, redirect to home
    this.accountService.identity().subscribe(() => {
      if (this.accountService.isAuthenticated()) {
        this.router.navigate(['']);
      }
    });
  }
  checkEmailExists(email: string) {
    this.emailCheckInProgress = true;
    this.authService.checkEmailExists(email).subscribe(
      res => {
        this.emailCheckInProgress = false;
        if (res.output === false) {
          this.emailAvailable = true;
          this.errorMessages['email'] = '';
        } else {
          this.emailAvailable = false;
          this.errorMessages['email'] = 'Email Already In Use';
        }
      },
      (err: any) => {
        this.emailCheckInProgress = false;
        this.emailAvailable = null;
        this.errorMessages['email'] = 'Error checking email.';
      }
    );
  }

  passwordMatchValidator(form: FormGroup) {
    return form.get('password')!.value === form.get('confirmPassword')!.value ? null : { mismatch: true };
  }

  sendOtp() {
    if (this.signUpForm.get(SIGN_UP_FORM.EMAIL)!.valid && this.emailAvailable === true) {
      this.sendOtpBtnDisabled = true;
      const email = this.signUpForm.get(SIGN_UP_FORM.EMAIL)!.value;
      this.authService.sendOtpToEmail(email).subscribe(
        (res: any) => {
          if (res && res.output && res.output.id != null) {
            this.otpId = res.output.id;
            localStorage.setItem('otpId', String(res.output.id));
            this.otpSent = true;
            this.successMessages[SIGN_UP_FORM.EMAIL] = SIGN_UP_MESSAGES.OTP_SENT_SUCCESS;
            this.errorMessages[SIGN_UP_FORM.EMAIL] = '';
          } else {
            this.errorMessages[SIGN_UP_FORM.EMAIL] = SIGN_UP_MESSAGES.OTP_SEND_FAIL;
            this.successMessages[SIGN_UP_FORM.EMAIL] = '';
            this.sendOtpBtnDisabled = false;
          }
          if (this.emailMsgTimeout) clearTimeout(this.emailMsgTimeout);
          this.emailMsgTimeout = setTimeout(() => {
            this.successMessages['email'] = '';
            this.errorMessages['email'] = '';
          }, 7000);
        },
        (err: any) => {
          this.errorMessages[SIGN_UP_FORM.EMAIL] = SIGN_UP_MESSAGES.OTP_SEND_FAIL;
          this.successMessages[SIGN_UP_FORM.EMAIL] = '';
          this.sendOtpBtnDisabled = false;
          if (this.emailMsgTimeout) clearTimeout(this.emailMsgTimeout);
          this.emailMsgTimeout = setTimeout(() => {
            this.errorMessages['email'] = '';
            this.successMessages['email'] = '';
          }, 7000);
        }
      );
    } else if (this.emailAvailable === false) {
      this.errorMessages[SIGN_UP_FORM.EMAIL] = SIGN_UP_MESSAGES.EMAIL_ALREADY_USED;
      this.successMessages[SIGN_UP_FORM.EMAIL] = '';
      if (this.emailMsgTimeout) clearTimeout(this.emailMsgTimeout);
      this.emailMsgTimeout = setTimeout(() => {
        this.errorMessages['email'] = '';
        this.successMessages['email'] = '';
      }, 7000);
    } else {
      this.errorMessages[SIGN_UP_FORM.EMAIL] = SIGN_UP_MESSAGES.INVALID_EMAIL;
      this.successMessages[SIGN_UP_FORM.EMAIL] = '';
      if (this.emailMsgTimeout) clearTimeout(this.emailMsgTimeout);
      this.emailMsgTimeout = setTimeout(() => {
        this.errorMessages['email'] = '';
        this.successMessages['email'] = '';
      }, 7000);
    }
  }

  verifyOtp() {
    if (this.signUpForm.get('otp')!.valid) {
      const otpId = localStorage.getItem('otpId');
      const email = this.signUpForm.get('email')!.value;
      const otp = this.signUpForm.get('otp')!.value;
      if (!otpId) {
        this.errorMessages['otp'] = 'OTP session expired. Please resend OTP.';
        this.successMessages['otp'] = '';
        if (this.otpMsgTimeout) clearTimeout(this.otpMsgTimeout);
        this.otpMsgTimeout = setTimeout(() => {
          this.errorMessages['otp'] = '';
          this.successMessages['otp'] = '';
        }, 7000);
        return;
      }
      const payload = { id: otpId, email, otp };
      this.authService.verifyEmailOtp(payload).subscribe(
        (res: any) => {
          if (res && res.statusCode === 200) {
            localStorage.removeItem('otpId');
            this.otpVerified = true;
            this.otpFieldsFrozen = true;
            this.showChangeEmailBtn = true;
            this.errorMessages['otp'] = '';
            this.successMessages['otp'] = res.output || 'OTP verified successfully.';
            this.signUpForm.get('email')!.disable();
            this.signUpForm.get('otp')!.disable();
          } else {
            this.errorMessages['otp'] = res?.message || 'OTP verification failed.';
            this.successMessages['otp'] = '';
          }
          if (this.otpMsgTimeout) clearTimeout(this.otpMsgTimeout);
          this.otpMsgTimeout = setTimeout(() => {
            this.successMessages['otp'] = '';
            this.errorMessages['otp'] = '';
          }, 7000);
        },
        (err: any) => {
          this.errorMessages['otp'] = 'OTP verification failed.';
          this.successMessages['otp'] = '';
          if (this.otpMsgTimeout) clearTimeout(this.otpMsgTimeout);
          this.otpMsgTimeout = setTimeout(() => {
            this.errorMessages['otp'] = '';
            this.successMessages['otp'] = '';
          }, 7000);
        }
      );
    } else {
      this.errorMessages['otp'] = 'Please enter a valid 6-digit OTP.';
      this.successMessages['otp'] = '';
      if (this.otpMsgTimeout) clearTimeout(this.otpMsgTimeout);
      this.otpMsgTimeout = setTimeout(() => {
        this.errorMessages['otp'] = '';
        this.successMessages['otp'] = '';
      }, 7000);
    }
  }

  changeEmail() {
    this.otpFieldsFrozen = false;
    this.showChangeEmailBtn = false;
    this.otpSent = false;
    this.otpVerified = false;
    this.signUpForm.get('email')!.enable();
    this.signUpForm.get('otp')!.enable();
    this.signUpForm.get('otp')!.reset();
    this.signUpForm.get('email')!.reset();
    this.successMessages['email'] = '';
    this.successMessages['otp'] = '';
    this.errorMessages['email'] = '';
    this.errorMessages['otp'] = '';
    if (this.emailMsgTimeout) clearTimeout(this.emailMsgTimeout);
    if (this.otpMsgTimeout) clearTimeout(this.otpMsgTimeout);
  }

  onSubmit() {
    if (this.signUpForm.valid && this.otpVerified) {
      const payload = {
        firstName: this.signUpForm.get('firstName')!.value,
        lastName: this.signUpForm.get('lastName')!.value,
        email: this.signUpForm.get('email')!.value,
        password: this.signUpForm.get('password')!.value,
      };
      this.authService.registerUser(payload).subscribe(
        (res: any) => {
          // Success response
          this.showSuccessPopup = true;
          this.popupCountdown = 5;
          this.startPopupCountdown();
        },
        (err: any) => {
          // User-friendly error message from constant
          this.errorMessages['submit'] = ERROR_MESSAGES.GENERIC;
          setTimeout(() => {
            this.errorMessages['submit'] = '';
          }, 7000);
        }
      );
    } else {
      // Show animated error messages
      Object.keys(this.signUpForm.controls).forEach(key => {
        const control = this.signUpForm.get(key);
        if (control && control.invalid) {
          this.errorMessages[key] = 'Please correct this field.';
        }
      });
    }
  }

  startPopupCountdown() {
    if (this.popupInterval) clearInterval(this.popupInterval);
    this.popupInterval = setInterval(() => {
      this.popupCountdown--;
      if (this.popupCountdown <= 0) {
        clearInterval(this.popupInterval);
        this.showSuccessPopup = false;
        // Redirect to Sign In page
        this.router.navigate([SIGN_UP_ROUTES.SIGN_IN]);
      }
    }, 1000);
  }
}
