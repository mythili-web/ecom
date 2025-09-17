import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { AccountService } from 'app/core/auth/account.service';
import { LocalStorageService, SessionStorageService } from 'ngx-webstorage';
import { HttpHeaders } from '@angular/common/http';
import { Account } from 'app/core/auth/account.model';

@Component({
  selector: 'sys-myprofile',
  templateUrl: './myprofile.component.html',
  styleUrls: ['./myprofile.component.scss'],
})
export class MyprofileComponent implements OnInit {
  // user profile fields
  firstName?: string;
  lastName?: string;
  emailId?: string;
  imageUrl?: string;
  phoneNumber?: string;
  dateOfBirth?: string;
  gender?: string;
  loadingUser = true;
  isEditMode = false;
  // no debug state in production

  profileForm: FormGroup;

  constructor(
    private http: HttpClient,
    private accountService: AccountService,
    private fb: FormBuilder,
    private localStorageService: LocalStorageService,
    private sessionStorageService: SessionStorageService
  ) {
    this.profileForm = this.fb.group({
      firstName: ['', Validators.required],
      lastName: ['', Validators.required],
      emailId: ['', [Validators.required, Validators.email]],
      phoneNumber: [''],
      dateOfBirth: [''],
      gender: [''],
    });
  }

  ngOnInit(): void {
    // Load current user profile details
    this.loadUserProfile();
  }

  private loadUserProfile(): void {
    this.loadingUser = true;
    // Load current user profile details from backend
    // prefer /api/user-profiles/details which returns ApiResponseDTO wrapper
    this.http.get<any>('/api/user-profiles/details').subscribe({
      next: response => {
        // ApiResponseDTO wrapper: { message, statusCode, output }
        const payload = response?.output ?? response;
        if (payload) {
          this.firstName = payload.firstName || '';
          this.lastName = payload.lastName || '';
          this.emailId = payload.emailId || '';
          this.phoneNumber = payload.phoneNumber || '';
          this.dateOfBirth = payload.dateOfBirth || '';
          this.gender = payload.gender || '';

          // Update form with loaded data
          this.profileForm.patchValue({
            firstName: this.firstName,
            lastName: this.lastName,
            emailId: this.emailId,
            phoneNumber: this.phoneNumber,
            dateOfBirth: this.dateOfBirth,
            gender: this.gender,
          });
        }
        this.loadingUser = false;
      },
      error: err => {
        // If interceptor didn't attach token, retry once with explicit Authorization header
        if (err && err.status === 401) {
          const token =
            this.localStorageService.retrieve('authenticationToken') ?? this.sessionStorageService.retrieve('authenticationToken');
          if (token) {
            const headers = new HttpHeaders({ Authorization: `Bearer ${token}` });
            this.http.get<any>('/api/user-profiles/details', { headers }).subscribe({
              next: response2 => {
                const payload2 = response2?.output ?? response2;
                if (payload2) {
                  this.firstName = payload2.firstName || '';
                  this.lastName = payload2.lastName || '';
                  this.emailId = payload2.emailId || '';
                  this.imageUrl = payload2.imageUrl || '';
                  this.phoneNumber = payload2.phoneNumber || '';
                  this.dateOfBirth = payload2.dateOfBirth || '';
                  this.gender = payload2.gender || '';

                  this.profileForm.patchValue({
                    firstName: this.firstName,
                    lastName: this.lastName,
                    emailId: this.emailId,
                    imageUrl: this.imageUrl,
                    phoneNumber: this.phoneNumber,
                    dateOfBirth: this.dateOfBirth,
                    gender: this.gender,
                  });
                }
                this.loadingUser = false;
              },
              error: () => {
                this.loadingUser = false;
              },
            });
            return;
          }
        }
        // Failed to load user details; stop loading silently
        this.loadingUser = false;
      },
    });
  }

  toggleEditMode(): void {
    this.isEditMode = !this.isEditMode;
    if (!this.isEditMode) {
      // Reset form to original values when canceling edit
      this.profileForm.patchValue({
        firstName: this.firstName,
        lastName: this.lastName,
        emailId: this.emailId,
        phoneNumber: this.phoneNumber,
        dateOfBirth: this.dateOfBirth,
        gender: this.gender,
      });
    }
  }

  onSubmit(): void {
    if (this.profileForm.valid) {
      const formValue = this.profileForm.value;

      // Update local values
      this.firstName = formValue.firstName;
      this.lastName = formValue.lastName;
      this.emailId = formValue.emailId;
      this.phoneNumber = formValue.phoneNumber;
      this.dateOfBirth = formValue.dateOfBirth;
      this.gender = formValue.gender;

      // Here you would typically send the updated data to the backend
      // For now, we'll just switch back to view mode
      this.isEditMode = false;
    }
  }

  getGenderOptions(): { value: string; label: string }[] {
    return [
      { value: 'MALE', label: 'MALE' },
      { value: 'FEMALE', label: 'FEMALE' },
      { value: 'OTHER', label: 'OTHER' },
    ];
  }
}
