import { Component, ViewChild, OnInit, AfterViewInit, ElementRef } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { LoginService } from 'app/login/login.service';
import { AccountService } from 'app/core/auth/account.service';

@Component({
  selector: 'sys-login',
  templateUrl: './login.component.html',
})
export class LoginComponent implements OnInit, AfterViewInit {
  @ViewChild('username', { static: false })
  username!: ElementRef;

  authenticationError = false;

  loginForm = new FormGroup({
    username: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    password: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    rememberMe: new FormControl(false, { nonNullable: true, validators: [Validators.required] }),
  });
  otpForm = new FormGroup({
    emailId: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.email] }),
    otp: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
  });

  otpSent = false;
  otpMessage = '';

  constructor(private accountService: AccountService, private loginService: LoginService, private router: Router) {}

  ngOnInit(): void {
    // if already authenticated then navigate to home page
    this.accountService.identity().subscribe(() => {
      if (this.accountService.isAuthenticated()) {
        this.router.navigate(['']);
      }
    });
  }

  ngAfterViewInit(): void {
    this.username.nativeElement.focus();
  }

  login(): void {
    this.loginService.login(this.loginForm.getRawValue()).subscribe({
      next: () => {
        this.authenticationError = false;
        if (!this.router.getCurrentNavigation()) {
          // There were no routing during login (eg from navigationToStoredUrl)
          this.router.navigate(['']);
        }
      },
      error: () => (this.authenticationError = true),
    });
  }

  sendOtp(): void {
    const emailId = this.otpForm.get('emailId')?.value;
    if (!emailId) return;
    this.loginService.sendOtp(emailId).subscribe((response: any) => {
      if (response.statusCode === 200 && response.output?.id) {
        localStorage.setItem('otpId', response.output.id.toString());
        this.otpSent = true;
        this.otpMessage = response.output.message;
      } else {
        this.otpMessage = 'Failed to send OTP.';
      }
    });
  }

  verifyOtp(): void {
    const emailId = this.otpForm.get('emailId')?.value;
    const otp = this.otpForm.get('otp')?.value;
    const id = localStorage.getItem('otpId');
    if (!id || !emailId || !otp) {
      this.otpMessage = 'Missing OTP, email, or id.';
      return;
    }
    this.loginService.verifyOtp(id, emailId, otp).subscribe((response: any) => {
      if (response.statusCode === 200) {
        this.otpMessage = 'OTP verified successfully!';
        // Proceed with next steps
      } else {
        this.otpMessage = 'OTP verification failed.';
      }
    });
  }
}
