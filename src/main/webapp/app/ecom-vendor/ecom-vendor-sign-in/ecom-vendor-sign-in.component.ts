import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { ECOM_VENDOR_SIGNIN_FORM, ECOM_VENDOR_SIGNIN_MESSAGES, ECOM_VENDOR_SIGNIN_ROUTES } from '../ecom-vendor.constants';

@Component({
  selector: 'app-ecom-vendor-sign-in',
  templateUrl: './ecom-vendor-sign-in.component.html',
  styleUrls: ['./ecom-vendor-sign-in.component.scss'],
})
export class EcomVendorSignInComponent implements OnInit {
  signinForm: FormGroup;
  errorMessage: string = '';
  loading: boolean = false;
  ECOM_VENDOR_SIGNIN_ROUTES = ECOM_VENDOR_SIGNIN_ROUTES;
  ECOM_VENDOR_SIGNIN_MESSAGES = ECOM_VENDOR_SIGNIN_MESSAGES;

  constructor(private fb: FormBuilder, private router: Router, private http: HttpClient) {
    this.signinForm = this.fb.group({
      [ECOM_VENDOR_SIGNIN_FORM.EMAIL]: ['', [Validators.required, Validators.email]],
      [ECOM_VENDOR_SIGNIN_FORM.PASSWORD]: ['', [Validators.required]],
    });
  }

  ngOnInit(): void {
    // Vendor authentication logic can be added here
  }

  get email() {
    return this.signinForm.get(ECOM_VENDOR_SIGNIN_FORM.EMAIL);
  }

  get password() {
    return this.signinForm.get(ECOM_VENDOR_SIGNIN_FORM.PASSWORD);
  }

  onSubmit(): void {
    if (this.signinForm.valid) {
      this.loading = true;
      this.errorMessage = '';

      const credentials = {
        username: this.signinForm.value.email,
        password: this.signinForm.value.password,
        rememberMe: false,
      };

      this.http.post('/api/vendor/signin', credentials).subscribe({
        next: (response: any) => {
          this.loading = false;
          // On success, navigate to vendor management
          this.router.navigate(['/vendor/management']);
        },
        error: error => {
          this.loading = false;
          // Use RFC7807 style problem detail when available, fall back to message or generic text
          this.errorMessage = error.error?.detail || error.error?.message || 'Login failed. Please try again.';
          // Hide error message after 7 seconds
          setTimeout(() => {
            this.errorMessage = '';
          }, 7000);
        },
      });
    } else {
      this.errorMessage = ECOM_VENDOR_SIGNIN_MESSAGES.LOGIN_FAILED;
    }
  }

  navigateToSignUp(): void {
    this.router.navigate([ECOM_VENDOR_SIGNIN_ROUTES.SIGN_UP]);
  }
}
