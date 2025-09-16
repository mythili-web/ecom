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
    return this.http.post<ApiResponseDTO>(`${this.API_BASE}/cart/create`, {}).pipe(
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
  updateCartItem(request: UpdateCartItemRequest): Observable<CartItemDTO> {
    return this.http.put<ApiResponseDTO>(`${this.API_BASE}/cart/update`, request).pipe(
      map(response => {
        if (response.statusCode === 200) {
          const updatedItem = response.output;
          this.refreshCartItems();
          return updatedItem;
        }
        throw new Error(response.message || 'Failed to update cart item');
      })
    );
  }

  /**
   * Delete cart item
   */
  deleteCartItem(itemId: number): Observable<void> {
    return this.http.delete<ApiResponseDTO>(`${this.API_BASE}/cart/item/${itemId}`).pipe(
      map(response => {
        if (response.statusCode === 200) {
          this.refreshCartItems();
          return;
        }
        throw new Error(response.message || 'Failed to delete cart item');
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
          const out = response.output;

          // If backend returns cart object directly
          if (out && typeof out === 'object' && !Array.isArray(out) && !out.items) {
            const cart = out as CartDTO;
            this.cartSubject.next(cart);
            return cart;
          }

          // If backend returns an object with cart and items
          if (out && typeof out === 'object' && Array.isArray(out.items)) {
            if (out.cart) {
              const cart = out.cart as CartDTO;
              this.cartSubject.next(cart);
              // also hydrate items
              this.cartItemsSubject.next(out.items as CartItemDTO[]);
              return cart;
            }
            // if there's no explicit cart, build a minimal summary
            const items = out.items as CartItemDTO[];
            this.cartItemsSubject.next(items || []);
            const cart: CartDTO = {
              id: -1,
              sessionId: '',
              createdAt: new Date().toISOString(),
              totalItems: items?.length || 0,
              totalAmount: items?.reduce((t: number, it: CartItemDTO) => t + (it.totalPrice || 0), 0),
              status: 'OPEN',
            } as unknown as CartDTO;
            this.cartSubject.next(cart);
            return cart;
          }

          // If backend returns an array (items only), compute a minimal cart summary
          if (Array.isArray(out)) {
            const items = out as CartItemDTO[];
            this.cartItemsSubject.next(items);
            const cart: CartDTO = {
              id: -1,
              sessionId: '',
              createdAt: new Date().toISOString(),
              totalItems: items.length,
              totalAmount: items.reduce((t: number, it: CartItemDTO) => t + (it.totalPrice || 0), 0),
              status: 'OPEN',
            } as unknown as CartDTO;
            this.cartSubject.next(cart);
            return cart;
          }

          throw new Error('Unexpected cart response');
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
    return this.http.delete<ApiResponseDTO>(`${this.API_BASE}/cart`).pipe(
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
    this.getCurrentCart().subscribe({
      next: cart => {
        // Cart and items are already updated via the observable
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
