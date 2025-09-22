import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, BehaviorSubject } from 'rxjs';
import { map } from 'rxjs/operators';
import { VENDOR_ROUTE_PREFIX } from 'app/config/ecom.constants';

export interface AddCartItemRequest {
  productId: number;
  variantId?: number;
  quantity: number;
  countryId: number;
}

export interface UpdateCartItemRequest {
  itemId: number;
  quantity: number;
}

export interface CartItemDTO {
  id: number;
  itemSeqId: number;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
  addedAt: string;
  variantInfo?: string;
  variant?: any;
  product?: any;
  cart?: any;
  imageUrl?: string;
}

export interface CartDTO {
  id: number;
  sessionId: string;
  createdAt: string;
  updatedAt?: string;
  expiresAt?: string;
  totalItems?: number;
  totalAmount?: number;
  currency?: string;
  status: string;
  user?: any;
  items?: CartItemDTO[];
}

export interface ApiResponseDTO {
  message: string;
  statusCode: number;
  output: any;
}

@Injectable({
  providedIn: 'root',
})
export class UserCartService {
  private readonly API_BASE = '/api';

  // Cart state management
  private cartItemsSubject = new BehaviorSubject<CartItemDTO[]>([]);
  public cartItems$ = this.cartItemsSubject.asObservable();

  private cartSubject = new BehaviorSubject<CartDTO | null>(null);
  public cart$ = this.cartSubject.asObservable();

  constructor(private http: HttpClient, private router: Router) {}

  private isVendorRoute(): boolean {
    return window.location.pathname.startsWith(VENDOR_ROUTE_PREFIX);
  }

  private getCountryIdFromStorage(): number {
    // Try localStorage, then sessionStorage, then cookie, else fallback to 1
    const ls = localStorage.getItem('selectedCountryId') || localStorage.getItem('countryId');
    if (ls) {
      const v = parseInt(ls, 10);
      if (!isNaN(v)) {
        return v;
      }
    }
    const ss = sessionStorage.getItem('selectedCountryId') || sessionStorage.getItem('countryId');
    if (ss) {
      const v = parseInt(ss, 10);
      if (!isNaN(v)) {
        return v;
      }
    }
    // cookie
    const name = 'selectedCountryId=';
    const ca = document.cookie.split(';');
    for (let i = 0; i < ca.length; i++) {
      const c = ca[i].trim();
      if (c.indexOf(name) === 0) {
        const v = parseInt(c.substring(name.length), 10);
        if (!isNaN(v)) {
          return v;
        }
      }
    }
    return 1; // default fallback
  }

  /**
   * Convenience method: build request with countryId automatically from storage.
   */
  addProductToCart(productId: number, variantId: number | null = null, quantity = 1): Observable<CartDTO> {
    const countryId = this.getCountryIdFromStorage();
    const request: AddCartItemRequest = {
      productId,
      variantId: variantId ?? undefined,
      quantity,
      countryId,
    } as AddCartItemRequest;
    return this.addToCart(request);
  }

  /**
   * Create or get user's cart
   */
  createCart(): Observable<CartDTO> {
    return this.http.post<ApiResponseDTO>(`${this.API_BASE}/cart/create`, {}).pipe(
      map(response => {
        if (response.statusCode === 200) {
          const cart = response.output as CartDTO;
          this.cartSubject.next(cart);
          return cart;
        }
        throw new Error(response.message || 'Failed to create cart');
      })
    );
  }

  /**
   * Add product to cart
   */
  addToCart(request: AddCartItemRequest): Observable<CartDTO> {
    // Don't make API calls in vendor flow
    if (this.isVendorRoute()) {
      return new Observable(observer => {
        observer.error(new Error('Cart operations not available in vendor flow'));
      });
    }

    return this.http.post<ApiResponseDTO>(`${this.API_BASE}/user/cart/items`, request).pipe(
      map(response => {
        if (response.statusCode === 200) {
          const cart = response.output as CartDTO;

          // Ensure consistency between totalItems and items array
          if (cart.items && Array.isArray(cart.items)) {
            cart.totalItems = cart.items.length;
          } else {
            cart.totalItems = 0;
            cart.items = [];
          }

          this.cartSubject.next(cart);
          return cart;
        }
        throw new Error(response.message || 'Failed to add item to cart');
      })
    );
  }

