import { Component, OnInit, OnDestroy } from '@angular/core';
import { CountryService } from './country.service';
import { COUNTRY_NAME } from './home.constants';
import { SessionStorageService } from 'ngx-webstorage';
import { Router } from '@angular/router';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

import { AccountService } from 'app/core/auth/account.service';
import { Account } from 'app/core/auth/account.model';
import { ECOMMERCE_ROUTES } from 'app/config/ecom.constants';
import { BannerService } from 'app/entities/banner/service/banner.service';
import { IBanner } from 'app/entities/banner/banner.model';
import { BannerPosition } from 'app/entities/enumerations/banner-position.model';

interface FeaturedCategory {
  id: number;
  name: string;
  description: string;
  image: string;
}

interface FeaturedProduct {
  id: number;
  name: string;
  price: number;
  image: string;
}

@Component({
  selector: 'sys-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss'],
})
export class HomeComponent implements OnInit, OnDestroy {
  account: Account | null = null;
  private readonly destroy$ = new Subject<void>();

  // Banner properties
  heroBanner: IBanner | null = null;
  secondaryBanners: IBanner[] = [];

  // Newsletter
  newsletterEmail = '';

  // Featured content
  featuredCategories: FeaturedCategory[] = [
    {
      id: 1,
      name: 'Electronics',
      description: 'Latest gadgets and tech',
      image: '/content/images/categories/electronics.jpg',
    },
    {
      id: 2,
      name: 'Fashion',
      description: 'Trendy clothing and accessories',
      image: '/content/images/categories/fashion.jpg',
    },
    {
      id: 3,
      name: 'Home & Kitchen',
      description: 'Everything for your home',
      image: '/content/images/categories/home.jpg',
    },
  ];

  featuredProducts: FeaturedProduct[] = [
    {
      id: 1,
      name: 'Wireless Headphones',
      price: 199.99,
      image: '/content/images/products/headphones.jpg',
    },
    {
      id: 2,
      name: 'Smart Watch',
      price: 299.99,
      image: '/content/images/products/smartwatch.jpg',
    },
    {
      id: 3,
      name: 'Laptop',
      price: 999.99,
      image: '/content/images/products/laptop.jpg',
    },
    {
      id: 4,
      name: 'Smartphone',
      price: 699.99,
      image: '/content/images/products/smartphone.jpg',
    },
  ];

  constructor(
    private accountService: AccountService,
    private router: Router,
    private countryService: CountryService,
    private sessionStorage: SessionStorageService,
    private bannerService: BannerService
  ) {}

  ngOnInit(): void {
    this.accountService
      .getAuthenticationState()
      .pipe(takeUntil(this.destroy$))
      .subscribe(account => (this.account = account));

    // Call country-id-by-name API and store countryId in sessionStorage
    this.countryService.getCountryIdByName(COUNTRY_NAME).subscribe({
      next: res => {
        // Store countryId using the 'output' property from API response
        const countryId = res.output;
        this.sessionStorage.store('countryId', countryId);
        window.localStorage.setItem('countryId', countryId.toString());
        document.cookie = `countryId=${countryId.toString()}; path=/; SameSite=Strict`;
      },
      error: () => {
        // handle error if needed
      },
    });

    // Load homepage banners
    this.loadHomePageBanners();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  login(): void {
    this.router.navigate([ECOMMERCE_ROUTES.LOGIN]);
  }

  private loadHomePageBanners(): void {
    // Load hero banner
    this.bannerService
      .query({
        'position.equals': BannerPosition.HOME_HERO,
        'isActive.equals': true,
        size: 1,
        sort: ['priority,asc'],
      })
      .subscribe({
        next: response => {
          if (response.body && response.body.length > 0) {
            this.heroBanner = response.body[0];
          }
        },
        error: error => {
          console.error('Error loading hero banner:', error);
        },
      });

    // Load secondary banners
    this.bannerService
      .query({
        'position.equals': BannerPosition.HOME_SECONDARY,
        'isActive.equals': true,
        size: 4,
        sort: ['priority,asc'],
      })
      .subscribe({
        next: response => {
          this.secondaryBanners = response.body || [];
        },
        error: error => {
          console.error('Error loading secondary banners:', error);
        },
      });
  }

  trackByBannerId(index: number, banner: IBanner): number {
    return banner.id;
  }

  getLinkText(banner: IBanner): string {
    if (banner.linkType === 'CATEGORY') {
      return 'Shop Category';
    } else if (banner.linkType === 'PRODUCT') {
      return 'View Product';
    } else {
      return 'Learn More';
    }
  }

  addToCart(product: FeaturedProduct): void {
    // TODO: Implement add to cart functionality
    console.log('Adding to cart:', product);
  }

  subscribeNewsletter(): void {
    if (this.newsletterEmail) {
      // TODO: Implement newsletter subscription
      console.log('Subscribing email:', this.newsletterEmail);
      this.newsletterEmail = '';
    }
  }
}
