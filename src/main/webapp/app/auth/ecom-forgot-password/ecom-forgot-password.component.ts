import { Component, OnInit, OnDestroy } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { EcomForgotPasswordService } from './ecom-forgot-password.service';
import {
  FORGOT_PASSWORD_FORM,
  FORGOT_PASSWORD_STEPS,
  FORGOT_PASSWORD_MESSAGES,
  FORGOT_PASSWORD_ROUTES,
  FORGOT_PASSWORD_STORAGE_KEYS,
  FORGOT_PASSWORD_API_ENDPOINTS,
} from './ecom-forgot-password.constants';

@Component({
  selector: 'jhi-ecom-forgot-password',
  templateUrl: './ecom-forgot-password.component.html',
  styleUrls: ['./ecom-forgot-password.component.scss'],
})
export class EcomForgotPasswordComponent implements OnInit, OnDestroy {
  // Expose constants to template
  FORGOT_PASSWORD_MESSAGES = FORGOT_PASSWORD_MESSAGES;

  forgotPasswordForm!: FormGroup;
  currentStep: string = FORGOT_PASSWORD_STEPS.EMAIL_INPUT;
  loading: boolean = false;
  errorMessages: { [key: string]: string } = {};
  successMessages: { [key: string]: string } = {};
  emailVerified: boolean = false;
  emailReadOnly: boolean = false;
  messageTimeout: any = null;

  constructor(private fb: FormBuilder, private router: Router, private forgotPasswordService: EcomForgotPasswordService) {}

  ngOnInit(): void {
    this.initializeForm();
    this.restoreStateFromStorage();
    this.setupEmailValidation();
  }

  ngOnDestroy(): void {
    this.clearMessageTimeout();
  }

  private setupEmailValidation(): void {
    this.email?.valueChanges.subscribe(() => {
      // Clear any existing message timeout
      this.clearMessageTimeout();
      // Reset email verification and read-only state when email changes
      this.emailVerified = false;
      this.emailReadOnly = false;
      this.errorMessages[FORGOT_PASSWORD_FORM.EMAIL] = '';
      this.successMessages[FORGOT_PASSWORD_FORM.EMAIL] = '';
    });
  }

  private initializeForm(): void {
    this.forgotPasswordForm = this.fb.group(
      {
        [FORGOT_PASSWORD_FORM.EMAIL]: ['', [Validators.required, Validators.email]],
        [FORGOT_PASSWORD_FORM.OTP]: ['', [Validators.required, Validators.pattern(/^\d{6}$/)]],
        [FORGOT_PASSWORD_FORM.PASSWORD]: ['', [Validators.required, Validators.minLength(8)]],
        [FORGOT_PASSWORD_FORM.CONFIRM_PASSWORD]: ['', [Validators.required]],
      },
      {
        validators: this.passwordMatchValidator,
      }
    );
  }

  private passwordMatchValidator(group: FormGroup): any {
    const password = group.get(FORGOT_PASSWORD_FORM.PASSWORD);
    const confirmPassword = group.get(FORGOT_PASSWORD_FORM.CONFIRM_PASSWORD);

    if (password && confirmPassword && password.value !== confirmPassword.value) {
      confirmPassword.setErrors({ mismatch: true });
      return { mismatch: true };
    }

    if (confirmPassword?.hasError('mismatch')) {
      const errors = { ...confirmPassword.errors };
      delete errors['mismatch'];
      confirmPassword.setErrors(Object.keys(errors).length ? errors : null);
    }

    return null;
  }

  private restoreStateFromStorage(): void {
    const storedEmail = sessionStorage.getItem(FORGOT_PASSWORD_STORAGE_KEYS.EMAIL);

    if (storedEmail) {
      this.forgotPasswordForm.patchValue({ [FORGOT_PASSWORD_FORM.EMAIL]: storedEmail });
    }

    // Always start from email step on component load/refresh
    this.currentStep = FORGOT_PASSWORD_STEPS.EMAIL_INPUT;
    this.emailVerified = false;
    this.emailReadOnly = false;
    this.errorMessages = {};
    this.successMessages = {};
  }

  private saveStateToStorage(): void {
    sessionStorage.setItem(FORGOT_PASSWORD_STORAGE_KEYS.STEP, this.currentStep);
    sessionStorage.setItem(FORGOT_PASSWORD_STORAGE_KEYS.EMAIL, this.email?.value || '');
  }

  private clearMessageTimeout(): void {
    if (this.messageTimeout) {
      clearTimeout(this.messageTimeout);
      this.messageTimeout = null;
    }
  }

