import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AccountService } from 'app/core/auth/account.service';
import { StateStorageService } from 'app/core/auth/state-storage.service';
import { SIGNIN_FORM, SIGNIN_MESSAGES, SIGNIN_ROUTES } from './signin.constants';
import { LoginService } from 'app/login/login.service';
import { UserCartService } from 'app/shared/cart/user-cart.service';
import { Login } from 'app/login/login.model';

@Component({
  selector: 'app-signin',
  templateUrl: './signin.component.html',
  styleUrls: ['./signin.component.scss'],
})
export class SignInComponent implements OnInit {
  signinForm: FormGroup;
  errorMessage: string = '';
  loading: boolean = false;
  SIGNIN_ROUTES = SIGNIN_ROUTES;
  SIGNIN_MESSAGES = SIGNIN_MESSAGES;

  constructor(
    private fb: FormBuilder,
    private loginService: LoginService,
    private router: Router,
    private userCartService: UserCartService,
    private accountService: AccountService,
    private stateStorageService: StateStorageService
  ) {
    this.signinForm = this.fb.group({
      [SIGNIN_FORM.EMAIL]: ['', [Validators.required, Validators.email]],
      [SIGNIN_FORM.PASSWORD]: ['', [Validators.required]],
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
    const credentials = new Login(
      this.email?.value,
      this.password?.value,
      false // rememberMe, you can add a checkbox if needed
    );
    this.loginService.login(credentials).subscribe({
      next: () => {
        this.loading = false;
        this.errorMessage = '';
        // Refresh cart summary so header count updates immediately after login
        this.userCartService.getCartSummary().subscribe({
          next: () => {
            // Transfer guest cart items to user cart
            this.userCartService.transferGuestCart().subscribe({
              next: () => {
                console.log('Guest cart items transferred successfully');
                // Check for stored intended URL and navigate to it
                const intendedUrl = this.stateStorageService.getUrl();
                if (intendedUrl) {
                  this.stateStorageService.clearUrl();
                  this.router.navigateByUrl(intendedUrl);
                }
              },
              error: error => {
                console.error('Failed to transfer guest cart items:', error);
                // Even if cart transfer fails, still try to navigate to intended URL
                const intendedUrl = this.stateStorageService.getUrl();
                if (intendedUrl) {
                  this.stateStorageService.clearUrl();
                  this.router.navigateByUrl(intendedUrl);
                }
              },
            });
          },
          error: () => {
            // Cart summary failed, but still try to transfer cart and navigate
            this.userCartService.transferGuestCart().subscribe({
              next: () => {
                console.log('Guest cart items transferred successfully');
                // Check for stored intended URL and navigate to it
                const intendedUrl = this.stateStorageService.getUrl();
                if (intendedUrl) {
                  this.stateStorageService.clearUrl();
                  this.router.navigateByUrl(intendedUrl);
                }
              },
              error: error => {
                console.error('Failed to transfer guest cart items:', error);
                // Even if cart transfer fails, still try to navigate to intended URL
                const intendedUrl = this.stateStorageService.getUrl();
                if (intendedUrl) {
                  this.stateStorageService.clearUrl();
                  this.router.navigateByUrl(intendedUrl);
                }
              },
            });
          },
        });

        // Post-login navigation handled by AccountService.navigateToStoredUrl()
        // which will redirect to a stored URL (if any) or default home.
      },
      error: error => {
        this.loading = false;
        if (error.error && error.error.detail) {
          this.errorMessage = error.error.detail;
        } else {
          this.errorMessage = SIGNIN_MESSAGES.LOGIN_FAILED;
        }
      },
    });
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
