import { Component, OnInit, OnDestroy } from '@angular/core';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { UserCartService, CartItemDTO, CartDTO } from 'app/shared/cart/user-cart.service';
import { Router } from '@angular/router';
import { ECOMMERCE_ROUTES, UI_CONFIG } from 'app/config/ecom.constants';

@Component({
  selector: 'sys-viewcart',
  templateUrl: './viewcart.component.html',
  styleUrls: ['./viewcart.component.scss'],
})
export class ViewcartComponent implements OnInit, OnDestroy {
  cartItems: CartItemDTO[] = [];
  cart: CartDTO | null = null;
  isLoading = false;
  private destroy$ = new Subject<void>();

  // Constants
  readonly ROUTES = ECOMMERCE_ROUTES;
  readonly UI_CONFIG = UI_CONFIG;

  constructor(private userCartService: UserCartService, private router: Router) {}

  ngOnInit(): void {
    this.loadCartData();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private loadCartData(): void {
    this.isLoading = true;

    // Load cart summary (this will also populate cart items via the service)
    this.userCartService
      .getCurrentCart()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: cart => {
          this.cart = cart;
          this.isLoading = false;
        },
        error: error => {
          console.error('Failed to load cart:', error);
          this.isLoading = false;
        },
      });

    // Subscribe to cart items changes (populated by getCurrentCart)
    this.userCartService.cartItems$.pipe(takeUntil(this.destroy$)).subscribe({
      next: items => {
        this.cartItems = items;
      },
      error: error => {
        console.error('Failed to load cart items:', error);
      },
    });
  }

  updateQuantity(itemId: number, newQuantity: number): void {
    // Find the cart item to get product constraints
    const cartItem = this.cartItems.find(item => item.id === itemId);
    if (!cartItem) return;

    const minQuantity = cartItem.product?.minimumQuantity || 1;
    const maxQuantity = cartItem.product?.maximumQuantity || 99;

    // Validate quantity against product constraints
    if (newQuantity < minQuantity) {
      newQuantity = minQuantity;
    } else if (newQuantity > maxQuantity) {
      newQuantity = maxQuantity;
    }

    if (newQuantity <= 0) {
      this.removeItem(itemId);
      return;
    }

    this.userCartService
      .updateCartItem({ itemId, quantity: newQuantity })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: () => {
          // Cart will be updated via the service observable
        },
        error: error => {
          console.error('Failed to update quantity:', error);
        },
      });
  }

  // Template-friendly change handler that extracts value safely from input events
  onQuantityInputChange(itemId: number, event: Event): void {
    const target = event.target as HTMLInputElement | null;
    if (!target) return;
    const raw = target.value;
    const parsed = parseInt(raw as string, 10);

    // Find the cart item to get minimum quantity
    const cartItem = this.cartItems.find(item => item.id === itemId);
    const minQuantity = cartItem?.product?.minimumQuantity || 1;

    if (isNaN(parsed) || parsed < minQuantity) {
      // ignore invalid values
      return;
    }
    this.updateQuantity(itemId, parsed);
  }

  removeItem(itemId: number): void {
    this.userCartService
      .deleteCartItem(itemId)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: () => {
          // Cart items will be updated via the service observable
        },
        error: error => {
          console.error('Failed to remove item:', error);
        },
      });
  }

  clearCart(): void {
    this.userCartService
      .clearCart()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: () => {
          // Cart will be cleared via the service observable
        },
        error: error => {
          console.error('Failed to clear cart:', error);
        },
      });
  }

  proceedToCheckout(): void {
    this.router.navigate([this.ROUTES.CHECKOUT]);
  }

  continueShopping(): void {
    this.router.navigate([this.ROUTES.HOME]);
  }

  getTotalItems(): number {
    return this.cartItems.reduce((total, item) => total + (item.quantity || 0), 0);
  }

  getSubtotal(): number {
    return this.cartItems.reduce((total, item) => total + (item.totalPrice || 0), 0);
  }

  trackByItemId(index: number, item: CartItemDTO): number {
    return item.id;
  }
}