  /**
   * Get cart items
   */
  getCartItems(): Observable<CartItemDTO[]> {
    // Use the unified user cart endpoint which may return the cart object or an items array
    return this.http.get<ApiResponseDTO>(`${this.API_BASE}/user/cart`).pipe(
      map(response => {
        if (response.statusCode === 200) {
          const out = response.output;
          // If the backend returns an array, treat it as items
          if (Array.isArray(out)) {
            const items = out as CartItemDTO[];
            this.cartItemsSubject.next(items);
            return items;
          }

          // If backend returns an object that contains `items`
          if (out && Array.isArray(out.items)) {
            const items = out.items as CartItemDTO[];
            this.cartItemsSubject.next(items);
            // if cart metadata present, update cart subject
            if (out.cart) {
              this.cartSubject.next(out.cart as CartDTO);
            }
            return items;
          }

          // If backend returns a cart object (no items list), return empty items and update cart
          if (out && typeof out === 'object') {
            const cart = out as CartDTO;
            this.cartSubject.next(cart);
            const items: CartItemDTO[] = [];
            this.cartItemsSubject.next(items);
            return items;
          }

          // Fallback
          const items: CartItemDTO[] = [];
          this.cartItemsSubject.next(items);
          return items;
        }
        throw new Error(response.message || 'Failed to get cart items');
      })
    );
  }

  /**
   * Update cart item quantity
   */
  updateCartItem(request: UpdateCartItemRequest): Observable<CartDTO> {
    // Use user-specific item endpoint: PUT /api/user/cart/items/{itemId}
    return this.http.put<ApiResponseDTO>(`${this.API_BASE}/user/cart/items/${request.itemId}`, { quantity: request.quantity }).pipe(
      map(response => {
        if (response.statusCode === 200) {
          const updatedCart = response.output as CartDTO;

          // Ensure consistency between totalItems and items array
          if (updatedCart.items && Array.isArray(updatedCart.items)) {
            updatedCart.totalItems = updatedCart.items.length;
          } else {
            updatedCart.totalItems = 0;
            updatedCart.items = [];
          }

          this.cartSubject.next(updatedCart);
          if (updatedCart.items) {
            this.cartItemsSubject.next(updatedCart.items);
          }
          return updatedCart;
        }
        throw new Error(response.message || 'Failed to update cart item');
      })
    );
  }

  /**
   * Get current user's cart
   */
  getCurrentCart(): Observable<CartDTO> {
    // Use unified user cart endpoint
    return this.http.get<ApiResponseDTO>(`${this.API_BASE}/user/cart`).pipe(
      map(response => {
        if (response.statusCode === 200) {
          const cart = response.output as CartDTO;

          // Ensure consistency between totalItems and items array
          if (cart.items && Array.isArray(cart.items)) {
            cart.totalItems = cart.items.length;
          } else {
            cart.totalItems = 0;
            cart.items = [];
          }

          // Update cart subject
          this.cartSubject.next(cart);

          // Update cart items subject if items are present
          this.cartItemsSubject.next(cart.items);

          return cart;
        }
        throw new Error(response.message || 'Failed to get cart');
      })
    );
  }

