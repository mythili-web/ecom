import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export enum AddressType {
  HOME = 'HOME',
  OFFICE = 'OFFICE',
}

export interface AddressDTO {
  id?: number;
  name: string;
  phoneNumberStr: string;
  addressLine1: string;
  addressLine2?: string;
  cityStr: string;
  stateStr: string;
  pincodeStr: string;
  CountryStr: string;
  addressType: AddressType;
  isDefault: boolean;
}

export interface ApiResponseDTO {
  // Direct response structure (used by address API)
  message?: string;
  statusCode?: number;
  output?: any;

  // Wrapped response structure (used by orders API)
  headers?: any;
  body?: {
    message: string;
    statusCode: number;
    output: any;
  };
  statusCodeValue?: number;
}

@Injectable({
  providedIn: 'root',
})
export class AddressService {
  private readonly API_BASE = '/api';

  constructor(private http: HttpClient) {}

  /**
   * Create a new user address
   */
  createAddress(address: AddressDTO): Observable<ApiResponseDTO> {
    return this.http.post<ApiResponseDTO>(`${this.API_BASE}/user/addresses`, address);
  }

  /**
   * Get all user addresses
   */
  getUserAddresses(): Observable<ApiResponseDTO> {
    return this.http.get<ApiResponseDTO>(`${this.API_BASE}/user/addresses`);
  }

  /**
   * Get a specific user address by ID
   */
  getUserAddress(addressId: number): Observable<ApiResponseDTO> {
    return this.http.get<ApiResponseDTO>(`${this.API_BASE}/user/addresses/${addressId}`);
  }

  /**
   * Update an existing address (if needed in future)
   */
  updateAddress(addressId: number, address: AddressDTO): Observable<ApiResponseDTO> {
    return this.http.put<ApiResponseDTO>(`${this.API_BASE}/user/addresses/${addressId}`, address);
  }

  /**
   * Delete an address (if needed in future)
   */
  deleteAddress(addressId: number): Observable<ApiResponseDTO> {
    return this.http.delete<ApiResponseDTO>(`${this.API_BASE}/user/addresses/${addressId}`);
  }
}
