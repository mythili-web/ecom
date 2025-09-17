import { Component, OnInit, OnDestroy } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { Router, ActivatedRoute } from '@angular/router';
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

  constructor(private fb: FormBuilder, private router: Router, private route: ActivatedRoute, private userCartService: UserCartService) {
    this.paymentForm = this.createForm();
  }

  ngOnInit(): void {
    this.loadCartData();
    this.loadSelectedAddress();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private createForm(): FormGroup {
    return this.fb.group({
      cardNumber: ['', [Validators.required, Validators.pattern(/^\d{4}\s\d{4}\s\d{4}\s\d{4}$/)]],
      expiryDate: ['', [Validators.required, Validators.pattern(/^(0[1-9]|1[0-2])\/\d{2}$/)]],
      cvv: ['', [Validators.required, Validators.pattern(/^\d{3,4}$/)]],
      cardholderName: ['', [Validators.required, Validators.minLength(2)]],
      saveCard: [false],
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

  getRatingStars(rating: number): { filled: number; half: boolean; empty: number } {
    const filled = Math.floor(rating);
    const half = rating % 1 >= 0.5;
    const empty = 5 - filled - (half ? 1 : 0);
    return { filled, half, empty };
  }

  formatCardNumber(event: any): void {
    let value = event.target.value.replace(/\s+/g, '').replace(/[^0-9]/gi, '');
    let formattedValue = value.match(/.{1,4}/g)?.join(' ') || value;
    event.target.value = formattedValue;
    this.paymentForm.get('cardNumber')?.setValue(formattedValue);
  }

  formatExpiryDate(event: any): void {
    let value = event.target.value.replace(/\D/g, '');
    if (value.length >= 2) {
      value = value.substring(0, 2) + '/' + value.substring(2, 4);
    }
    event.target.value = value;
    this.paymentForm.get('expiryDate')?.setValue(value);
  }
}
