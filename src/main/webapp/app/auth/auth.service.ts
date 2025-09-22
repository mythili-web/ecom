import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_ENDPOINTS } from '../config/ecom.constants';

@Injectable({ providedIn: 'root' })
export class AuthService {
  constructor(private http: HttpClient) {}

  checkEmailExists(email: string): Observable<any> {
    return this.http.get<any>('/api/auth/check-email', { params: { email } });
  }

  sendOtp(email: string, purpose: string): Observable<{ success: boolean; message: string }> {
    return this.http.post<{ success: boolean; message: string }>(`/api/send-otp`, { email, purpose });
  }

  verifyOtp(email: string, otp: string, purpose: string): Observable<void> {
    return this.http.post<void>(`${API_ENDPOINTS.USERS}/auth/verify-otp`, { email, otp, purpose });
  }

  registerUser(data: any): Observable<void> {
    return this.http.post<void>(`/api/auth/register-user`, data);
  }

  registerVendor(data: any): Observable<any> {
    return this.http.post<any>(`/api/auth/register-vendor`, data);
  }

  resetPassword(data: any): Observable<void> {
    return this.http.post<void>(`${API_ENDPOINTS.USERS}/auth/reset-password`, data);
  }

  sendOtpToEmail(email: string, purpose?: string): Observable<any> {
    return this.http.post<any>('/api/send-otp-to-email', { email, otpPurpose: purpose || 'REGISTRATION' });
  }

  verifyEmailOtp(payload: { id: string; email: string; otp: string }): Observable<any> {
    return this.http.post<any>('/api/verify-email-otp', payload);
  }
}
