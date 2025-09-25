import { Component, OnInit } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, tap } from 'rxjs/operators';
import { LocalStorageService, SessionStorageService } from 'ngx-webstorage';

interface VendorRequest {
  id: number;
  name: string;
  email: string;
  status: string;
  // Add other fields as needed
}

interface ApprovedVendor {
  id: number;
  name: string;
  email: string;
  // Add other fields as needed
}

interface InactiveVendor {
  id: number;
  name: string;
  email: string;
  // Add other fields as needed
}

@Component({
  selector: 'app-ecom-vendor-user-management',
  templateUrl: './ecom-vendor-user-management.component.html',
  styleUrls: ['./ecom-vendor-user-management.component.scss'],
})
export class EcomVendorUserManagementComponent implements OnInit {
  activeTab: 'request' | 'approved' | 'inactive' = 'request';

  vendorRequests$: Observable<VendorRequest[]> | null = null;
  approvedVendors$: Observable<ApprovedVendor[]> | null = null;
  inactiveVendors$: Observable<InactiveVendor[]> | null = null;

  errorMessage: string = '';
  isLoading: boolean = false;

  constructor(
    private http: HttpClient,
    private localStorageService: LocalStorageService,
    private sessionStorageService: SessionStorageService
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  setActiveTab(tab: 'request' | 'approved' | 'inactive'): void {
    this.activeTab = tab;
    this.errorMessage = '';
    this.loadData();
  }

  private loadData(): void {
    this.errorMessage = '';
    this.isLoading = true;

    switch (this.activeTab) {
      case 'request':
        this.vendorRequests$ = this.makeAuthenticatedRequest<VendorRequest[]>('/api/admin/vendor-role-requests');
        break;
      case 'approved':
        this.approvedVendors$ = this.makeAuthenticatedRequest<ApprovedVendor[]>('/api/admin/approved-vendors');
        break;
      case 'inactive':
        this.inactiveVendors$ = this.makeAuthenticatedRequest<InactiveVendor[]>('/api/admin/inactive-vendors');
        break;
    }
  }

  private makeAuthenticatedRequest<T>(url: string): Observable<T> {
    const token = this.localStorageService.retrieve('authenticationToken') ?? this.sessionStorageService.retrieve('authenticationToken');

    if (!token) {
      this.errorMessage = 'Authentication required. Please log in as an administrator.';
      this.isLoading = false;
      return throwError(() => new Error('No authentication token found'));
    }

    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json',
    });

    return this.http.get<T>(url, { headers }).pipe(
      tap(() => (this.isLoading = false)),
      catchError(error => {
        this.isLoading = false;
        if (error.status === 401) {
          this.errorMessage = 'Unauthorized access. Please ensure you are logged in as an administrator with proper permissions.';
        } else if (error.status === 403) {
          this.errorMessage = 'Forbidden access. You do not have permission to access this resource.';
        } else {
          this.errorMessage = `Error loading data: ${error.message || 'Unknown error'}`;
        }
        return throwError(() => error);
      })
    );
  }

  approveRequest(request: VendorRequest): void {
    // Implement approve action
    console.log('Approve request:', request);
  }

  rejectRequest(request: VendorRequest): void {
    // Implement reject action
    console.log('Reject request:', request);
  }
}
