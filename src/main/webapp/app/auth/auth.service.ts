import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_ENDPOINTS } from '../config/ecom.constants';

@Injectable({ providedIn: 'root' })
export class AuthService {
  constructor(private http: HttpClient) {}

  sendOtp(email: string, purpose: string): Observable<{ success: boolean; message: string }> {
    return this.http.post<{ success: boolean; message: string }>(`/api/send-otp`, { email, purpose });
  }

  verifyOtp(email: string, otp: string, purpose: string): Observable<void> {
    return this.http.post<void>(`${API_ENDPOINTS.USERS}/auth/verify-otp`, { email, otp, purpose });
  }

  registerUser(data: any): Observable<void> {
    return this.http.post<void>(`${API_ENDPOINTS.USERS}/auth/register`, data);
  }

  resetPassword(data: any): Observable<void> {
    return this.http.post<void>(`${API_ENDPOINTS.USERS}/auth/reset-password`, data);
  }
}