  private clearStorage(): void {
    console.log('Clearing all session storage for forgot password');
    sessionStorage.removeItem(FORGOT_PASSWORD_STORAGE_KEYS.STEP);
    sessionStorage.removeItem(FORGOT_PASSWORD_STORAGE_KEYS.EMAIL);
    sessionStorage.removeItem(FORGOT_PASSWORD_STORAGE_KEYS.OTP_ID);
    console.log('OTP ID cleared from session storage after password reset');
  }

  get email() {
    return this.forgotPasswordForm.get(FORGOT_PASSWORD_FORM.EMAIL);
  }

  get otp() {
    return this.forgotPasswordForm.get(FORGOT_PASSWORD_FORM.OTP);
  }

  get password() {
    return this.forgotPasswordForm.get(FORGOT_PASSWORD_FORM.PASSWORD);
  }

  get confirmPassword() {
    return this.forgotPasswordForm.get(FORGOT_PASSWORD_FORM.CONFIRM_PASSWORD);
  }

  onSubmit(): void {
    console.log('onSubmit called');
    console.log('Current step:', this.currentStep);
    console.log('Form values:', this.forgotPasswordForm.value);

    if (this.currentStep === FORGOT_PASSWORD_STEPS.EMAIL_INPUT) {
      if (this.emailVerified) {
        this.sendOtp();
      } else {
        this.checkEmail();
      }
    } else if (this.currentStep === FORGOT_PASSWORD_STEPS.OTP_INPUT) {
      console.log('Calling verifyOtp');
      this.verifyOtp();
    } else if (this.currentStep === FORGOT_PASSWORD_STEPS.PASSWORD_RESET) {
      console.log('Calling resetPassword');
      this.resetPassword();
    }
  }

  onEmailBlur(): void {
    if (this.email?.valid && this.email?.value && !this.emailVerified) {
      this.checkEmailProactively();
    }
  }

  private checkEmailProactively(): void {
    this.loading = true;
    this.errorMessages[FORGOT_PASSWORD_FORM.EMAIL] = '';
    this.successMessages[FORGOT_PASSWORD_FORM.EMAIL] = '';
    this.emailReadOnly = true; // Make email read-only while checking

    const email = this.email?.value;

    this.forgotPasswordService.checkEmail(email).subscribe({
      next: isRegistered => {
        this.loading = false;
        this.emailVerified = isRegistered;
        if (isRegistered) {
          this.errorMessages[FORGOT_PASSWORD_FORM.EMAIL] = ''; // Clear any previous error
          this.successMessages[FORGOT_PASSWORD_FORM.EMAIL] = '';
        } else {
          this.emailReadOnly = false; // Allow editing if email not found
          this.errorMessages[FORGOT_PASSWORD_FORM.EMAIL] = FORGOT_PASSWORD_MESSAGES.EMAIL_NOT_REGISTERED;
          this.successMessages[FORGOT_PASSWORD_FORM.EMAIL] = '';
        }
      },
      error: error => {
        this.loading = false;
        this.emailReadOnly = false; // Allow editing on error
        this.emailVerified = false;
        this.errorMessages[FORGOT_PASSWORD_FORM.EMAIL] = FORGOT_PASSWORD_MESSAGES.SOMETHING_WENT_WRONG;
        this.successMessages[FORGOT_PASSWORD_FORM.EMAIL] = '';
        console.error('Error checking email:', error);
      },
    });
  }

  private checkEmail(): void {
    if (this.forgotPasswordForm.get(FORGOT_PASSWORD_FORM.EMAIL)?.invalid) {
      return;
    }

    this.loading = true;
    this.errorMessages[FORGOT_PASSWORD_FORM.EMAIL] = '';
    this.successMessages[FORGOT_PASSWORD_FORM.EMAIL] = '';
    this.emailReadOnly = true; // Make email read-only while checking

    const email = this.email?.value;

    this.forgotPasswordService.checkEmail(email).subscribe({
      next: isRegistered => {
        this.loading = false;
        this.emailVerified = isRegistered;
        if (isRegistered) {
          this.sendOtp();
        } else {
          this.emailReadOnly = false; // Allow editing if email not found
          this.errorMessages[FORGOT_PASSWORD_FORM.EMAIL] = FORGOT_PASSWORD_MESSAGES.EMAIL_NOT_REGISTERED;
          this.successMessages[FORGOT_PASSWORD_FORM.EMAIL] = '';
        }
      },
      error: error => {
        this.loading = false;
        this.emailReadOnly = false; // Allow editing on error
        this.errorMessages[FORGOT_PASSWORD_FORM.EMAIL] = FORGOT_PASSWORD_MESSAGES.SOMETHING_WENT_WRONG;
        this.successMessages[FORGOT_PASSWORD_FORM.EMAIL] = '';
        console.error('Error checking email:', error);
      },
    });
  }

