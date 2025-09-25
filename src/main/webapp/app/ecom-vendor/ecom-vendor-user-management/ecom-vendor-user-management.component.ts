import { Component, OnInit, HostListener } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { BehaviorSubject, Observable, throwError } from 'rxjs';
import { catchError, map, tap, finalize, switchMap } from 'rxjs/operators';
import { LocalStorageService, SessionStorageService } from 'ngx-webstorage';

interface VendorRequest {
  userId: number;
  name: string;
  companyName: string;
  email: string;
  phone: string;
  isActive: boolean;
  joinedDate: string;
  lastActiveDate: string | null;
}

interface ApprovedVendor {
  userId: number;
  name: string;
  companyName: string;
  email: string;
  phone: string;
  isActive: boolean;
  joinedDate: string;
  lastActiveDate: string | null;
}

interface InactiveVendor {
  userId: number;
  name: string;
  companyName: string;
  email: string;
  phone: string;
  isActive: boolean;
  joinedDate: string;
  lastActiveDate: string | null;
}

@Component({
  selector: 'app-ecom-vendor-user-management',
  templateUrl: './ecom-vendor-user-management.component.html',
  styleUrls: ['./ecom-vendor-user-management.component.scss'],
})
export class EcomVendorUserManagementComponent implements OnInit {
  activeTab: 'request' | 'approved' | 'inactive' = 'request';

  vendorRequests$: BehaviorSubject<VendorRequest[]> = new BehaviorSubject<VendorRequest[]>([]);
  approvedVendors$: BehaviorSubject<ApprovedVendor[]> = new BehaviorSubject<ApprovedVendor[]>([]);
  inactiveVendors$: BehaviorSubject<InactiveVendor[]> = new BehaviorSubject<InactiveVendor[]>([]);

  errorMessage: string = '';
  isLoading: boolean = false;
  openDropdownId: number | null = null;
  successMessage: string = '';

  constructor(
    private http: HttpClient,
    private localStorageService: LocalStorageService,
    private sessionStorageService: SessionStorageService
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  setActiveTab(tab: 'request' | 'approved' | 'inactive'): void {
    console.log('Switching to tab:', tab);
    this.activeTab = tab;
    this.errorMessage = '';
    this.successMessage = '';
    this.loadData();
  }

  private loadData(): void {
    console.log('Loading data for tab:', this.activeTab);
    this.isLoading = true;
    this.errorMessage = '';

    switch (this.activeTab) {
      case 'request':
        console.log('Making request to /api/admin/vendor-role-requests');
        this.makeAuthenticatedRequest<VendorRequest[]>('/api/admin/vendor-role-requests').subscribe({
          next: data => {
            console.log('Received data for requests:', data);
            this.vendorRequests$.next(data);
            this.isLoading = false;
          },
          error: error => {
            console.error('Error loading vendor requests:', error);
            this.errorMessage = 'Failed to load vendor requests';
            this.isLoading = false;
          },
        });
        break;
      case 'approved':
        console.log('Making request to /api/admin/approved-vendors');
        this.makeAuthenticatedRequest<ApprovedVendor[]>('/api/admin/approved-vendors').subscribe({
          next: data => {
            console.log('Received data for approved vendors:', data);
            this.approvedVendors$.next(data);
            this.isLoading = false;
          },
          error: error => {
            console.error('Error loading approved vendors:', error);
            this.errorMessage = 'Failed to load approved vendors';
            this.isLoading = false;
          },
        });
        break;
      case 'inactive':
        console.log('Making request to /api/admin/inactive-vendors');
        this.makeAuthenticatedRequest<InactiveVendor[]>('/api/admin/inactive-vendors').subscribe({
          next: data => {
            console.log('Received data for inactive vendors:', data);
            this.inactiveVendors$.next(data);
            this.isLoading = false;
          },
          error: error => {
            console.error('Error loading inactive vendors:', error);
            this.errorMessage = 'Failed to load inactive vendors';
            this.isLoading = false;
          },
        });
        break;
    }
  }

  private makeAuthenticatedRequest<T>(url: string): Observable<T> {
    const token = this.localStorageService.retrieve('authenticationToken') ?? this.sessionStorageService.retrieve('authenticationToken');
    console.log('Token retrieved:', token ? 'Present' : 'Not found');
    console.log('Making authenticated request to:', url);

    if (!token) {
      console.error('No authentication token found');
      this.errorMessage = 'Authentication required. Please log in as an administrator.';
      this.isLoading = false;
      return throwError(() => new Error('No authentication token found'));
    }

    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json',
    });

    return this.http.get<any>(url, { headers }).pipe(
      tap(response => console.log('Raw API response:', response)),
      map(response => {
        // Handle the nested response structure
        if (response && response.output && response.output.content) {
          return response.output.content;
        }
        return response;
      }),
      tap(data => console.log('Processed data:', data))
    );
  }

  private makeAuthenticatedPostRequest<T>(url: string, body: any = {}): Observable<T> {
    const token = this.localStorageService.retrieve('authenticationToken') ?? this.sessionStorageService.retrieve('authenticationToken');
    console.log('Token retrieved:', token ? 'Present' : 'Not found');
    console.log('Making authenticated POST request to:', url);

    if (!token) {
      console.error('No authentication token found');
      this.errorMessage = 'Authentication required. Please log in as an administrator.';
      return throwError(() => new Error('No authentication token found'));
    }

    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json',
    });

    return this.http.post<any>(url, body, { headers }).pipe(
      tap(response => console.log('Raw API response:', response)),
      map(response => {
        // Handle the nested response structure if needed
        if (response && response.output && response.output.content) {
          return response.output.content;
        }
        return response;
      }),
      tap(data => console.log('Processed data:', data))
    );
  }

  toggleDropdown(request: VendorRequest): void {
    this.openDropdownId = this.openDropdownId === request.userId ? null : request.userId;
  }

  isDropdownOpen(request: VendorRequest): boolean {
    return this.openDropdownId === request.userId;
  }

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: Event): void {
    const target = event.target as HTMLElement;
    if (!target.closest('.dropdown')) {
      this.openDropdownId = null;
    }
  }

  approveRequest(request: VendorRequest): void {
    console.log('Approve request:', request);
    this.makeAuthenticatedPostRequest(`/api/admin/approve-vendor/${request.userId}`).subscribe({
      next: () => {
        console.log('Vendor approved successfully');
        this.successMessage = 'Vendor Approved Successfully';
        this.errorMessage = '';
        this.loadData(); // Reload the data for the current tab
        // Clear success message after 5 seconds
        setTimeout(() => {
          this.successMessage = '';
        }, 5000);
      },
      error: error => {
        console.error('Error approving vendor:', error);
        this.errorMessage = 'Failed to approve vendor.';
        this.successMessage = '';
      },
    });
    this.openDropdownId = null; // Close dropdown after action
  }

  rejectRequest(request: VendorRequest): void {
    console.log('Reject request:', request);
    this.makeAuthenticatedPostRequest(`/api/admin/reject-vendor/${request.userId}`).subscribe({
      next: () => {
        console.log('Vendor rejected successfully');
        this.successMessage = 'Vendor Request Rejected Successfully';
        this.errorMessage = '';
        this.loadData(); // Reload the data for the current tab
        // Clear success message after 5 seconds
        setTimeout(() => {
          this.successMessage = '';
        }, 5000);
      },
      error: error => {
        console.error('Error rejecting vendor:', error);
        this.errorMessage = 'Failed to reject vendor request.';
        this.successMessage = '';
      },
    });
    this.openDropdownId = null; // Close dropdown after action
  }
}
