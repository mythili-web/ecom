import { Component, OnInit, OnDestroy } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Subject, take, takeUntil } from 'rxjs';
import { Router, NavigationEnd } from '@angular/router';
import { filter } from 'rxjs/operators';
import { AccountService } from 'app/core/auth/account.service';
import { Account } from 'app/core/auth/account.model';
import { EcomLayoutService } from 'app/layouts/ecom-layout.service';
import { UserCartService, AddCartItemRequest, CartDTO } from 'app/shared/cart/user-cart.service';
import { UI_CONFIG } from 'app/config/ecom.constants';

interface WishlistItem {
  id: number;
  addedAt: string;
  product: {
    id: number;
    name: string;
    productAvailability: boolean;
    totalReviews?: number;
    basePrice: number;
    discountPrice?: number;
    currency?: string;
    mediaUrl?: string;
    averageRating?: number;
  };
}

@Component({
  selector: 'sys-ecom-wishlist',
  templateUrl: './ecom-wishlist.component.html',
  styleUrls: ['./ecom-wishlist.component.scss'],
})
export class EcomWishlistComponent implements OnInit, OnDestroy {
  account: Account | null = null;
  wishlistItems: WishlistItem[] = [];
  loading = true;
  error = '';
  private destroy$ = new Subject<void>();

  constructor(
    private http: HttpClient,
    private accountService: AccountService,
    private userCartService: UserCartService,
    private ecomLayoutService: EcomLayoutService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.accountService
      .getAuthenticationState()
      .pipe(takeUntil(this.destroy$))
      .subscribe(account => {
        this.account = account;
        if (account) {
          this.loadWishlistItems();
        } else {
          this.loading = false;
        }
      });

    // Reload wishlist items when navigating back to this route
    this.router.events
      .pipe(
        filter((event): event is NavigationEnd => event instanceof NavigationEnd),
        takeUntil(this.destroy$)
      )
      .subscribe((event: NavigationEnd) => {
        if (event.url === '/user/wishlist') {
          // Check if account is available and load items
          this.accountService
            .getAuthenticationState()
            .pipe(take(1))
            .subscribe(account => {
              this.account = account;
              if (account) {
                this.loadWishlistItems();
              } else {
                this.loading = false;
              }
            });
        }
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private loadWishlistItems(): void {
    this.loading = true;
    this.error = '';

    this.http.get('/api/user/wishlist-items').subscribe({
      next: (response: any) => {
        if (response.statusCode === 200) {
          this.wishlistItems = response.output || [];
        } else {
          this.error = response.output || 'Failed to load wishlist items';
          this.scheduleErrorClear();
        }
        this.loading = false;
      },
      error: (error: any) => {
        this.error = error.error?.output || 'Failed to load wishlist items';
        this.scheduleErrorClear();
        this.loading = false;
      },
    });
  }

  removeFromWishlist(productId: number): void {
    this.http.delete(`/api/user/wishlist-items/remove-product/${productId}`).subscribe({
      next: (response: any) => {
        if (response.statusCode === 200) {
          // Remove item from local array
          this.wishlistItems = this.wishlistItems.filter(item => item.product.id !== productId);
        } else {
          this.error = response.output || 'Failed to remove item from wishlist';
          this.scheduleErrorClear();
        }
      },
      error: (error: any) => {
        this.error = error.error?.output || 'Failed to remove item from wishlist';
        this.scheduleErrorClear();
      },
    });
  }

  addToCart(productId: number): void {
    if (this.accountService.isAuthenticated()) {
      this.addToCartAuthenticated(productId);
    } else {
      this.addToCartGuest(productId);
    }
  }

  private addToCartAuthenticated(productId: number): void {
    // Ensure product isn't already in the user's cart before calling addToCart
    this.userCartService
      .getCartItems()
      .pipe(take(1))
      .subscribe({
        next: (items: any[]) => {
          const exists = Array.isArray(items)
            ? items.some(it => (it.product && it.product.id === productId) || (it.productId && it.productId === productId))
            : false;

          if (exists) {
            this.showInfoMessage('Product already added to the cart');
            return;
          }

          const request: AddCartItemRequest = {
            productId: productId,
            quantity: 1, // Default quantity for wishlist items
            countryId: 1, // Default country ID, should be configurable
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
        error: (err: any) => {
          // If we can't read the cart for some reason, fall back to attempting to add (best-effort)
          console.error('Failed to read cart items before adding:', err);
          const request: AddCartItemRequest = {
            productId: productId,
            quantity: 1,
            countryId: 1,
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

  private addToCartGuest(productId: number): void {
    const guestCart = this.getGuestCart();
    const existingItemIndex = guestCart.findIndex((item: any) => item.productId === productId);
    if (existingItemIndex >= 0) {
      // Product already present in guest cart; show informational message and do not add again
      this.showInfoMessage('Product already added to the cart');
      return;
    }

    // Get product details from wishlist item
    const wishlistItem = this.wishlistItems.find(item => item.product.id === productId);
    if (!wishlistItem) {
      this.showErrorMessage('Product not found in wishlist');
      return;
    }

    guestCart.push({
      productId: productId,
      quantity: 1,
      product: wishlistItem.product,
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

  private getGuestCart(): any[] {
    try {
      const cartData = localStorage.getItem('guestCart');
      return cartData ? JSON.parse(cartData) : [];
    } catch (err) {
      console.error('Failed to parse guest cart from localStorage:', err);
      return [];
    }
  }

  private saveGuestCart(cart: any[]): void {
    try {
      localStorage.setItem('guestCart', JSON.stringify(cart));
    } catch (err) {
      console.error('Failed to save guest cart to localStorage:', err);
    }
  }

  private showSuccessMessage(message: string): void {
    // TODO: Implement proper toast notification
    alert(message);
  }

  private showErrorMessage(message: string): void {
    // TODO: Implement proper toast notification
    alert(message);
  }

  private showInfoMessage(message: string): void {
    // TODO: Implement proper toast notification
    alert(message);
  }

  private scheduleErrorClear(): void {
    setTimeout(() => {
      this.error = '';
    }, UI_CONFIG.ERROR_MESSAGE_TIMEOUT_SECONDS * 1000);
  }

  goToProduct(productId: number): void {
    this.router.navigate(['/product', productId]);
  }
}