  private sendOtp(): void {
    this.loading = true;
    this.errorMessages[FORGOT_PASSWORD_FORM.EMAIL] = '';
    this.successMessages[FORGOT_PASSWORD_FORM.EMAIL] = '';
    this.emailReadOnly = true; // Keep email read-only while sending OTP

    const email = this.email?.value;

    this.forgotPasswordService.sendOtp(email).subscribe({
      next: response => {
        console.log('Send OTP API response:', response);
        this.loading = false;
        this.successMessages[FORGOT_PASSWORD_FORM.EMAIL] = FORGOT_PASSWORD_MESSAGES.OTP_SENT_SUCCESS;
        this.currentStep = FORGOT_PASSWORD_STEPS.OTP_INPUT;

        // Auto-hide success message after 7 seconds
        this.clearMessageTimeout();
        this.messageTimeout = setTimeout(() => {
          this.successMessages[FORGOT_PASSWORD_FORM.EMAIL] = '';
        }, 7000);

        // Store OTP ID in session storage
        if (response && response.output && response.output.id) {
          console.log('Storing OTP ID:', response.output.id);
          sessionStorage.setItem(FORGOT_PASSWORD_STORAGE_KEYS.OTP_ID, response.output.id.toString());
        } else {
          console.error('OTP ID not found in response:', response);
        }

        this.saveStateToStorage();
      },
      error: error => {
        this.loading = false;
        this.emailReadOnly = false; // Allow editing on error
        this.clearMessageTimeout();
        this.errorMessages[FORGOT_PASSWORD_FORM.EMAIL] = FORGOT_PASSWORD_MESSAGES.SOMETHING_WENT_WRONG;
        this.successMessages[FORGOT_PASSWORD_FORM.EMAIL] = '';
        console.error('Error sending OTP:', error);
      },
    });
  }

  private verifyOtp(): void {
    console.log('verifyOtp called');
    console.log('OTP form control:', this.otp);
    console.log('OTP value:', this.otp?.value);
    console.log('OTP valid:', this.otp?.valid);
    console.log('OTP errors:', this.otp?.errors);

    if (this.forgotPasswordForm.get(FORGOT_PASSWORD_FORM.OTP)?.invalid) {
      console.log('OTP form is invalid, returning early');
      return;
    }

    this.loading = true;
    this.errorMessages[FORGOT_PASSWORD_FORM.OTP] = '';
    this.successMessages[FORGOT_PASSWORD_FORM.OTP] = '';

    const otpValue = this.otp?.value;
    const otpId = sessionStorage.getItem(FORGOT_PASSWORD_STORAGE_KEYS.OTP_ID);

    console.log('OTP Value:', otpValue);
    console.log('OTP ID from storage:', otpId);

    if (!otpId) {
      console.log('No OTP ID found in storage');
      this.errorMessages[FORGOT_PASSWORD_FORM.OTP] = FORGOT_PASSWORD_MESSAGES.SOMETHING_WENT_WRONG;
      this.successMessages[FORGOT_PASSWORD_FORM.OTP] = '';
      this.loading = false;
      return;
    }

    console.log('Making API call to verify OTP');
    this.forgotPasswordService.verifyOtp(otpId, this.email?.value, otpValue).subscribe({
      next: response => {
        console.log('OTP verification successful:', response);
        this.loading = false;
        this.successMessages[FORGOT_PASSWORD_FORM.OTP] = FORGOT_PASSWORD_MESSAGES.OTP_VERIFIED_SUCCESS;

        // Keep OTP ID in session storage - it's still needed for password reset
        console.log('OTP verification success message set:', FORGOT_PASSWORD_MESSAGES.OTP_VERIFIED_SUCCESS);
        console.log('OTP ID kept in session storage for password reset');

        // Delay step change to show success message
        setTimeout(() => {
          this.currentStep = FORGOT_PASSWORD_STEPS.PASSWORD_RESET;
          this.saveStateToStorage();
        }, 2000); // 2 second delay to show success message
      },
      error: error => {
        console.log('OTP verification failed:', error);
        this.loading = false;
        this.errorMessages[FORGOT_PASSWORD_FORM.OTP] = FORGOT_PASSWORD_MESSAGES.SOMETHING_WENT_WRONG;
        this.successMessages[FORGOT_PASSWORD_FORM.OTP] = '';
        console.error('Error verifying OTP:', error);
      },
    });
  }

