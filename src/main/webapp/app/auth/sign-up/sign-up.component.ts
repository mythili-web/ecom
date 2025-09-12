import { Component } from '@angular/core';
import { AuthService } from '../auth.service';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';

@Component({
  selector: 'sys-sign-up',
  templateUrl: './sign-up.component.html',
  styleUrls: ['./sign-up.component.scss'],
})
export class SignUpComponent {
  signUpForm: FormGroup;
  otpSent: boolean = false; // ensures hidden by default
  otpId: number | null = null; // ensures hidden by default
  otpVerified = false;
  errorMessages: { [key: string]: string } = {};
  successMessages: { [key: string]: string } = {};
  emailMsgTimeout: any = null;
  otpMsgTimeout: any = null;
  emailCheckInProgress = false;
  emailAvailable: boolean | null = null;
  otpFieldsFrozen = false; // Add this flag to freeze fields
  showChangeEmailBtn = false; // Add this flag to show Change Email button

  constructor(private fb: FormBuilder, private authService: AuthService) {
    this.signUpForm = this.fb.group(
      {
        firstName: ['', [Validators.required, Validators.maxLength(30)]],
        lastName: ['', [Validators.required, Validators.maxLength(30)]],
        email: ['', [Validators.required, Validators.email]],
        otp: ['', [Validators.required, Validators.pattern(/^\d{6}$/)]],
        password: ['', [Validators.required, Validators.minLength(8)]],
        confirmPassword: ['', [Validators.required]],
      },
      { validators: this.passwordMatchValidator }
    );
    // Listen for email field changes and check email existence
    this.signUpForm.get('email')?.valueChanges.subscribe(value => {
      if (this.signUpForm.get('email')?.valid) {
        this.checkEmailExists(value);
      } else {
        this.emailAvailable = null;
        this.errorMessages['email'] = '';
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
    if (this.signUpForm.get('email')!.valid && this.emailAvailable === true) {
      const email = this.signUpForm.get('email')!.value;
      this.authService.sendOtpToEmail(email).subscribe(
        (res: any) => {
          if (res && res.output && res.output.id != null) {
            this.otpId = res.output.id;
            localStorage.setItem('otpId', String(res.output.id));
            this.otpSent = true;
            this.successMessages['email'] = 'OTP sent successfully.';
            this.errorMessages['email'] = '';
          } else {
            this.errorMessages['email'] = 'Failed to send OTP.';
            this.successMessages['email'] = '';
          }
          if (this.emailMsgTimeout) clearTimeout(this.emailMsgTimeout);
          this.emailMsgTimeout = setTimeout(() => {
            this.successMessages['email'] = '';
            this.errorMessages['email'] = '';
          }, 7000);
        },
        (err: any) => {
          this.errorMessages['email'] = 'Failed to send OTP.';
          this.successMessages['email'] = '';
          if (this.emailMsgTimeout) clearTimeout(this.emailMsgTimeout);
          this.emailMsgTimeout = setTimeout(() => {
            this.errorMessages['email'] = '';
            this.successMessages['email'] = '';
          }, 7000);
        }
      );
    } else if (this.emailAvailable === false) {
      this.errorMessages['email'] = 'Email Already In Use';
      this.successMessages['email'] = '';
      if (this.emailMsgTimeout) clearTimeout(this.emailMsgTimeout);
      this.emailMsgTimeout = setTimeout(() => {
        this.errorMessages['email'] = '';
        this.successMessages['email'] = '';
      }, 7000);
    } else {
      this.errorMessages['email'] = 'Please enter a valid email to send OTP.';
      this.successMessages['email'] = '';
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
      // Submit logic (UI only)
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
}
