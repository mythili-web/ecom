import { Component, OnInit, OnDestroy, AfterViewInit, ChangeDetectorRef } from '@angular/core';
import { Router } from '@angular/router';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { IconProp } from '@fortawesome/fontawesome-svg-core';

import { Account } from 'app/core/auth/account.model';
import { AccountService } from 'app/core/auth/account.service';
import { UserCartService, CartDTO, CartItemDTO } from 'app/shared/cart/user-cart.service';
import { ECOMMERCE_ROUTES } from 'app/config/ecom.constants';
import { VIEW_CART_CONSTANTS } from './viewcart.constants';

@Component({
  selector: 'sys-viewcart',
  templateUrl: './viewcart.component.html',
  styleUrls: ['./viewcart.component.scss'],
})
export class ViewcartComponent implements OnInit, OnDestroy, AfterViewInit {
  account: Account | null = null;
  cart: CartDTO | null = null;
  cartItems: CartItemDTO[] = [];
  isLoading = false;
  private destroy$ = new Subject<void>();

  // small helper used to force a layout recalculation in the browser
  private triggerLayoutReflow = () => {
    // dispatch a resize event on next tick so any sticky/top calculations re-run
    setTimeout(() => window.dispatchEvent(new Event('resize')), 0);
  };

  // Constants
  readonly CONSTANTS = VIEW_CART_CONSTANTS;
  readonly ROUTES = ECOMMERCE_ROUTES;

  constructor(
    private accountService: AccountService,
    private userCartService: UserCartService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    // Set loading true while we fetch the cart summary to avoid showing an
    // incorrect empty-state layout while the backend response is pending.
    this.isLoading = true;
    this.accountService
      .getAuthenticationState()
      .pipe(takeUntil(this.destroy$))
      .subscribe(account => {
        this.account = account;
      });

    // Subscribe to cart changes
    this.userCartService.cart$.pipe(takeUntil(this.destroy$)).subscribe(cart => {
      this.cart = cart;
      if (cart && cart.items) {
        // If cart summary includes items
        this.cartItems = cart.items;
        this.isLoading = false;
        // Ensure Angular has rendered the new DOM and force any layout
        // recalculations that CSS (like sticky) may depend on.
        this.cdr.detectChanges();
        this.triggerLayoutReflow();
      } else if (cart) {
        // Load cart items separately
        this.loadCartItems();
      } else {
        this.cartItems = [];
        this.isLoading = false;
      }
    });

    // Initial load
    this.loadCartSummary();
  }