  private resetPassword(): void {
    console.log('resetPassword called');
    console.log('Password form control:', this.password);
    console.log('Confirm password form control:', this.confirmPassword);
    console.log('Password value:', this.password?.value);
    console.log('Confirm password value:', this.confirmPassword?.value);
    console.log('Password valid:', this.password?.valid);
    console.log('Confirm password valid:', this.confirmPassword?.valid);

    if (
      this.forgotPasswordForm.get(FORGOT_PASSWORD_FORM.PASSWORD)?.invalid ||
      this.forgotPasswordForm.get(FORGOT_PASSWORD_FORM.CONFIRM_PASSWORD)?.invalid
    ) {
      console.log('Password form is invalid, returning early');
      return;
    }

    this.loading = true;
    this.errorMessages[FORGOT_PASSWORD_FORM.PASSWORD] = '';
    this.successMessages[FORGOT_PASSWORD_FORM.PASSWORD] = '';

    const password = this.password?.value;
    const otpId = sessionStorage.getItem(FORGOT_PASSWORD_STORAGE_KEYS.OTP_ID);

    console.log('Password:', password);
    console.log('OTP ID from storage:', otpId);

    if (!otpId) {
      console.log('No OTP ID found in storage - this should not happen after OTP verification');
      this.errorMessages[FORGOT_PASSWORD_FORM.PASSWORD] = 'Session expired. Please restart the password reset process.';
      this.successMessages[FORGOT_PASSWORD_FORM.PASSWORD] = '';
      this.loading = false;
      return;
    }

    console.log('Making API call to reset password');
    console.log('API endpoint:', FORGOT_PASSWORD_API_ENDPOINTS.RESET_PASSWORD);
    this.forgotPasswordService.resetPassword(otpId, password).subscribe({
      next: response => {
        console.log('Password reset successful:', response);
        this.loading = false;
        this.successMessages[FORGOT_PASSWORD_FORM.PASSWORD] = FORGOT_PASSWORD_MESSAGES.PASSWORD_RESET_SUCCESS;
        this.currentStep = FORGOT_PASSWORD_STEPS.SUCCESS;
        this.clearStorage();
      },
      error: error => {
        console.log('Password reset failed:', error);
        this.loading = false;
        this.errorMessages[FORGOT_PASSWORD_FORM.PASSWORD] = FORGOT_PASSWORD_MESSAGES.SOMETHING_WENT_WRONG;
        this.successMessages[FORGOT_PASSWORD_FORM.PASSWORD] = '';
        console.error('Error resetting password:', error);
      },
    });
  }

  goToSignIn(): void {
    this.router.navigate([FORGOT_PASSWORD_ROUTES.SIGNIN]);
  }

  isEmailStep(): boolean {
    return this.currentStep === FORGOT_PASSWORD_STEPS.EMAIL_INPUT;
  }

  isOtpStep(): boolean {
    return this.currentStep === FORGOT_PASSWORD_STEPS.OTP_INPUT;
  }

  isPasswordStep(): boolean {
    return this.currentStep === FORGOT_PASSWORD_STEPS.PASSWORD_RESET;
  }

  isSuccessStep(): boolean {
    return this.currentStep === FORGOT_PASSWORD_STEPS.SUCCESS;
  }

  getSendOtpButtonText(): string {
    if (this.loading) {
      if (this.emailVerified) {
        return FORGOT_PASSWORD_MESSAGES.LOADING_SEND_OTP;
      } else {
        return FORGOT_PASSWORD_MESSAGES.LOADING_CHECK_EMAIL;
      }
    }
    return 'Send OTP';
  }

  shouldShowSendOtpButton(): boolean {
    return this.isEmailStep() && !this.loading && !!this.email && this.email.valid && (this.emailVerified || !this.emailReadOnly);
  }

  shouldShowVerifyOtpButton(): boolean {
    return this.isOtpStep() && !this.loading && !!this.otp && this.otp.valid;
  }

  shouldShowResetPasswordButton(): boolean {
    const result =
      this.isPasswordStep() &&
      !this.loading &&
      !!this.password &&
      this.password.valid &&
      !!this.confirmPassword &&
      this.confirmPassword.valid &&
      this.password.value === this.confirmPassword.value;

    console.log('shouldShowResetPasswordButton check:');
    console.log('- isPasswordStep():', this.isPasswordStep());
    console.log('- !this.loading:', !this.loading);
    console.log('- !!this.password:', !!this.password);
    console.log('- this.password.valid:', this.password?.valid);
    console.log('- !!this.confirmPassword:', !!this.confirmPassword);
    console.log('- this.confirmPassword.valid:', this.confirmPassword?.valid);
    console.log('- passwords match:', this.password?.value === this.confirmPassword?.value);
    console.log('- Final result:', result);

    return result;
  }
}
