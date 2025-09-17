import { Component, OnInit, OnDestroy, Input } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { Router, ActivatedRoute } from '@angular/router';
import { ECOMMERCE_ROUTES, ADDRESS_CONFIG } from 'app/config/ecom.constants';
import { faMapMarkerAlt, faSave, faArrowLeft, faStar, faStarHalfAlt } from '@fortawesome/free-solid-svg-icons';

@Component({
  selector: 'sys-address',
  templateUrl: './address.component.html',
  styleUrls: ['./address.component.scss'],
})
export class AddressComponent implements OnInit, OnDestroy {
  @Input() context: 'checkout' | 'profile' = 'profile'; // Default to profile, can be overridden

  addressForm: FormGroup;
  isLoading = false;
  isEditMode = false;
  private destroy$ = new Subject<void>();

  // Constants
  readonly ROUTES = ECOMMERCE_ROUTES;
  readonly ADDRESS_CONFIG = ADDRESS_CONFIG;

  // FontAwesome icons
  readonly faMapMarkerAlt = faMapMarkerAlt;
  readonly faSave = faSave;
  readonly faArrowLeft = faArrowLeft;
  readonly faStar = faStar;
  readonly faStarHalfAlt = faStarHalfAlt;

  constructor(private fb: FormBuilder, private router: Router, private route: ActivatedRoute) {
    this.addressForm = this.createForm();
  }

  ngOnInit(): void {
    // Check if we're in edit mode or from checkout
    this.route.queryParams.pipe(takeUntil(this.destroy$)).subscribe(params => {
      this.context = params['context'] || 'profile';
      this.isEditMode = params['edit'] === 'true';
    });

    // Load existing address if in edit mode
    if (this.isEditMode) {
      this.loadExistingAddress();
    }
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private createForm(): FormGroup {
    return this.fb.group({
      firstName: ['', [Validators.required, Validators.minLength(2)]],
      lastName: ['', [Validators.required, Validators.minLength(2)]],
      phone: ['', [Validators.required, Validators.pattern(/^[\+]?[1-9][\d]{0,15}$/)]],
      addressLine1: ['', [Validators.required, Validators.minLength(5)]],
      addressLine2: [''],
      city: ['', [Validators.required]],
      state: ['', [Validators.required]],
      zipCode: ['', [Validators.required, Validators.pattern(/^\d{5}(-\d{4})?$/)]],
      country: ['United States', [Validators.required]],
      addressType: ['HOME', [Validators.required]],
      isDefault: [false],
    });
  }

  private loadExistingAddress(): void {
    // TODO: Load existing address from service
    // For now, this is a placeholder
    console.log('Loading existing address...');
  }

  onSubmit(): void {
    if (this.addressForm.valid) {
      this.isLoading = true;
      const formValue = this.addressForm.value;

      // TODO: Save address via service
      console.log('Saving address:', formValue);

      // Simulate API call
      setTimeout(() => {
        this.isLoading = false;
        this.navigateNext();
      }, 1000);
    } else {
      this.markFormGroupTouched();
    }
  }

  private markFormGroupTouched(): void {
    Object.keys(this.addressForm.controls).forEach(key => {
      const control = this.addressForm.get(key);
      control?.markAsTouched();
    });
  }

  navigateNext(): void {
    if (this.context === 'checkout') {
      // Go to payment step
      this.router.navigate([this.ROUTES.CHECKOUT_PAYMENT]);
    } else {
      // Go back to profile
      this.router.navigate([this.ROUTES.USER_ADDRESSES]);
    }
  }

  navigateBack(): void {
    if (this.context === 'checkout') {
      this.router.navigate([this.ROUTES.CHECKOUT]);
    } else {
      this.router.navigate([this.ROUTES.PROFILE]);
    }
  }

  getRatingStars(rating: number): { filled: number; half: boolean; empty: number } {
    const filled = Math.floor(rating);
    const half = rating % 1 >= 0.5;
    const empty = 5 - filled - (half ? 1 : 0);
    return { filled, half, empty };
  }

  // Form validation helpers
  isFieldInvalid(fieldName: string): boolean {
    const field = this.addressForm.get(fieldName);
    return !!(field && field.invalid && field.touched);
  }

  getFieldError(fieldName: string): string {
    const field = this.addressForm.get(fieldName);
    if (field && field.errors && field.touched) {
      if (field.errors['required']) {
        return `${this.getFieldLabel(fieldName)} is required.`;
      }
      if (field.errors['minlength']) {
        return `${this.getFieldLabel(fieldName)} must be at least ${field.errors['minlength'].requiredLength} characters.`;
      }
      if (field.errors['pattern']) {
        if (fieldName === 'phone') {
          return 'Please enter a valid phone number.';
        }
        if (fieldName === 'zipCode') {
          return 'Please enter a valid ZIP code (e.g., 12345 or 12345-6789).';
        }
      }
    }
    return '';
  }

  private getFieldLabel(fieldName: string): string {
    const labels: { [key: string]: string } = {
      firstName: 'First Name',
      lastName: 'Last Name',
      phone: 'Phone',
      addressLine1: 'Address Line 1',
      addressLine2: 'Address Line 2',
      city: 'City',
      state: 'State',
      zipCode: 'ZIP Code',
      country: 'Country',
    };
    return labels[fieldName] || fieldName;
  }
}
