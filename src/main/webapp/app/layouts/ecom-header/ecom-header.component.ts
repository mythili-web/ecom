import { Component, OnInit, HostListener, OnDestroy } from '@angular/core';
import { Router } from '@angular/router';
import { AUTH_ROUTES } from 'app/config/ecom.constants';
import { TranslateService } from '@ngx-translate/core';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { IconProp } from '@fortawesome/fontawesome-svg-core';

import { Account } from 'app/core/auth/account.model';
import { AccountService } from 'app/core/auth/account.service';
import { LoginService } from 'app/login/login.service';
import { ECOMMERCE_ROUTES, COMPANY_INFO } from 'app/config/ecom.constants';
import { SIGN_UP_ROUTES } from 'app/auth/sign-up/sign-up.constants';
import { EcomLayoutService } from '../ecom-layout.service';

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
  private destroy$ = new Subject<void>();

  // Constants
  readonly ROUTES = { ...ECOMMERCE_ROUTES, ...SIGN_UP_ROUTES };
  readonly COMPANY_INFO = COMPANY_INFO;

  // Navigation items
  mainNavigationItems = [
    { label: 'Home', route: this.ROUTES.HOME, icon: 'home' as IconProp },
    {
      label: 'Shop',
      route: this.ROUTES.SHOP,
      icon: 'shopping-bag' as IconProp,
      children: [
        { label: 'All Products', route: this.ROUTES.PRODUCTS },
        { label: 'Men', route: this.ROUTES.CATEGORIES_MEN },
        { label: 'Women', route: this.ROUTES.CATEGORIES_WOMEN },
        { label: 'Electronics', route: this.ROUTES.CATEGORIES_ELECTRONICS },
        { label: 'Home & Garden', route: this.ROUTES.CATEGORIES_HOME_GARDEN },
        { label: 'Sports', route: this.ROUTES.CATEGORIES_SPORTS },
      ],
    },
    { label: 'Categories', route: this.ROUTES.CATEGORIES, icon: 'grip-horizontal' as IconProp },
    { label: 'About', route: this.ROUTES.ABOUT, icon: 'info-circle' as IconProp },
    { label: 'Contact', route: this.ROUTES.CONTACT, icon: 'phone' as IconProp },
  ];

  userMenuItems = [
    { label: 'My Profile', route: this.ROUTES.USER_PROFILE, icon: 'user' as IconProp },
    { label: 'My Orders', route: this.ROUTES.USER_ORDERS, icon: 'box' as IconProp },
    { label: 'Addresses', route: this.ROUTES.USER_ADDRESSES, icon: 'map-pin' as IconProp },
    { label: 'Settings', route: this.ROUTES.USER_SETTINGS, icon: 'cog' as IconProp },
  ];

  constructor(
    private accountService: AccountService,
    private loginService: LoginService,
    private router: Router,
    private translateService: TranslateService,
    private ecomLayoutService: EcomLayoutService
  ) {}

  ngOnInit(): void {
    this.accountService
      .getAuthenticationState()
      .pipe(takeUntil(this.destroy$))
      .subscribe(account => {
        this.account = account;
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
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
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
    this.loginService.logout();
    this.router.navigate(['']);
  }

  goToCart(): void {
    this.router.navigate([this.ROUTES.CART]);
  }

  goToWishlist(): void {
    this.router.navigate([this.ROUTES.WISHLIST]);
  }

  openSearch(): void {
    // TODO: Implement search functionality
    console.log('Search functionality to be implemented');
  }
}
