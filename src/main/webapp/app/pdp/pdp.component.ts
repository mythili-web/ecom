import { Component, OnInit, OnDestroy } from '@angular/core';
import { take } from 'rxjs/operators';
import { Subscription } from 'rxjs';
import { ActivatedRoute, Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { PDP_CONSTANTS } from './pdp.constants';
import { AccountService } from 'app/core/auth/account.service';
import { EcomLayoutService } from 'app/layouts/ecom-layout.service';
import { UserCartService, AddCartItemRequest, CartDTO } from 'app/shared/cart/user-cart.service';
import { ErrorService } from 'app/core/error/error.service';

@Component({
  selector: 'app-pdp',
  templateUrl: './pdp.component.html',
  styleUrls: ['./pdp.component.scss'],
})
export class PdpComponent implements OnInit, OnDestroy {
  getEmbedUrl(url: string): string {
    // If YouTube URL, convert to embed format
    const ytMatch = url.match(/(?:youtube\.com\/watch\?v=|youtu\.be\/)([\w-]+)/);
    if (ytMatch) {
      return `https://www.youtube.com/embed/${ytMatch[1]}`;
    }
    return url;
  }
  productId: string | null = null;
  countryId: string | null = null;
  product: any = null;
  mediaList: any[] = [];
  selectedMediaIndex = 0;
  thumbnailStart = 0;
  thumbnailVisibleCount: number = PDP_CONSTANTS.THUMBNAIL_VISIBLE_COUNT;
  loading = true;
  error = '';
  productNotFound = false;
  globalHttpError: { status?: number; message?: string } | null = null;
  private globalErrorSubscription?: Subscription;
  selectedQuantity: number = PDP_CONSTANTS.DEFAULT_QUANTITY;
  actionMessage: string | null = null;
  actionMessageType: 'success' | 'error' | 'info' | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private http: HttpClient,
    public accountService: AccountService,
    private ecomLayoutService: EcomLayoutService,
    private userCartService: UserCartService,
    private errorService: ErrorService
  ) {}

  ngOnInit(): void {
    // subscribe to global backend/network errors
    this.globalErrorSubscription = this.errorService.getGlobalError().subscribe(err => {
      this.globalHttpError = err as any;
    });
    this.productId = this.route.snapshot.paramMap.get('productId');
    this.countryId = localStorage.getItem(PDP_CONSTANTS.LOCAL_STORAGE_COUNTRY_ID) || null;
    if (!this.countryId) {
      // fallback to cookie/session if needed
      this.countryId = this.getCountryIdFromCookieOrSession();
    }
    if (this.productId && this.countryId) {
      this.fetchProductDetails();
    } else {
      this.error = 'Product or Country not found.';
      this.loading = false;
    }
  }

  ngOnDestroy(): void {
    if (this.globalErrorSubscription) {
      this.globalErrorSubscription.unsubscribe();
      this.globalErrorSubscription = undefined;
    }
  }

  fetchProductDetails(): void {
    this.loading = true;
    this.productNotFound = false;
    this.error = '';
    this.http.get(`${PDP_CONSTANTS.API_URL}?productId=${this.productId}&countryId=${this.countryId}`).subscribe({
      next: (res: any) => {
        // normalize status code (may be number or string)
        const bodyStatus = res && (res.statusCode ?? res.status);
        const statusCode = bodyStatus !== undefined && bodyStatus !== null ? Number(bodyStatus) : null;
        const output = res && (res.output ?? res.message);

        if (statusCode === PDP_CONSTANTS.SUCCESS_STATUS_CODE || statusCode === 200 || (res && !bodyStatus && res.output)) {
          // success
          this.productNotFound = false;
          this.error = '';
          this.product = res.output;
          this.prepareMediaList();
        } else if (
          statusCode === 404 ||
          (typeof output === 'string' && output.toLowerCase().includes('no data found')) ||
          (res && String(res.message).toLowerCase().includes('failure') && String(output).toLowerCase().includes('no data'))
        ) {
          // product not found
          this.productNotFound = true;
          this.error = '';
          this.product = null;
          this.mediaList = [];
        } else {
          this.productNotFound = false;
          this.error = (res && (res.message || res.output)) || 'Error fetching product details.';
        }
        this.loading = false;
      },
      error: (err: any) => {
        // If server returned HTTP 404 or body indicates not found, show Product Not Found
        const statusCodeFromBody = err && err.error && err.error.statusCode ? err.error.statusCode : null;
        const outputFromBody = err && err.error && err.error.output ? err.error.output : null;
        if (err && (err.status === 404 || statusCodeFromBody === 404 || outputFromBody === 'No data found')) {
          this.productNotFound = true;
          this.error = '';
        } else {
          // log full error for debugging
          console.error('Product details fetch error:', err);
          // If a global backend error exists, do not show the raw http failure string
          const globalErr = this.errorService.getCurrentError();
          if (globalErr) {
            this.error = 'Error fetching product details.'; // generic, user-friendly
          } else {
            this.error = (err && err.error && err.error.message) || err.message || 'Error fetching product details.';
          }
          this.productNotFound = false;
        }
        this.loading = false;
      },
    });
  }

  prepareMediaList(): void {
    if (this.product && this.product.media) {
      this.mediaList = this.product.media.filter((m: any) => m.mediaType === 'IMAGE' || m.mediaType === 'VIDEO');
      const mainIdx = this.mediaList.findIndex((m: any) => m.isMain);
      this.selectedMediaIndex = mainIdx >= 0 ? mainIdx : 0;
    } else {
      this.mediaList = [];
      this.selectedMediaIndex = 0;
    }
    this.thumbnailStart = 0;
  }

  selectMedia(idx: number): void {
    this.selectedMediaIndex = idx;
  }

  scrollThumbnails(direction: 'up' | 'down'): void {
    if (direction === 'up' && this.thumbnailStart > 0) {
      this.thumbnailStart--;
    } else if (direction === 'down' && this.thumbnailStart + this.thumbnailVisibleCount < this.mediaList.length) {
      this.thumbnailStart++;
    }
  }

  getCountryIdFromCookieOrSession(): string | null {
    // Try sessionStorage
    const sessionCountryId = sessionStorage.getItem(PDP_CONSTANTS.SESSION_STORAGE_COUNTRY_ID);
    if (sessionCountryId) {
      return sessionCountryId;
    }

    // Try cookie
    const cookieCountryId = this.getCookie(PDP_CONSTANTS.COOKIE_COUNTRY_ID);
    if (cookieCountryId) {
      return cookieCountryId;
    }

    // Default fallback - you can set a default country ID
    return PDP_CONSTANTS.DEFAULT_COUNTRY_ID.toString() || null;
  }

  private getCookie(name: string): string | null {
    const value = `; ${document.cookie}`;
    const parts = value.split(`; ${name}=`);
    if (parts.length === 2) {
      return parts.pop()?.split(';').shift() || null;
    }
    return null;
  }

  addToCart(): void {
    if (!this.product) {
      return;
    }

    if (this.accountService.isAuthenticated()) {
      this.addToCartAuthenticated();
    } else {
      this.addToCartGuest();
    }
  }

  private addToCartAuthenticated(): void {
    // Ensure product isn't already in the user's cart before calling addToCart
    this.userCartService
      .getCartItems()
      .pipe(take(1))
      .subscribe({
        next: (items: any[]) => {
          const exists = Array.isArray(items)
            ? items.some(it => (it.product && it.product.id === this.product.id) || (it.productId && it.productId === this.product.id))
            : false;

          if (exists) {
            this.showInfoMessage('Product already added to the cart');
            return;
          }

          const request: AddCartItemRequest = {
            productId: this.product.id,
            quantity: this.selectedQuantity,
            countryId: parseInt(this.countryId!, 10),
          };

          this.userCartService.addToCart(request).subscribe({
            next: (cart: CartDTO) => {
              // Cart count will be updated automatically through the cart subject subscription in header
              this.showSuccessMessage('Product added to cart successfully!');
              console.log('Product added to cart successfully:', cart);
            },
            error: (error: any) => {
              this.showErrorMessage(error.message || 'Failed to add product to cart');
              console.error('Error adding product to cart:', error);
            },
          });
        },
        error: (err: any) => {
          // If we can't read the cart for some reason, fall back to attempting to add (best-effort)
          console.error('Failed to read cart items before adding:', err);
          const request: AddCartItemRequest = {
            productId: this.product.id,
            quantity: this.selectedQuantity,
            countryId: parseInt(this.countryId!, 10),
          };
          this.userCartService.addToCart(request).subscribe({
            next: (cart: CartDTO) => {
              this.showSuccessMessage('Product added to cart successfully!');
              console.log('Product added to cart successfully:', cart);
            },
            error: (error: any) => {
              this.showErrorMessage(error.message || 'Failed to add product to cart');
              console.error('Error adding product to cart:', error);
            },
          });
        },
      });
  }

  private addToCartGuest(): void {
    const guestCart = this.getGuestCart();
    const existingItemIndex = guestCart.findIndex((item: any) => item.productId === this.product.id);
    if (existingItemIndex >= 0) {
      // Product already present in guest cart; show informational message and do not add again
      this.showInfoMessage('Product already added to the cart');
      return;
    }

    guestCart.push({
      productId: this.product.id,
      quantity: this.selectedQuantity,
      product: this.product,
      addedAt: new Date().toISOString(),
    });

    this.saveGuestCart(guestCart);
    // Update cart count using product count (array length) for guest users
    const productCount = Array.isArray(guestCart) ? guestCart.length : 0;
    this.ecomLayoutService.updateCartItemsCount(productCount);
    // Show same success message as authenticated flow
    this.showSuccessMessage('Product added to cart successfully!');
    console.log('Product added to guest cart');
  }

  addToWishlist(): void {
    if (!this.product) {
      return;
    }

    if (!this.accountService.isAuthenticated()) {
      this.showErrorMessage('Please login to add items to wishlist');
      return;
    }

    this.http.post(`/api/user/wishlist-items/add-product?productId=${this.product.id}`, {}).subscribe({
      next: (response: any) => {
        if (response.statusCode === 200) {
          this.showSuccessMessage('Product added to wishlist successfully!');
          // Update wishlist count in header
          const currentCount = this.ecomLayoutService.getCurrentWishlistItemsCount();
          this.ecomLayoutService.updateWishlistItemsCount(currentCount + 1);
          console.log('Product added to wishlist successfully:', response);
        } else {
          this.showErrorMessage(response.output || 'Failed to add product to wishlist');
        }
      },
      error: (error: any) => {
        if (error.status === 400 && error.error?.output === 'Product already in wishlist') {
          this.showInfoMessage('Product already in your wishlist');
        } else {
          this.showErrorMessage(error.error?.output || 'Failed to add product to wishlist');
          console.error('Error adding product to wishlist:', error);
        }
      },
    });
  }

  private getGuestCart(): any[] {
    const cartData = localStorage.getItem(PDP_CONSTANTS.LOCAL_STORAGE_GUEST_CART);
    return cartData ? JSON.parse(cartData) : [];
  }

  private saveGuestCart(cart: any[]): void {
    localStorage.setItem(PDP_CONSTANTS.LOCAL_STORAGE_GUEST_CART, JSON.stringify(cart));
  }

  increaseQuantity(): void {
    if (this.selectedQuantity < 99) {
      // Max quantity limit
      this.selectedQuantity++;
    }
  }

  decreaseQuantity(): void {
    if (this.selectedQuantity > 1) {
      this.selectedQuantity--;
    }
  }

  onQuantityChange(value: string): void {
    const quantity = parseInt(value, 10);
    if (!isNaN(quantity) && quantity >= 1 && quantity <= 99) {
      this.selectedQuantity = quantity;
    } else {
      this.selectedQuantity = PDP_CONSTANTS.DEFAULT_QUANTITY;
    }
  }

  private showSuccessMessage(message: string): void {
    this.actionMessage = message;
    this.actionMessageType = 'success';
    // auto-hide after 4s
    setTimeout(() => {
      this.clearActionMessage();
    }, 4000);
  }

  private showInfoMessage(message: string): void {
    // Use dedicated 'info' message type so templates can style it differently
    this.actionMessage = message;
    this.actionMessageType = 'info';
    setTimeout(() => {
      this.clearActionMessage();
    }, 4000);
  }

  private showErrorMessage(_message?: string): void {
    // Always show a generic message for errors as requested
    this.actionMessage = 'Something went wrong. Please try again.';
    this.actionMessageType = 'error';
    setTimeout(() => {
      this.clearActionMessage();
    }, 6000);
  }

  private clearActionMessage(): void {
    this.actionMessage = null;
    this.actionMessageType = null;
  }

  getStarsArray(rating: number): number[] {
    return Array(PDP_CONSTANTS.STAR_COUNT)
      .fill(0)
      .map((_, i) => (i < Math.round(rating) ? 1 : 0));
  }
}
