import { Component, OnInit, OnDestroy, Input } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { Router, ActivatedRoute } from '@angular/router';
import { ECOMMERCE_ROUTES, ADDRESS_CONFIG } from 'app/config/ecom.constants';
import { faMapMarkerAlt, faSave, faArrowLeft, faStar, faStarHalfAlt } from '@fortawesome/free-solid-svg-icons';
import { AddressService, AddressDTO, AddressType } from './address.service';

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
  private currentAddressId: number | null = null;
  private destroy$ = new Subject<void>();

  // Constants
  readonly ROUTES = ECOMMERCE_ROUTES;
  readonly ADDRESS_CONFIG = ADDRESS_CONFIG;
  readonly AddressType = AddressType;

  // FontAwesome icons
  readonly faMapMarkerAlt = faMapMarkerAlt;
  readonly faSave = faSave;
  readonly faArrowLeft = faArrowLeft;
  readonly faStar = faStar;
  readonly faStarHalfAlt = faStarHalfAlt;

  // Loaded addresses for listing
  addresses: AddressDTO[] = [];
  selectedAddressId: number | null = null;

  constructor(private fb: FormBuilder, private router: Router, private route: ActivatedRoute, private addressService: AddressService) {
    this.addressForm = this.createForm();
  }

  /**
   * Extract data from API response, handling both direct and wrapped response structures
   */
  private extractResponseData(response: any): { message: string; statusCode: number; output: any } | null {
    if (!response) {
      return null;
    }

    // Check if it's a wrapped response (like orders API)
    if (response.body) {
      return {
        message: response.body.message,
        statusCode: response.body.statusCode,
        output: response.body.output,
      };
    }

    // Check if it's a direct response (like address API)
    if (response.message !== undefined && response.statusCode !== undefined && response.output !== undefined) {
      return {
        message: response.message,
        statusCode: response.statusCode,
        output: response.output,
      };
    }

    return null;
  }

  ngOnInit(): void {
    // Check if we're in edit mode or from checkout
    this.route.queryParams.pipe(takeUntil(this.destroy$)).subscribe(params => {
      this.context = params['context'] || 'profile';
      this.isEditMode = params['edit'] === 'true';
      const addressId = params['addressId'];
      if (addressId) {
        this.currentAddressId = +addressId;
        this.loadExistingAddress(this.currentAddressId);
      }
      // load list when not editing
      if (!this.isEditMode) {
        this.loadAddresses();
      }
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private loadAddresses(): void {
    this.isLoading = true;
    this.addressService.getUserAddresses().subscribe({
      next: response => {
        this.isLoading = false;
        const data = this.extractResponseData(response);
        if (data && (data.statusCode === 200 || data.statusCode === 0)) {
          // backend may return output as array
          this.addresses = Array.isArray(data.output) ? data.output : data.output || [];
          // pick default address if present
          const def = this.addresses.find(a => (a as any).isDefault === true || (a as any).isDefault === 'true');
          if (def && (def as any).id) {
            this.selectedAddressId = (def as any).id;
          } else if (this.addresses.length > 0) {
            this.selectedAddressId = (this.addresses[0] as any).id;
          } else {
            this.selectedAddressId = null;
          }
        } else {
          this.addresses = [];
          this.selectedAddressId = null;
        }
      },
      error: err => {
        this.isLoading = false;
        console.error('Error loading addresses', err);
        this.addresses = [];
      },
    });
  }

  selectAddress(id: number | string | undefined | null): void {
    if (id === undefined || id === null) {
      this.selectedAddressId = null;
      return;
    }
    this.selectedAddressId = typeof id === 'string' ? +id : id;
  }

  deliverHere(): void {
    if (!this.selectedAddressId) {
      return;
    }
    // In checkout context store selected address and navigate to payment
    if (this.context === 'checkout') {
      const selectedAddress = this.addresses.find(addr => addr.id === this.selectedAddressId);
      if (selectedAddress) {
        localStorage.setItem('selectedDeliveryAddress', JSON.stringify(selectedAddress));
      }
      this.router.navigate([this.ROUTES.CHECKOUT_PAYMENT]);
    } else {
      // For profile context, maybe navigate back to addresses list or show a message
      console.log('Selected address id:', this.selectedAddressId);
      // stay on page or reload
    }
  }

  editAddress(id?: number): void {
    // navigate to same component in edit mode
    const queryParams: any = { edit: 'true' };
    if (id) {
      queryParams.addressId = id;
    }
    this.router.navigate([], { relativeTo: this.route, queryParams, queryParamsHandling: 'merge' });
  }

  addNewAddress(): void {
    this.router.navigate([], { relativeTo: this.route, queryParams: { edit: 'true' }, queryParamsHandling: 'merge' });
  }

  private createForm(): FormGroup {
    return this.fb.group({
      name: ['', [Validators.required, Validators.minLength(2)]],
      phoneNumberStr: ['', [Validators.required, Validators.pattern(/^[\+]?[\d\s\-\(\)]{7,20}$/)]],
      addressLine1: ['', [Validators.required, Validators.minLength(5)]],
      addressLine2: [''],
      cityStr: ['', [Validators.required]],
      stateStr: ['', [Validators.required]],
      pincodeStr: ['', [Validators.required, Validators.pattern(/^\d{5}(-\d{4})?$/)]],
      countryStr: ['', [Validators.required]],
      addressType: [AddressType.HOME, [Validators.required]],
      isDefault: [false],
    });
  }

  private loadExistingAddress(addressId: number): void {
    this.addressService.getUserAddress(addressId).subscribe({
      next: response => {
        const data = this.extractResponseData(response);
        if (data && data.statusCode === 200 && data.output) {
          this.addressForm.patchValue(data.output);
        }
      },
      error(error) {
        console.error('Error loading address:', error);
        // Handle error - maybe show a message
      },
    });
  }

  onSubmit(): void {
    console.log('Form submitted');
    console.log('Form valid:', this.addressForm.valid);
    console.log('Form value:', this.addressForm.value);
    console.log('Form errors:', this.addressForm.errors);

    // Log individual field errors
    Object.keys(this.addressForm.controls).forEach(key => {
      const control = this.addressForm.get(key);
      if (control?.errors) {
        console.log(`Field ${key} errors:`, control.errors);
      }
    });

    if (this.addressForm.valid) {
      this.isLoading = true;
      const formValue: AddressDTO = this.addressForm.value;
      console.log('Calling API with:', formValue);

      const apiCall =
        this.isEditMode && this.currentAddressId
          ? this.addressService.updateAddress(this.currentAddressId, formValue)
          : this.addressService.createAddress(formValue);

      apiCall.subscribe({
        next: response => {
          console.log('API response:', response);
          this.isLoading = false;
          const data = this.extractResponseData(response);
          if (data && (data.statusCode === 200 || data.statusCode === 201)) {
            this.navigateNext();
          } else {
            const errorMessage = data ? data.message : 'Unknown error';
            console.error('Error saving address:', errorMessage);
            // Handle error - maybe show a message
          }
        },
        error: error => {
          // Better error handling for validation errors coming from backend
          console.error('API error:', error);
          this.isLoading = false;

          // Try to extract RFC7807 / JHipster problem details
          const serverPayload = error?.error;
          if (serverPayload) {
            console.error('Error details:', serverPayload);

            // If backend returned fieldErrors (JHipster constraint-violation), map them to controls
            const fieldErrors = serverPayload.fieldErrors || serverPayload.errors || [];
            if (fieldErrors && Array.isArray(fieldErrors) && fieldErrors.length > 0) {
              fieldErrors.forEach((fe: any) => {
                // JHipster often sends { objectName, field, message }
                const rawField = fe.field || fe.property || fe.name;
                const message = fe.message || fe.defaultMessage || fe.msg || 'Invalid value';
                const controlName = this.mapServerFieldToControl(rawField);
                const control = this.addressForm.get(controlName);
                if (control) {
                  // attach server error with message key so template can show it
                  control.setErrors({ server: message });
                }
              });
            }
          }

          // Also log and show a generic message
          console.error('Error saving address:', error);
        },
      });
    } else {
      console.log('Form is invalid, marking fields as touched');
      this.markFormGroupTouched();
    }
  }

  private markFormGroupTouched(): void {
    Object.keys(this.addressForm.controls).forEach(key => {
      const control = this.addressForm.get(key);
      control?.markAsTouched();
    });
  }

  /**
   * Map server-side field names to client form control names.
   * Handles variations like CountryStr vs countryStr vs country, etc.
   */
  private mapServerFieldToControl(serverField?: string | null): string {
    if (!serverField) {
      return '';
    }
    const f = serverField.trim();

    const mapping: { [k: string]: string } = {
      addressLine1: 'addressLine1',
      addressLine2: 'addressLine2',
      cityStr: 'cityStr',
      stateStr: 'stateStr',
      pincodeStr: 'pincodeStr',
      countryStr: 'countryStr',
      CountryStr: 'countryStr',
      country: 'countryStr',
      phoneNumberStr: 'phoneNumberStr',
      name: 'name',
      addressType: 'addressType',
      isDefault: 'isDefault',
      // sometimes backend uses camelCase with prefix
      'userAddressDTO.countryStr': 'CountryStr',
      'userAddressDTO.pincodeStr': 'pincodeStr',
    };

    if (mapping[f]) {
      return mapping[f];
    }

    // fallback: try to normalize casing
    const lower = f.charAt(0).toLowerCase() + f.slice(1);
    if (this.addressForm.contains(lower)) {
      return lower;
    }

    const alt = f.charAt(0).toUpperCase() + f.slice(1);
    if (this.addressForm.contains(alt)) {
      return alt;
    }

    return f;
  }

  navigateNext(): void {
    if (this.context === 'checkout') {
      // Go back to address selection
      this.router.navigate([this.ROUTES.CHECKOUT_ADDRESS], { queryParams: { context: 'checkout' } });
    } else {
      // Go back to profile
      this.router.navigate([this.ROUTES.USER_ADDRESSES]);
    }
  }

  navigateBack(): void {
    if (this.context === 'checkout') {
      this.router.navigate([this.ROUTES.CHECKOUT_ADDRESS], { queryParams: { context: 'checkout' } });
    } else {
      // When managing addresses from profile, navigate back to the user's addresses list
      // instead of the PROFILE route which caused an error for the /user/addresses flow.
      this.router.navigate([this.ROUTES.USER_ADDRESSES]);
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
        if (fieldName === 'phoneNumberStr') {
          return 'Please enter a valid phone number.';
        }
        if (fieldName === 'pincodeStr') {
          return 'Please enter a valid ZIP code (e.g., 12345 or 12345-6789).';
        }
      }
    }
    return '';
  }

  private getFieldLabel(fieldName: string): string {
    const labels: { [key: string]: string } = {
      name: 'Name',
      phoneNumberStr: 'Phone',
      addressLine1: 'Address Line 1',
      addressLine2: 'Address Line 2',
      cityStr: 'City',
      stateStr: 'State',
      pincodeStr: 'ZIP Code',
      CountryStr: 'Country',
    };
    return labels[fieldName] || fieldName;
  }
}
