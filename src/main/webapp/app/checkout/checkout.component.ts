import { Component, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { UserCartService, CartItemDTO, CartDTO } from 'app/shared/cart/user-cart.service';
import { Router } from '@angular/router';
import { ECOMMERCE_ROUTES, UI_CONFIG, CHECKOUT_CONFIG } from 'app/config/ecom.constants';
import { faStar, faStarHalfAlt, faCreditCard, faTruck, faShieldAlt } from '@fortawesome/free-solid-svg-icons';

@Component({
  selector: 'sys-checkout',
  templateUrl: './checkout.component.html',
  styleUrls: ['./checkout.component.scss'],
})
export class CheckoutComponent implements OnInit, OnDestroy {
  cartItems: CartItemDTO[] = [];
  cart: CartDTO | null = null;
  isLoading = false;
  private destroy$ = new Subject<void>();

  // Constants
  readonly ROUTES = ECOMMERCE_ROUTES;
  readonly UI_CONFIG = UI_CONFIG;
  readonly CHECKOUT_CONFIG = CHECKOUT_CONFIG;

  // FontAwesome icons
  readonly faStar = faStar;
  readonly faStarHalfAlt = faStarHalfAlt;
  readonly faCreditCard = faCreditCard;
  readonly faTruck = faTruck;
  readonly faShieldAlt = faShieldAlt;

  constructor(private userCartService: UserCartService, private router: Router, private cdr: ChangeDetectorRef) {}

  ngOnInit(): void {
    this.loadCartData();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private loadCartData(): void {
    this.isLoading = true;
    console.log('Loading cart data for checkout...');

    this.userCartService
      .getCurrentCart()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (cart: CartDTO) => {
          console.log('Checkout cart data received:', cart);
          this.cart = cart;
          this.cartItems = cart?.items || [];
          this.isLoading = false;
          this.cdr.detectChanges();
        },
        error: (error: any) => {
          console.error('Failed to load cart for checkout:', error);
          this.isLoading = false;
        },
      });
  }

  getTotalItems(): number {
    return this.cartItems.reduce((total, item) => total + (item.quantity || 0), 0);
  }

  getSubtotal(): number {
    return this.cartItems.reduce((total, item) => total + (item.totalPrice || 0), 0);
  }

  getTax(): number {
    return this.getSubtotal() * UI_CONFIG.TAX_RATE;
  }

  getTotal(): number {
    return this.getSubtotal() + this.getTax();
  }

  getRatingStars(rating: number): { filled: number; half: boolean; empty: number } {
    const filled = Math.floor(rating);
    const half = rating % 1 >= 0.5;
    const empty = 5 - filled - (half ? 1 : 0);
    return { filled, half, empty };
  }

  proceedToPayment(): void {
    // Navigate to address step first
    this.router.navigate([this.ROUTES.CHECKOUT_ADDRESS], {
      queryParams: { context: 'checkout' },
    });
  }

  backToCart(): void {
    this.router.navigate([this.ROUTES.VIEWCART]);
  }

  continueShopping(): void {
    this.router.navigate([this.ROUTES.HOME]);
  }

  trackByItemId(index: number, item: CartItemDTO): number {
    return item.id;
  }
}
