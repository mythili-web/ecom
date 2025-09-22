import { Component, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { UserCartService, CartItemDTO, CartDTO } from 'app/shared/cart/user-cart.service';
import { AccountService } from 'app/core/auth/account.service';
import { StateStorageService } from 'app/core/auth/state-storage.service';
import { faMinus, faPlus, faTrashAlt } from '@fortawesome/free-solid-svg-icons';
import { Router } from '@angular/router';
import { AlertService } from 'app/core/util/alert.service';
import { ECOMMERCE_ROUTES, UI_CONFIG } from 'app/config/ecom.constants';
import { EcomLayoutService } from 'app/layouts/ecom-layout.service';

// Component-level constants (avoid hard-coded literals in the code)
const QTY_UPDATED_MESSAGE = 'Quantity updated';
const ITEM_REMOVED_MESSAGE = 'Item removed from cart successfully.';
const QTY_MESSAGE_TIMEOUT_MS = 2500;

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

  // FontAwesome icons used in template (exposed as component properties)
  readonly faMinus = faMinus;
  readonly faPlus = faPlus;
  readonly faTrashAlt = faTrashAlt;

  // Per-item transient messages (e.g., 'Quantity updated')
  quantityMessages: { [itemId: number]: string } = {};
  private quantityMessageTimers: { [itemId: number]: any } = {};

  constructor(
    private userCartService: UserCartService,
    private router: Router,
    private cdr: ChangeDetectorRef,
    private alertService: AlertService,
    private accountService: AccountService,
    private stateStorageService: StateStorageService,
    private ecomLayoutService: EcomLayoutService
  ) {}

  ngOnInit(): void {
    this.loadCartData();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private loadCartData(): void {
    this.isLoading = true;
    console.log('Loading cart data...');

    // If the user is authenticated, load the cart from backend
    if (this.accountService.isAuthenticated()) {
      this.userCartService
        .getCurrentCart()
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          next: (cart: CartDTO) => {
            console.log('Cart data received:', cart);
            this.cart = cart;
            this.cartItems = cart.items || [];
            this.isLoading = false;
            this.cdr.detectChanges(); // Force change detection
          },
          error: (error: any) => {
            console.error('Failed to load cart:', error);
            this.isLoading = false;
          },
        });
    } else {
      // Guest user: load cart items from localStorage key 'guestCart'
      try {
        const cartData = localStorage.getItem('guestCart');
        if (cartData) {
          const guestCart = JSON.parse(cartData) as any[];
          // Map guestCart entries to CartItemDTO-like objects for template compatibility
          this.cartItems = guestCart.map((g, idx) => {
            // try product image -> product.media (main) -> placeholder
            let imageUrl: string | undefined = undefined;
            if (g.product) {
              imageUrl = g.product.imageUrl || undefined;
              if (!imageUrl && Array.isArray(g.product.media)) {
                const mainMedia = g.product.media.find((m: any) => m.isMain && m.mediaType === 'IMAGE');
                if (mainMedia) {
                  imageUrl = mainMedia.mediaUrl;
                } else if (g.product.media.length > 0) {
                  imageUrl = g.product.media[0].mediaUrl;
                }
              }
            }

            return {
              id: idx + 1,
              itemSeqId: idx + 1,
              quantity: g.quantity || 1,
              unitPrice: g.product?.basePrice || 0,
              totalPrice: (g.product?.basePrice || 0) * (g.quantity || 1),
              addedAt: g.addedAt || new Date().toISOString(),
              product: g.product || null,
              imageUrl, // used by template fallback
            } as CartItemDTO;
          });
        } else {
          this.cartItems = [];
        }
      } catch (err) {
        console.error('Failed to parse guestCart from localStorage:', err);
        this.cartItems = [];
      }
      this.cart = null;
      this.isLoading = false;
      this.cdr.detectChanges();
    }
  }

  updateQuantity(itemId: number, newQuantity: number): void {
    // Find the cart item to get product constraints
    const cartItem = this.cartItems.find(item => item.id === itemId);
    if (!cartItem) {
      return;
    }

    const minQuantity = cartItem.product && cartItem.product.minimumQuantity ? cartItem.product.minimumQuantity : 1;
    const maxQuantity = cartItem.product && cartItem.product.maximumQuantity ? cartItem.product.maximumQuantity : 99;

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

    if (this.accountService.isAuthenticated()) {
      this.userCartService
        .updateCartItem({ itemId, quantity: newQuantity })
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          next: (updatedCart: CartDTO) => {
            // Update cart and items with the response
            this.cart = updatedCart;
            this.cartItems = updatedCart.items || [];
            // Show inline success message below the quantity control for this item
            this.showQuantitySuccess(itemId, QTY_UPDATED_MESSAGE);
            this.cdr.detectChanges(); // Force change detection
          },
          error(error: any) {
            // Log the error (global ErrorHandlerInterceptor will broadcast an event that shows the friendly alert)
            console.error('Failed to update quantity:', error);
          },
        });
    } else {
      // Guest user: update localStorage guestCart and local UI
      try {
        const cartData = localStorage.getItem('guestCart');
        const guestCart = cartData ? JSON.parse(cartData) : [];

        // Try to find matching entry by productId, fallback to index
        const idx = guestCart.findIndex((g: any) => g.productId === cartItem.product?.id);
        const entryIndex = idx >= 0 ? idx : cartItem.itemSeqId ? cartItem.itemSeqId - 1 : -1;

        if (entryIndex >= 0 && guestCart[entryIndex]) {
          guestCart[entryIndex].quantity = newQuantity;
          // persist
          localStorage.setItem('guestCart', JSON.stringify(guestCart));

          // update local viewcart items
          cartItem.quantity = newQuantity;
          cartItem.totalPrice = (cartItem.unitPrice || 0) * newQuantity;
          this.showQuantitySuccess(itemId, QTY_UPDATED_MESSAGE);
          this.cdr.detectChanges();

          // update header count if needed (array length won't change on quantity update, but keep consistent)
          this.ecomLayoutService.updateCartItemsCount(Array.isArray(guestCart) ? guestCart.length : 0);
        }
      } catch (err) {
        console.error('Failed to update guestCart in localStorage:', err);
      }
    }
  }

  private showQuantitySuccess(itemId: number, message: string): void {
    // Clear any existing timer for this item
    if (this.quantityMessageTimers[itemId]) {
      clearTimeout(this.quantityMessageTimers[itemId]);
    }
    this.quantityMessages[itemId] = message;
    // Auto-hide after configured timeout
    this.quantityMessageTimers[itemId] = setTimeout(() => {
      delete this.quantityMessages[itemId];
      delete this.quantityMessageTimers[itemId];
      this.cdr.detectChanges();
    }, QTY_MESSAGE_TIMEOUT_MS);
  }

  // Template-friendly change handler that extracts value safely from input events
  onQuantityInputChange(itemId: number, event: Event): void {
    const target = event.target as HTMLInputElement | null;
    if (!target) {
      return;
    }
    const raw = target.value;
    const parsed = parseInt(raw, 10);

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
    if (this.accountService.isAuthenticated()) {
      this.userCartService
        .deleteCartItem(itemId)
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          next: (updatedCart: CartDTO) => {
            // Update cart and items with the response
            this.cart = updatedCart;
            this.cartItems = updatedCart.items || [];
            // Show friendly success alert to the user
            this.alertService.addAlert({ type: 'success', message: ITEM_REMOVED_MESSAGE });
            this.cdr.detectChanges(); // Force change detection
          },
          error(error: any) {
            // Log the error (global ErrorHandlerInterceptor will broadcast an event that shows the friendly alert)
            console.error('Failed to remove item:', error);
          },
        });
    } else {
      // Guest user: remove from localStorage guestCart and update local UI
      try {
        const cartData = localStorage.getItem('guestCart');
        const guestCart = cartData ? JSON.parse(cartData) : [];

        // Find by productId or itemSeqId fallback
        const cartItem = this.cartItems.find(i => i.id === itemId);
        const idx = guestCart.findIndex((g: any) => g.productId === cartItem?.product?.id);
        const entryIndex = idx >= 0 ? idx : cartItem ? cartItem.itemSeqId - 1 : -1;

        if (entryIndex >= 0 && guestCart[entryIndex]) {
          guestCart.splice(entryIndex, 1);
          localStorage.setItem('guestCart', JSON.stringify(guestCart));

          // update local cartItems
          this.cartItems = this.cartItems.filter(i => i.id !== itemId);
          this.alertService.addAlert({ type: 'success', message: ITEM_REMOVED_MESSAGE });
          this.cdr.detectChanges();

          // update header count
          this.ecomLayoutService.updateCartItemsCount(Array.isArray(guestCart) ? guestCart.length : 0);
        }
      } catch (err) {
        console.error('Failed to remove guestCart item from localStorage:', err);
      }
    }
  }

  clearCart(): void {
    if (this.accountService.isAuthenticated()) {
      this.userCartService
        .clearCart()
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          next: (message: string) => {
            // Cart has been cleared
            this.cart = null;
            this.cartItems = [];
            this.cdr.detectChanges(); // Force change detection
          },
          error(error: any) {
            // Log the error (global ErrorHandlerInterceptor will broadcast an event that shows the friendly alert)
            console.error('Failed to clear cart:', error);
          },
        });
    } else {
      // Guest user: clear guestCart in localStorage
      try {
        localStorage.setItem('guestCart', JSON.stringify([]));
        this.cart = null;
        this.cartItems = [];
        this.cdr.detectChanges();
        this.ecomLayoutService.updateCartItemsCount(0);
      } catch (err) {
        console.error('Failed to clear guestCart in localStorage:', err);
      }
    }
  }

  proceedToCheckout(): void {
    // If user is not authenticated, store a safe return URL (viewcart)
    // so after login the user is returned to the cart to review any changes.
    if (this.accountService.isAuthenticated()) {
      this.router.navigate([this.ROUTES.CHECKOUT_ADDRESS], {
        queryParams: { context: 'checkout' },
      });
    } else {
      // If user is not authenticated, store the viewcart URL so after login they
      // return to the cart (to validate quantities/prices) instead of jumping
      // directly into checkout where the cart may have changed.
      try {
        this.stateStorageService.storeUrl(this.ROUTES.VIEWCART);
      } catch (err) {
        console.error('Failed to store return URL for login redirect:', err);
      }
      // Navigate to signin page. UserRouteAccessService will also redirect to signin
      // for guarded routes, but we explicitly send the user to signin so we control
      // the stored return URL.
      this.router.navigate([this.ROUTES.SIGNIN]);
    }

    // All navigation is handled above depending on authentication state.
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
