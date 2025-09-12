import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { SIGNIN_FORM, SIGNIN_MESSAGES, SIGNIN_ROUTES } from './signin.constants';

@Component({
  selector: 'app-signin',
  templateUrl: './signin.component.html',
  styleUrls: ['./signin.component.scss'],
})
export class SignInComponent {
  signinForm: FormGroup;
  errorMessage: string = '';
  loading: boolean = false;
  SIGNIN_ROUTES = SIGNIN_ROUTES;
  SIGNIN_MESSAGES = SIGNIN_MESSAGES;

  constructor(private fb: FormBuilder) {
    this.signinForm = this.fb.group({
      [SIGNIN_FORM.EMAIL]: ['', [Validators.required, Validators.email]],
      [SIGNIN_FORM.PASSWORD]: ['', [Validators.required]],
    });
  }

  get email() {
    return this.signinForm.get(SIGNIN_FORM.EMAIL);
  }
  get password() {
    return this.signinForm.get(SIGNIN_FORM.PASSWORD);
  }

  onSubmit() {
    if (this.signinForm.invalid) {
      this.errorMessage = this.getErrorMessage();
      return;
    }
    this.loading = true;
    // TODO: Implement login logic (API call, etc.)
    setTimeout(() => {
      this.loading = false;
      // Simulate login failure for demo
      this.errorMessage = SIGNIN_MESSAGES.LOGIN_FAILED;
    }, 1200);
  }

  getErrorMessage(): string {
    if (this.email?.hasError('required')) {
      return SIGNIN_MESSAGES.REQUIRED_EMAIL;
    }
    if (this.email?.hasError('email')) {
      return SIGNIN_MESSAGES.INVALID_EMAIL;
    }
    if (this.password?.hasError('required')) {
      return SIGNIN_MESSAGES.REQUIRED_PASSWORD;
    }
    return '';
  }
}
