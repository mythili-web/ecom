import { Component, OnInit, HostListener, OnDestroy } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router, NavigationEnd } from '@angular/router';
import { filter } from 'rxjs/operators';
import { AUTH_ROUTES } from 'app/config/ecom.constants';
import { TranslateService } from '@ngx-translate/core';
import { Subject, debounceTime, distinctUntilChanged } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { IconProp } from '@fortawesome/fontawesome-svg-core';

import { Account } from 'app/core/auth/account.model';
import { AccountService } from 'app/core/auth/account.service';
import { StateStorageService } from 'app/core/auth/state-storage.service';
import { LoginService } from 'app/login/login.service';
import { ECOMMERCE_ROUTES, COMPANY_INFO, VENDOR_ROUTE_PREFIX } from 'app/config/ecom.constants';
import { SIGN_UP_ROUTES } from 'app/auth/sign-up/sign-up.constants';
import { EcomLayoutService } from '../ecom-layout.service';
import { UserCartService, CartDTO } from 'app/shared/cart/user-cart.service';
import { SearchService } from 'app/shared/search/search.service';

@Component({
  selector: 'sys-ecom-header',
  templateUrl: './ecom-header.component.html',
  styleUrls: ['./ecom-header.component.scss'],
})
export class EcomHeaderComponent implements OnInit, OnDestroy {
  account: Account | null = null;
  isScrolled = false;
  isMobileMenuOpen = false;
  cartItemsCount = 0;
  wishlistItemsCount = 0;
  isPaymentRoute = false; // Track if current route is payment
  private destroy$ = new Subject<void>();
  // Listener reference so we can remove it on destroy
  private storageListener: ((e: StorageEvent) => void) | null = null;

  // Search functionality
  searchQuery = '';
  searchSuggestions: string[] = [];
  showSuggestions = false;
  private searchSubject = new Subject<string>();

  // Constants
  readonly ROUTES = { ...ECOMMERCE_ROUTES, ...SIGN_UP_ROUTES };
  readonly COMPANY_INFO = COMPANY_INFO;

  // Navigation items
  mainNavigationItems: any[] = [];
  categories: any[] = [];

  userMenuItems = [
    // Use the registered PROFILE route first (app-routing registers 'profile' path).
    { label: 'Profile', route: this.ROUTES.PROFILE || this.ROUTES.MYPROFILE || this.ROUTES.USER_PROFILE, icon: 'user' as IconProp },
    { label: 'Manage Addresses', route: this.ROUTES.USER_ADDRESSES, icon: 'map-pin' as IconProp },
    { label: 'My Orders', route: this.ROUTES.USER_ORDERS, icon: 'box' as IconProp },
    { label: 'My WishList', route: this.ROUTES.WISHLIST, icon: 'heart' as IconProp },
    { label: 'SignOut', route: '', icon: 'sign-out-alt' as IconProp },
  ];

  constructor(
    private accountService: AccountService,
    private loginService: LoginService,
    private router: Router,
    private translateService: TranslateService,
    private ecomLayoutService: EcomLayoutService,
    private userCartService: UserCartService,
    private http: HttpClient,
    private stateStorageService: StateStorageService,
    private searchService: SearchService
  ) {}

