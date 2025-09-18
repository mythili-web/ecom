import { Component, OnInit, OnDestroy } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { Router, ActivatedRoute } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { ECOMMERCE_ROUTES, PAYMENT_CONFIG, UI_CONFIG } from 'app/config/ecom.constants';
import { faCreditCard, faLock, faArrowLeft, faCheck } from '@fortawesome/free-solid-svg-icons';
import { UserCartService, CartDTO } from 'app/shared/cart/user-cart.service';

@Component({
  selector: 'sys-ecom-payment',
  templateUrl: './ecom-payment.component.html',
  styleUrls: ['./ecom-payment.component.scss'],
})
export class EcomPaymentComponent implements OnInit, OnDestroy {
  paymentForm: FormGroup;
  isLoading = false;
  cart: CartDTO | null = null;
  selectedAddress: any = null;
  paymentMethods: any[] = [];
  private destroy$ = new Subject<void>();

  // Constants
  readonly ROUTES = ECOMMERCE_ROUTES;
  readonly PAYMENT_CONFIG = PAYMENT_CONFIG;
  readonly UI_CONFIG = UI_CONFIG;

  // FontAwesome icons
  readonly faCreditCard = faCreditCard;
  readonly faLock = faLock;
  readonly faArrowLeft = faArrowLeft;
  readonly faCheck = faCheck;

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private route: ActivatedRoute,
    private userCartService: UserCartService,
    private http: HttpClient
  ) {
    this.paymentForm = this.createForm();
  }

  ngOnInit(): void {
    this.loadCartData();
    this.loadSelectedAddress();
    this.loadPaymentMethods();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private createForm(): FormGroup {
    return this.fb.group({
      paymentMethod: ['', Validators.required],
    });
  }

  private loadCartData(): void {
    this.userCartService
      .getCurrentCart()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (cart: CartDTO) => {
          console.log('Payment component - Cart data received:', cart);
          this.cart = cart;
        },
        error: err => console.error('Error loading cart', err),
      });
  }

  private loadSelectedAddress(): void {
    const addressData = localStorage.getItem('selectedDeliveryAddress');
    if (addressData) {
      this.selectedAddress = JSON.parse(addressData);
    }
  }

  private loadPaymentMethods(): void {
    const countryId = localStorage.getItem('selectedCountryId') || localStorage.getItem('countryId') || '1'; // Default to 1 if not found
    console.log('Using countryId:', countryId);
    this.http
      .get<any>(`/api/countries/${countryId}/payment-method-types`)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: response => {
          console.log('Payment methods API response:', response);
          this.paymentMethods = response.output || [];
          console.log('Payment methods array:', this.paymentMethods);
        },
        error: err => {
          console.error('Error loading payment methods', err);
        },
      });
  }

  onSubmit(): void {
    if (this.paymentForm.valid && this.selectedAddress) {
      this.isLoading = true;
      // Simulate payment processing
      setTimeout(() => {
        this.isLoading = false;
        // Navigate to order confirmation or success page
        this.router.navigate([this.ROUTES.ORDERS]);
      }, 2000);
    }
  }

  backToAddress(): void {
    this.router.navigate([this.ROUTES.CHECKOUT_ADDRESS], { queryParams: { context: 'checkout' } });
  }

  getTotal(): number {
    return this.getSubtotal() + this.getTax();
  }

  getSubtotal(): number {
    return (this.cart?.items || []).reduce((total, item) => total + (item.totalPrice || 0), 0);
  }

  getTax(): number {
    return this.getSubtotal() * this.UI_CONFIG.TAX_RATE;
  }

  selectPaymentMethod(methodId: number): void {
    this.paymentForm.get('paymentMethod')?.setValue(methodId);
  }

  onPaymentMethodChange(event: any): void {
    // Optional: Add any additional logic when payment method changes
    console.log('Selected payment method:', event.target.value);
  }

  isCashOnDeliverySelected(): boolean {
    const selectedMethodId = this.paymentForm.get('paymentMethod')?.value;
    if (!selectedMethodId || !this.paymentMethods) {
      return false;
    }
    const selectedMethod = this.paymentMethods.find(method => method.id === selectedMethodId);
    return selectedMethod ? selectedMethod.name.toLowerCase().includes('cash on delivery') : false;
  }

  getSubmitButtonText(): string {
    if (this.isLoading) {
      return this.PAYMENT_CONFIG.PROCESSING_TEXT;
    }
    return this.isCashOnDeliverySelected() ? 'Place Order' : this.PAYMENT_CONFIG.PAY_NOW_TEXT;
  }
}
