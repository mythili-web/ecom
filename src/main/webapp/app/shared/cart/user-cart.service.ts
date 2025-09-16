import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject } from 'rxjs';
import { map } from 'rxjs/operators';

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
  items?: CartItemDTO[]; // Add items array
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

  constructor(private http: HttpClient) {}

  private getCountryIdFromStorage(): number {
    // Try localStorage, then sessionStorage, then cookie, else fallback to 1
    const ls = localStorage.getItem('selectedCountryId') || localStorage.getItem('countryId');
    if (ls) {
      const v = parseInt(ls, 10);
      if (!isNaN(v)) return v;
    }
    const ss = sessionStorage.getItem('selectedCountryId') || sessionStorage.getItem('countryId');
    if (ss) {
      const v = parseInt(ss, 10);
      if (!isNaN(v)) return v;
    }
    // cookie
    const name = 'selectedCountryId=';
    const ca = document.cookie.split(';');
    for (let i = 0; i < ca.length; i++) {
      let c = ca[i].trim();
      if (c.indexOf(name) === 0) {
        const v = parseInt(c.substring(name.length), 10);
        if (!isNaN(v)) return v;
      }
    }
    return 1; // default fallback
  }

  /**
   * Convenience method: build request with countryId automatically from storage.
   */
  addProductToCart(productId: number, variantId: number | null = null, quantity: number = 1): Observable<CartDTO> {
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
    return this.http.post<ApiResponseDTO>(`${this.API_BASE}/user/cart/create`, {}).pipe(
      map(response => {
        if (response.statusCode === 200) {
          const cart = response.output;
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
    return this.http.post<ApiResponseDTO>(`${this.API_BASE}/user/cart/items`, request).pipe(
      map(response => {
        if (response.statusCode === 200) {
          const cart = response.output;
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
    return this.http.get<ApiResponseDTO>(`${this.API_BASE}/user/cart/items`).pipe(
      map(response => {
        if (response.statusCode === 200) {
          const items = response.output || [];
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
    return this.http.put<ApiResponseDTO>(`${this.API_BASE}/user/cart/items/${request.itemId}`, { quantity: request.quantity }).pipe(
      map(response => {
        if (response.statusCode === 200) {
          const updatedCart: CartDTO = response.output;
          // publish updated cart and items directly to avoid an extra GET call
          this.cartSubject.next(updatedCart);
          this.cartItemsSubject.next(updatedCart.items || []);
          return updatedCart;
        }
        throw new Error(response.message || 'Failed to update cart item');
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
          const updatedCart: CartDTO = response.output;
          // publish updated cart and items so subscribers (header/viewcart) update immediately
          this.cartSubject.next(updatedCart);
          this.cartItemsSubject.next(updatedCart.items || []);
          return updatedCart;
        }
        throw new Error(response.message || 'Failed to delete cart item');
      })
    );
  }

  /**
   * Get current user's cart
   */
  getCurrentCart(): Observable<CartDTO> {
    return this.http.get<ApiResponseDTO>(`${this.API_BASE}/user/cart`).pipe(
      map(response => {
        if (response.statusCode === 200) {
          const cart = response.output;
          this.cartSubject.next(cart);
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
    // Backend exposes current user's cart at /api/user/cart
    return this.http.get<ApiResponseDTO>(`${this.API_BASE}/user/cart`).pipe(
      map(response => {
        if (response.statusCode === 200) {
          const summary = response.output;
          this.cartSubject.next(summary);
          return summary;
        }
        throw new Error(response.message || 'Failed to get cart summary');
      })
    );
  }

  /**
   * Clear entire cart
   */
  clearCart(): Observable<void> {
    return this.http.delete<ApiResponseDTO>(`${this.API_BASE}/user/cart`).pipe(
      map(response => {
        if (response.statusCode === 200) {
          this.cartItemsSubject.next([]);
          this.cartSubject.next(null);
          return;
        }
        throw new Error(response.message || 'Failed to clear cart');
      })
    );
  }

  /**
   * Refresh cart items (helper method)
   */
  private refreshCartItems(): void {
    this.getCartItems().subscribe({
      next: items => {
        // Items are already updated via the observable
      },
      error: error => {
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
}
