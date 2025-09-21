import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ECOM_VENDOR_SIGNUP_FORM, ECOM_VENDOR_SIGNUP_MESSAGES, ECOM_VENDOR_SIGNUP_ROUTES } from '../ecom-vendor.constants';

@Component({
  selector: 'app-ecom-vendor-sign-up',
  templateUrl: './ecom-vendor-sign-up.component.html',
  styleUrls: ['./ecom-vendor-sign-up.component.scss'],
})
export class EcomVendorSignUpComponent implements OnInit {
  signupForm: FormGroup;
  errorMessage: string = '';
  successMessage: string = '';
  loading: boolean = false;
  ECOM_VENDOR_SIGNUP_ROUTES = ECOM_VENDOR_SIGNUP_ROUTES;
  ECOM_VENDOR_SIGNUP_MESSAGES = ECOM_VENDOR_SIGNUP_MESSAGES;

  constructor(private fb: FormBuilder, private router: Router) {
    this.signupForm = this.fb.group(
      {
        [ECOM_VENDOR_SIGNUP_FORM.FIRST_NAME]: ['', [Validators.required]],
        [ECOM_VENDOR_SIGNUP_FORM.LAST_NAME]: ['', [Validators.required]],
        [ECOM_VENDOR_SIGNUP_FORM.BUSINESS_NAME]: ['', [Validators.required]],
        [ECOM_VENDOR_SIGNUP_FORM.EMAIL]: ['', [Validators.required, Validators.email]],
        [ECOM_VENDOR_SIGNUP_FORM.PASSWORD]: ['', [Validators.required, Validators.minLength(8)]],
        [ECOM_VENDOR_SIGNUP_FORM.CONFIRM_PASSWORD]: ['', [Validators.required]],
      },
      { validators: this.passwordMatchValidator }
    );
  }

  ngOnInit(): void {
    // Vendor registration logic can be added here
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

  get email() {
    return this.signupForm.get(ECOM_VENDOR_SIGNUP_FORM.EMAIL);
  }

  get password() {
    return this.signupForm.get(ECOM_VENDOR_SIGNUP_FORM.PASSWORD);
  }

  get confirmPassword() {
    return this.signupForm.get(ECOM_VENDOR_SIGNUP_FORM.CONFIRM_PASSWORD);
  }

  onSubmit(): void {
    if (this.signupForm.valid) {
      this.loading = true;
      this.errorMessage = '';
      this.successMessage = '';
      // TODO: Implement vendor registration service call
      // For now, simulate registration
      setTimeout(() => {
        this.loading = false;
        this.successMessage = ECOM_VENDOR_SIGNUP_MESSAGES.SIGNUP_SUCCESS;
        // On success, navigate to sign in
        setTimeout(() => {
          this.router.navigate([ECOM_VENDOR_SIGNUP_ROUTES.SIGN_IN]);
        }, 2000);
      }, 1000);
    } else {
      this.errorMessage = ECOM_VENDOR_SIGNUP_MESSAGES.SIGNUP_FAILED;
    }
  }

  navigateToSignIn(): void {
    this.router.navigate([ECOM_VENDOR_SIGNUP_ROUTES.SIGN_IN]);
  }
}