  ngAfterViewInit(): void {
    // Ensure any layout calculations (sticky, columns) re-run after the view is initialized.
    // Some browsers/layout engines need a short delay to compute sizes correctly when
    // the component is rendered via router navigation (soft navigation). A resize
    // event forces libraries/CSS relying on window size to recalc.
    setTimeout(() => {
      try {
        this.cdr.detectChanges();
      } catch (e) {
        // ignore change detection errors during teardown
      }
      this.triggerLayoutReflow();
    }, 50);
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadCartSummary(): void {
    this.userCartService.getCartSummary().subscribe(
      summary => {
        // Cart will be updated via the observable subscription
      },
      error => {
        console.error('Failed to load cart summary:', error);
        this.isLoading = false;
      }
    );
  }

  loadCartItems(): void {
    this.isLoading = true;
    // First try to get items from cart summary if available
    if (this.cart && this.cart.items) {
      this.cartItems = this.cart.items;
      this.isLoading = false;
      this.cdr.detectChanges();
      this.triggerLayoutReflow();
    } else {
      // Fallback to separate API call
      this.userCartService.getCartItems().subscribe(
        items => {
          this.cartItems = items;
          this.isLoading = false;
          this.cdr.detectChanges();
          this.triggerLayoutReflow();
        },
        error => {
          console.error('Failed to load cart items:', error);
          this.cartItems = [];
          this.isLoading = false;
        }
      );
    }
  }

  updateQuantity(itemId: number, quantity: string | number): void {
    // Find the cart item so we can use product-specific min/max if present
    const item = this.cartItems.find(i => i.id === itemId);
    if (!item) {
      return;
    }

    const minQty = item.product?.minimumQuantity ?? this.CONSTANTS.MIN_QUANTITY;
    const maxQty = item.product?.maximumQuantity ?? this.CONSTANTS.MAX_QUANTITY;

    const qty = typeof quantity === 'string' ? parseInt(quantity, 10) : quantity;
    if (isNaN(qty)) {
      return;
    }

    // Clamp requested quantity to product-specific limits
    const clamped = Math.max(minQty, Math.min(maxQty, qty));

    // If after clamping the quantity didn't change from current, do nothing
    if (clamped === item.quantity) {
      return;
    }

    this.userCartService
      .updateCartItem({ itemId, quantity: clamped })
      .pipe(takeUntil(this.destroy$))
      .subscribe(
        () => {
          this.loadCartSummary(); // Reload cart after update
        },
        (error: any) => {
          console.error('Failed to update cart item:', error);
        }
      );
  }

  removeItem(itemId: number): void {
    // Determine current total items from cart summary if available, otherwise use local cartItems length
    const totalItems = this.cart?.totalItems ?? this.cartItems.length;

    if (totalItems === 1) {
      // If this is the last item, clear the entire cart
      this.userCartService
        .clearCart()
        .pipe(takeUntil(this.destroy$))
        .subscribe(
          () => {
            // cart cleared
            this.cart = null;
            this.cartItems = [];
            this.cdr.detectChanges();
          },
          (error: any) => {
            console.error('Failed to clear cart:', error);
          }
        );
    } else {
      // Multiple items remain; delete a single item
      this.userCartService
        .deleteCartItem(itemId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(
          updatedCart => {
            // update the local state from the returned cart
            this.cart = updatedCart;
            this.cartItems = updatedCart.items || [];
            this.cdr.detectChanges();
          },
          (error: any) => {
            console.error('Failed to remove cart item:', error);
          }
        );
    }
  }

  get subtotal(): number {
    return this.cartItems.reduce((sum, item) => sum + item.totalPrice, 0);
  }

  get tax(): number {
    // Assuming 8% tax, this could be configurable
    return this.subtotal * this.CONSTANTS.TAX_RATE;
  }

  get shipping(): number {
    const subtotal = this.subtotal;
    return subtotal >= this.CONSTANTS.FREE_SHIPPING_THRESHOLD ? 0 : this.CONSTANTS.SHIPPING_COST;
  }

  get grandTotal(): number {
    return this.subtotal + this.tax + this.shipping;
  }

  get freeShippingMessage(): string {
    const subtotal = this.subtotal;
    const remaining = this.CONSTANTS.FREE_SHIPPING_THRESHOLD - subtotal;
    if (remaining > 0) {
      return this.CONSTANTS.FREE_SHIPPING_MESSAGE.replace('XX', remaining.toFixed(2));
    }
    return '';
  }

  getRatingStars(rating: number): { icon: IconProp; class: string }[] {
    const stars: { icon: IconProp; class: string }[] = [];
    const fullStars = Math.floor(rating);
    const hasHalfStar = rating % 1 !== 0;

    for (let i = 0; i < this.CONSTANTS.RATING_MAX_STARS; i++) {
      if (i < fullStars) {
        stars.push({ icon: 'star' as IconProp, class: 'text-warning' });
      } else if (i === fullStars && hasHalfStar) {
        stars.push({ icon: 'star-half-alt' as IconProp, class: 'text-warning' });
      } else {
        stars.push({ icon: 'star' as IconProp, class: 'text-muted' });
      }
    }

    return stars;
  }

  continueShopping(): void {
    this.router.navigate([this.ROUTES.HOME]);
  }

  proceedToCheckout(): void {
    this.router.navigate([this.ROUTES.CHECKOUT]);
  }

  trackByItemId(index: number, item: CartItemDTO): number {
    return item.id;
  }
}
