import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { Account } from 'app/core/auth/account.model';
import { AccountService } from 'app/core/auth/account.service';
import { AuthServerProvider } from 'app/core/auth/auth-jwt.service';
import { Login } from './login.model';

@Injectable({ providedIn: 'root' })
export class LoginService {
  constructor(private accountService: AccountService, private authServerProvider: AuthServerProvider) {}

  login(credentials: Login): Observable<Account | null> {
    return this.authServerProvider.login(credentials).pipe(mergeMap(() => this.accountService.identity(true)));
  }

  logout(): void {
    this.authServerProvider.logout().subscribe({ complete: () => this.accountService.authenticate(null) });
  }

  // Send OTP API
  sendOtp(emailId: string): Observable<any> {
    // Replace with actual HttpClient call if needed
    // return this.http.post('/api/send-otp', { emailId });
    return this.authServerProvider.sendOtp(emailId); // Example, adjust as per your API
  }

  // Verify OTP API
  verifyOtp(id: string, emailId: string, otp: string): Observable<any> {
    // Replace with actual HttpClient call if needed
    // return this.http.post('/api/verify-otp', { id, emailId, otp });
    return this.authServerProvider.verifyOtp(id, emailId, otp); // Example, adjust as per your API
  }
}
