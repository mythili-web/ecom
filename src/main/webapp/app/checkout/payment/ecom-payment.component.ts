import { Component, OnInit, OnDestroy } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { Router, ActivatedRoute } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { ECOMMERCE_ROUTES, PAYMENT_CONFIG, UI_CONFIG, API_ENDPOINTS } from 'app/config/ecom.constants';
import { faCreditCard, faLock, faArrowLeft, faCheck } from '@fortawesome/free-solid-svg-icons';
import { UserCartService, CartDTO } from 'app/shared/cart/user-cart.service';
import { EcomLayoutService } from 'app/layouts/ecom-layout.service';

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
  isLoadingPaymentMethods = false;
  paymentMethodsError = false;
  private destroy$ = new Subject<void>();

  // Constants
  readonly ROUTES = ECOMMERCE_ROUTES;
  readonly PAYMENT_CONFIG = PAYMENT_CONFIG;
  readonly UI_CONFIG = UI_CONFIG;
  readonly API_ENDPOINTS = API_ENDPOINTS;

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
    private ecomLayoutService: EcomLayoutService,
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
    this.isLoadingPaymentMethods = true;
    this.paymentMethodsError = false;
    const countryId = localStorage.getItem('selectedCountryId') || localStorage.getItem('countryId') || '1'; // Default to 1 if not found
    console.log('Using countryId:', countryId);
    this.http
      .get<any>(`/api/countries/${countryId}/payment-method-types`)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: response => {
          console.log('Payment methods API response:', response);
          this.paymentMethods = response.output || [];
          this.isLoadingPaymentMethods = false;
          console.log('Payment methods array:', this.paymentMethods);
        },
        error: err => {
          console.error('Error loading payment methods', err);
          this.isLoadingPaymentMethods = false;
          this.paymentMethodsError = true;
        },
      });
  }

  onSubmit(): void {
    if (this.paymentForm.valid && this.selectedAddress) {
      this.isLoading = true;
      const countryId = localStorage.getItem('selectedCountryId') || localStorage.getItem('countryId') || '1'; // Default to 1 if not found
      const checkoutData = {
        paymentMethodTypeId: this.paymentForm.get('paymentMethod')?.value,
        addressId: this.selectedAddress.id,
        countryId: parseInt(countryId, 10),
      };

      this.http
        .post(this.API_ENDPOINTS.CHECKOUT, checkoutData)
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          next: (response: any) => {
            this.isLoading = false;
            console.log('Checkout API response:', response);

            if (response.statusCode === 201 || response.message === 'Success') {
              // Clear cart after successful order
              this.clearCartAfterOrder();

              if (this.isCashOnDeliverySelected()) {
                // Route to order confirmation page
                this.router.navigate([this.ROUTES.ORDER_CONFIRMATION]);
              } else {
                // Redirect to payment gateway
                this.redirectToPaymentGateway(response);
              }
            } else {
              // Handle API error
              console.error('Checkout failed:', response.message);
              // TODO: Show error message to user
            }
          },
          error: error => {
            this.isLoading = false;
            console.error('Checkout API error:', error);
            // TODO: Show error message to user
          },
        });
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

  private redirectToPaymentGateway(response: any): void {
    // TODO: Implement payment gateway redirection logic
    // This should redirect to the specific payment gateway URL provided in the response
    console.log('Redirecting to payment gateway with response:', response);

    // Example implementation - replace with actual gateway URL from response
    if (response.paymentGatewayUrl) {
      window.location.href = response.paymentGatewayUrl;
    } else {
      console.error('Payment gateway URL not provided in response');
      // TODO: Handle error case
    }
  }

  retryLoadPaymentMethods(): void {
    this.loadPaymentMethods();
  }

  private clearCartAfterOrder(): void {
    // Clear cart from backend
    this.userCartService.clearCart().subscribe({
      next: (message: string) => {
        console.log('Cart cleared successfully:', message);
        // Update cart count to 0 in layout service
        this.ecomLayoutService.updateCartItemsCount(0);
      },
      error: (error: any) => {
        console.error('Failed to clear cart:', error);
        // Even if backend clear fails, update UI count to 0
        this.ecomLayoutService.updateCartItemsCount(0);
      },
    });
  }
}
