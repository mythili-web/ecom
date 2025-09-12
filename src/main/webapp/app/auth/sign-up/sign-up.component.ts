import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';

@Component({
  selector: 'sys-sign-up',
  templateUrl: './sign-up.component.html',
  styleUrls: ['./sign-up.component.scss'],
})
export class SignUpComponent {
  signUpForm: FormGroup;
  otpSent = false;
  otpVerified = false;
  errorMessages: { [key: string]: string } = {};

  constructor(private fb: FormBuilder) {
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
  }

  passwordMatchValidator(form: FormGroup) {
    return form.get('password')!.value === form.get('confirmPassword')!.value ? null : { mismatch: true };
  }

  sendOtp() {
    if (this.signUpForm.get('email')!.valid) {
      this.otpSent = true;
      // Animation for OTP sent (UI only)
    } else {
      this.errorMessages['email'] = 'Please enter a valid email to send OTP.';
    }
  }

  verifyOtp() {
    if (this.signUpForm.get('otp')!.valid) {
      this.otpVerified = true;
      // Animation for OTP verified (UI only)
    } else {
      this.errorMessages['otp'] = 'Please enter a valid 6-digit OTP.';
    }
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