  /**
   * Get cart summary
   */
  getCartSummary(): Observable<CartDTO> {
    // Don't make API calls in vendor flow
    if (this.isVendorRoute()) {
      return new Observable(observer => {
        const emptyCart: CartDTO = {
          id: 0,
          sessionId: '',
          createdAt: '',
          totalItems: 0,
          totalAmount: 0,
          currency: 'USD',
          status: 'EMPTY',
          items: [],
        };
        observer.next(emptyCart);
        observer.complete();
      });
    }

    // Backend exposes current user's cart at /api/user/cart
    return this.http.get<ApiResponseDTO>(`${this.API_BASE}/user/cart`).pipe(
      map(response => {
        if (response.statusCode === 200) {
          const summary = response.output as CartDTO;

          // Ensure consistency between totalItems and items array
          if (summary.items && Array.isArray(summary.items)) {
            summary.totalItems = summary.items.length;
          } else {
            summary.totalItems = 0;
            summary.items = [];
          }

          this.cartSubject.next(summary);
          return summary;
        }
        throw new Error(response.message || 'Failed to get cart summary');
      })
    );
  }

  /**
   * Delete cart item
   */
  deleteCartItem(itemId: number): Observable<CartDTO> {
    return this.http.delete<ApiResponseDTO>(`${this.API_BASE}/user/cart/items/${itemId}`).pipe(
      map(response => {
        if (response.statusCode === 200) {
          const updatedCart = response.output as CartDTO;

          // Ensure consistency between totalItems and items array
          if (updatedCart.items && Array.isArray(updatedCart.items)) {
            updatedCart.totalItems = updatedCart.items.length;
          } else {
            updatedCart.totalItems = 0;
            updatedCart.items = [];
          }

          this.cartSubject.next(updatedCart);
          if (updatedCart.items) {
            this.cartItemsSubject.next(updatedCart.items);
          }
          return updatedCart;
        }
        throw new Error(response.message || 'Failed to delete cart item');
      })
    );
  }

  /**
   * Clear entire cart
   */
  clearCart(): Observable<string> {
    return this.http.delete<ApiResponseDTO>(`${this.API_BASE}/user/cart`).pipe(
      map(response => {
        if (response.statusCode === 200) {
          this.cartItemsSubject.next([]);
          this.cartSubject.next(null);
          return response.message || 'Cart cleared successfully';
        }
        throw new Error(response.message || 'Failed to clear cart');
      })
    );
  }

  /**
   * Refresh cart items (helper method)
   */
  private refreshCartItems(): void {
    this.getCurrentCart().subscribe({
      next(cart: CartDTO) {
        // Cart and items are already updated via the observable
      },
      error(error: any) {
        console.error('Failed to refresh cart items:', error);
      },
    });
  }

  /**
   * Get current cart item count
   */
  getCartItemCount(): number {
    return this.cartItemsSubject.value.length;
  }

  /**
   * Get current cart total amount
   */
  getCartTotalAmount(): number {
    return this.cartItemsSubject.value.reduce((total, item) => total + (item.totalPrice || 0), 0);
  }

  /**
   * Transfer guest cart items to user cart after login
   */
  transferGuestCart(): Observable<void> {
    return new Observable(observer => {
      try {
        const guestCartData = localStorage.getItem('guestCart');
        if (!guestCartData) {
          observer.next();
          observer.complete();
          return;
        }

        const guestCart = JSON.parse(guestCartData);
        if (!Array.isArray(guestCart) || guestCart.length === 0) {
          observer.next();
          observer.complete();
          return;
        }

        let processedCount = 0;
        const totalItems = guestCart.length;

        guestCart.forEach((item: any) => {
          const countryId = this.getCountryIdFromStorage();
          const request: AddCartItemRequest = {
            productId: item.productId,
            variantId: item.variantId || undefined,
            quantity: item.quantity || 1,
            countryId,
          };

          this.addToCart(request).subscribe({
            next() {
              processedCount++;
              if (processedCount === totalItems) {
                // All items processed, clear guest cart
                localStorage.removeItem('guestCart');
                observer.next();
                observer.complete();
              }
            },
            error(error) {
              console.error('Failed to transfer guest cart item:', error);
              processedCount++;
              if (processedCount === totalItems) {
                // All items processed (some may have failed), clear guest cart anyway
                localStorage.removeItem('guestCart');
                observer.next();
                observer.complete();
              }
            },
          });
        });
      } catch (error) {
        console.error('Failed to parse guest cart data:', error);
        observer.error(error);
      }
    });
  }
}