  ngOnInit(): void {
    this.accountService
      .getAuthenticationState()
      .pipe(takeUntil(this.destroy$))
      .subscribe(account => {
        this.account = account;
        // If user logged in, remove guest storage listener (if any) and refresh cart summary
        if (this.account && !this.isVendorRoute()) {
          if (this.storageListener) {
            window.removeEventListener('storage', this.storageListener);
            this.storageListener = null;
          }

          this.userCartService
            .getCartSummary()
            .pipe(takeUntil(this.destroy$))
            .subscribe(
              (summary: CartDTO) => {
                const count = summary.totalItems || 0;
                this.ecomLayoutService.updateCartItemsCount(count);
              },
              (err: any) => {
                console.error('Failed to refresh cart after login:', err);
              }
            );

          // Fetch wishlist count for authenticated user
          this.fetchWishlistCount();
        } else {
          // When user logs out or is unauthenticated, or in vendor route, hydrate guest cart from localStorage and listen for changes
          try {
            const cartData = localStorage.getItem('guestCart');
            if (cartData) {
              const guestCart = JSON.parse(cartData);
              // For guest users show product count (number of distinct products) not sum of quantities
              const productCount = Array.isArray(guestCart) ? guestCart.length : 0;
              this.ecomLayoutService.updateCartItemsCount(productCount);
            } else {
              this.ecomLayoutService.updateCartItemsCount(0);
            }
          } catch (err) {
            console.error('Failed to parse guestCart from localStorage on auth change:', err);
          }

          // Attach storage listener if not already attached
          if (!this.storageListener) {
            this.storageListener = (event: StorageEvent) => {
              if (event.key === 'guestCart') {
                try {
                  const newVal = event.newValue;
                  const guestCart = newVal ? JSON.parse(newVal) : [];
                  // Always use product count (array length) for guest cart
                  const productCount = Array.isArray(guestCart) ? guestCart.length : 0;
                  this.ecomLayoutService.updateCartItemsCount(productCount);
                } catch (err) {
                  console.error('Failed to parse guestCart from storage event:', err);
                }
              }
            };
            window.addEventListener('storage', this.storageListener);
          }
        }
      });

    // Subscribe to cart and wishlist counts
    this.ecomLayoutService
      .getCartItemsCount()
      .pipe(takeUntil(this.destroy$))
      .subscribe(count => {
        this.cartItemsCount = count;
      });

    this.ecomLayoutService
      .getWishlistItemsCount()
      .pipe(takeUntil(this.destroy$))
      .subscribe(count => {
        this.wishlistItemsCount = count;
      });

    // Hydrate cart count from backend on header init so it persists across refresh
    // Only fetch cart summary if user is already authenticated and not in vendor route
    if (this.accountService.isAuthenticated() && !this.isVendorRoute()) {
      this.userCartService
        .getCartSummary()
        .pipe(takeUntil(this.destroy$))
        .subscribe(
          (summary: CartDTO) => {
            const count = summary.totalItems || 0;
            this.ecomLayoutService.updateCartItemsCount(count);
          },
          (err: any) => {
            // non-fatal: log and continue
            console.error('Failed to load cart summary:', err);
          }
        );
    }

    // If user is not authenticated, hydrate cart count from localStorage (guest cart)
    if (!this.accountService.isAuthenticated()) {
      try {
        const cartData = localStorage.getItem('guestCart');
        if (cartData) {
          const guestCart = JSON.parse(cartData);
          // Use array length to represent number of distinct items in guest cart
          const count = Array.isArray(guestCart) ? guestCart.length : 0;
          this.ecomLayoutService.updateCartItemsCount(count);
        } else {
          // Ensure header shows zero when no guest cart
          this.ecomLayoutService.updateCartItemsCount(0);
        }
      } catch (err) {
        console.error('Failed to parse guestCart from localStorage:', err);
      }

      // Listen for storage events from other tabs/windows to keep count in sync
      this.storageListener = (event: StorageEvent) => {
        if (event.key === 'guestCart') {
          try {
            const newVal = event.newValue;
            const guestCart = newVal ? JSON.parse(newVal) : [];
            const count = Array.isArray(guestCart) ? guestCart.length : 0;
            this.ecomLayoutService.updateCartItemsCount(count);
          } catch (err) {
            console.error('Failed to parse guestCart from storage event:', err);
          }
        }
      };

      window.addEventListener('storage', this.storageListener);
    }

    // Keep header in sync with cart changes (only when user is authenticated and not in vendor route)
    this.userCartService.cart$.pipe(takeUntil(this.destroy$)).subscribe((cart: CartDTO | null) => {
      if (this.accountService.isAuthenticated() && !this.isVendorRoute()) {
        const count = cart?.totalItems || 0;
        this.ecomLayoutService.updateCartItemsCount(count);
      }
    });

    // Monitor route changes to hide categories on payment page and fetch categories only on non-vendor routes
    this.router.events
      .pipe(
        filter((event): event is NavigationEnd => event instanceof NavigationEnd),
        takeUntil(this.destroy$)
      )
      .subscribe((event: NavigationEnd) => {
        this.isPaymentRoute = event.url.includes('/checkout/payment');
        // Fetch categories only if not on vendor routes
        if (!event.url.startsWith(VENDOR_ROUTE_PREFIX) && this.categories.length === 0) {
          this.http.get<any>('/api/categories/home').subscribe(res => {
            if (res && res.output) {
              this.categories = res.output;
              this.mainNavigationItems = this.categories.map((cat: any) => ({
                label: cat.name,
                icon: 'shopping-bag' as IconProp,
                children:
                  cat.subcategories?.map((sub: any) => ({
                    label: sub.name,
                    route: `/shop/category/${sub.id}`,
                  })) || [],
              }));
            }
          });
        }
      });

    // Check initial route
    this.isPaymentRoute = this.router.url.includes('/checkout/payment');

    // Setup debounced search for suggestions
    this.searchSubject.pipe(debounceTime(300), distinctUntilChanged()).subscribe(query => {
      if (query.length >= 2) {
        this.loadSearchSuggestions(query);
      } else {
        this.searchSuggestions = [];
        this.showSuggestions = false;
      }
    });

    // Fetch initial wishlist count if user is authenticated
    if (this.accountService.isAuthenticated() && !this.isVendorRoute()) {
      this.fetchWishlistCount();
    }
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
    // Clean up storage event listener if attached
    if (this.storageListener) {
      window.removeEventListener('storage', this.storageListener);
      this.storageListener = null;
    }
  }

