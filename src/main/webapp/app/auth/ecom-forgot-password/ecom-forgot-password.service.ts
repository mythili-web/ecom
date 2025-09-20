import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { FORGOT_PASSWORD_API_ENDPOINTS, OTP_PURPOSE } from './ecom-forgot-password.constants';

@Injectable({
  providedIn: 'root',
})
export class EcomForgotPasswordService {
  constructor(private http: HttpClient) {}

  checkEmail(email: string): Observable<boolean> {
    const params = new HttpParams().set('email', email);
    return this.http.get(FORGOT_PASSWORD_API_ENDPOINTS.CHECK_EMAIL, { params }).pipe(
      map((response: any) => {
        // Handle the specific API response format: { message, statusCode, output }
        if (response && typeof response === 'object') {
          // Check if response has the expected structure
          if (response.hasOwnProperty('output')) {
            // For forgot password, we want to know if email EXISTS (is registered)
            // output = true means email exists, output = false means email doesn't exist
            return response.output === true || response.output === 'true';
          }

          // Fallback: check for other success indicators
          if (response.statusCode === 200 && response.message === 'Success') {
            return true;
          }
        }

        // If we can't determine the status, default to false
        return false;
      })
    );
  }

  sendOtp(email: string): Observable<any> {
    const body = {
      email: email,
      otpPurpose: OTP_PURPOSE.PASSWORD_RESET,
    };
    return this.http.post(FORGOT_PASSWORD_API_ENDPOINTS.SEND_OTP, body);
  }

  verifyOtp(otpId: string, email: string, otp: string): Observable<any> {
    const body = {
      id: otpId,
      email: email,
      otp: otp,
    };
    return this.http.post(FORGOT_PASSWORD_API_ENDPOINTS.VERIFY_OTP, body);
  }

  resetPassword(email: string, newPassword: string): Observable<any> {
    const body = {
      email: email,
      newPassword: newPassword,
    };
    return this.http.post(FORGOT_PASSWORD_API_ENDPOINTS.RESET_PASSWORD, body);
  }
}
