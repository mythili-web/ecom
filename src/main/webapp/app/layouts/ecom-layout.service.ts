import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { Router } from '@angular/router';
import { FEATURE_FLAGS } from 'app/config/ecom.constants';

@Injectable({
  providedIn: 'root',
})
export class EcomLayoutService {
  private isAdminModeSubject = new BehaviorSubject<boolean>(false);
  public isAdminMode$ = this.isAdminModeSubject.asObservable();

  private cartItemsCountSubject = new BehaviorSubject<number>(0);
  public cartItemsCount$ = this.cartItemsCountSubject.asObservable();

  private wishlistItemsCountSubject = new BehaviorSubject<number>(0);
  public wishlistItemsCount$ = this.wishlistItemsCountSubject.asObservable();

  constructor(private router: Router) {
    // Initialize admin mode based on current route
    this.initializeAdminMode();
  }

  private initializeAdminMode(): void {
    const isAdminRoute = this.router.url.startsWith('/admin');
    this.setAdminMode(isAdminRoute);

    // Listen to route changes
    this.router.events.subscribe(() => {
      const currentIsAdminRoute = this.router.url.startsWith('/admin');
      if (currentIsAdminRoute !== this.isAdminModeSubject.value) {
        this.setAdminMode(currentIsAdminRoute);
      }
    });
  }

  public setAdminMode(isAdmin: boolean): void {
    this.isAdminModeSubject.next(isAdmin);

    // Add/remove body class for styling
    if (isAdmin) {
      document.body.classList.add('admin-route');
    } else {
      document.body.classList.remove('admin-route');
    }
  }

  public toggleAdminMode(): void {
    const currentMode = this.isAdminModeSubject.value;
    this.setAdminMode(!currentMode);

    // Navigate to appropriate route
    if (!currentMode) {
      this.router.navigate(['/admin']);
    } else {
      this.router.navigate(['/']);
    }
  }

  public isAdminMode(): boolean {
    return this.isAdminModeSubject.value;
  }

  // Cart functionality (for future microservices)
  public updateCartItemsCount(count: number): void {
    this.cartItemsCountSubject.next(count);
  }

  public getCartItemsCount(): Observable<number> {
    return this.cartItemsCount$;
  }

  public addToCart(productId: string, quantity = 1): void {
    if (FEATURE_FLAGS.USE_MICROSERVICES_CART) {
      // TODO: Call cart microservice
      console.log('Adding to cart via microservice:', { productId, quantity });
    } else {
      // TODO: Use local cart service
      console.log('Adding to cart locally:', { productId, quantity });
      // Simulate adding item
      const currentCount = this.cartItemsCountSubject.value;
      this.updateCartItemsCount(currentCount + quantity);
    }
  }

  // Wishlist functionality (for future microservices)
  public updateWishlistItemsCount(count: number): void {
    this.wishlistItemsCountSubject.next(count);
  }

  public getWishlistItemsCount(): Observable<number> {
    return this.wishlistItemsCount$;
  }

  public getCurrentWishlistItemsCount(): number {
    return this.wishlistItemsCountSubject.value;
  }

  public addToWishlist(productId: string): void {
    if (FEATURE_FLAGS.ENABLE_WISHLIST) {
      // TODO: Implement wishlist functionality
      console.log('Adding to wishlist:', productId);
      // Simulate adding item
      const currentCount = this.wishlistItemsCountSubject.value;
      this.updateWishlistItemsCount(currentCount + 1);
    }
  }

  public removeFromWishlist(productId: string): void {
    if (FEATURE_FLAGS.ENABLE_WISHLIST) {
      // TODO: Implement wishlist functionality
      console.log('Removing from wishlist:', productId);
      // Simulate removing item
      const currentCount = this.wishlistItemsCountSubject.value;
      this.updateWishlistItemsCount(Math.max(0, currentCount - 1));
    }
  }

  // Feature flag helpers
  public isFeatureEnabled(feature: keyof typeof FEATURE_FLAGS): boolean {
    return FEATURE_FLAGS[feature];
  }

  // Utility methods for microservices migration
  public shouldUseMicroservice(service: 'products' | 'cart' | 'orders' | 'users'): boolean {
    switch (service) {
      case 'products':
        return FEATURE_FLAGS.USE_MICROSERVICES_PRODUCTS;
      case 'cart':
        return FEATURE_FLAGS.USE_MICROSERVICES_CART;
      case 'orders':
        return FEATURE_FLAGS.USE_MICROSERVICES_ORDERS;
      case 'users':
        return FEATURE_FLAGS.USE_MICROSERVICES_USERS;
      default:
        return false;
    }
  }
}