  @HostListener('window:scroll', ['$event'])
  onWindowScroll(event: Event): void {
    this.isScrolled = window.pageYOffset > 50;
  }

  toggleMobileMenu(): void {
    this.isMobileMenuOpen = !this.isMobileMenuOpen;
  }

  closeMobileMenu(): void {
    this.isMobileMenuOpen = false;
  }

  navigateTo(route: string): void {
    this.router.navigate([route]);
    this.closeMobileMenu();
  }

  logout(): void {
    // Perform logout
    this.loginService.logout();

    // Reset header counts immediately on client side so UI reflects signed-out state
    this.ecomLayoutService.updateCartItemsCount(0);
    this.ecomLayoutService.updateWishlistItemsCount(0);

    // Navigate back to home
    this.router.navigate(['']);
  }

  goToSignin(): void {
    // Store the intended destination (viewcart) before navigating to signin
    this.stateStorageService.storeUrl(this.ROUTES.VIEWCART);
    this.router.navigate(['/signin']);
  }

  goToCart(): void {
    this.router.navigate([this.ROUTES.VIEWCART]);
  }

  goToWishlist(): void {
    this.router.navigate([this.ROUTES.WISHLIST]);
  }

  openSearch(): void {
    // Navigate to search page
    this.router.navigate(['/search']);
  }

  onSearchSubmit(event?: Event): void {
    if (event) {
      event.preventDefault();
    }

    if (this.searchQuery.trim()) {
      // Navigate to search page with query
      this.router.navigate(['/search'], {
        queryParams: { q: this.searchQuery.trim() },
      });

      // Close mobile menu if open
      this.closeMobileMenu();

      // Hide suggestions
      this.showSuggestions = false;
    }
  }

  onSearchInput(event: any): void {
    const query = event.target.value;
    this.searchQuery = query;
    this.searchSubject.next(query);
  }

  selectSuggestion(suggestion: string): void {
    this.searchQuery = suggestion;
    this.showSuggestions = false;
    this.onSearchSubmit();
  }

  hideSuggestions(): void {
    setTimeout(() => (this.showSuggestions = false), 200);
  }

  private loadSearchSuggestions(query: string): void {
    this.searchService.getSearchSuggestions(query).subscribe(suggestions => {
      this.searchSuggestions = suggestions;
      this.showSuggestions = suggestions.length > 0;
    });
  }

  private isVendorRoute(): boolean {
    return window.location.pathname.startsWith(VENDOR_ROUTE_PREFIX);
  }

  private fetchWishlistCount(): void {
    this.http.get('/api/user/wishlist-items/count').subscribe({
      next: (response: any) => {
        if (response.statusCode === 200 && response.output !== undefined) {
          const count = typeof response.output === 'number' ? response.output : 0;
          this.ecomLayoutService.updateWishlistItemsCount(count);
        } else {
          this.ecomLayoutService.updateWishlistItemsCount(0);
        }
      },
      error: (error: any) => {
        console.error('Failed to fetch wishlist count:', error);
        this.ecomLayoutService.updateWishlistItemsCount(0);
      },
    });
  }
}
