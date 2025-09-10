import { Component, OnInit } from '@angular/core';
import { IconProp } from '@fortawesome/fontawesome-svg-core';
import { ECOMMERCE_ROUTES, SOCIAL_LINKS, COMPANY_INFO } from 'app/config/ecom.constants';

@Component({
  selector: 'sys-ecom-footer',
  templateUrl: './ecom-footer.component.html',
  styleUrls: ['./ecom-footer.component.scss'],
})
export class EcomFooterComponent implements OnInit {
  currentYear = new Date().getFullYear();

  // Constants
  readonly ROUTES = ECOMMERCE_ROUTES;
  readonly SOCIAL_LINKS = SOCIAL_LINKS;
  readonly COMPANY_INFO = COMPANY_INFO;

  // Footer menu sections
  quickLinks = [
    { label: 'About Us', route: this.ROUTES.ABOUT },
    { label: 'Contact Us', route: this.ROUTES.CONTACT },
    { label: 'FAQ', route: this.ROUTES.FAQ },
    { label: 'Shipping Info', route: this.ROUTES.SHIPPING },
    { label: 'Returns', route: this.ROUTES.RETURNS },
  ];

  customerService = [
    { label: 'My Account', route: this.ROUTES.USER_PROFILE },
    { label: 'Order History', route: this.ROUTES.USER_ORDERS },
    { label: 'Wishlist', route: this.ROUTES.WISHLIST },
    { label: 'Track Order', route: '/track-order' },
    { label: 'Help Center', route: '/help' },
  ];

  categories = [
    { label: "Men's Fashion", route: this.ROUTES.CATEGORIES_MEN },
    { label: "Women's Fashion", route: this.ROUTES.CATEGORIES_WOMEN },
    { label: 'Electronics', route: this.ROUTES.CATEGORIES_ELECTRONICS },
    { label: 'Home & Garden', route: this.ROUTES.CATEGORIES_HOME_GARDEN },
    { label: 'Sports & Outdoors', route: this.ROUTES.CATEGORIES_SPORTS },
  ];

  legalLinks = [
    { label: 'Privacy Policy', route: this.ROUTES.PRIVACY },
    { label: 'Terms of Service', route: this.ROUTES.TERMS },
    { label: 'Cookie Policy', route: '/cookies' },
    { label: 'Accessibility', route: '/accessibility' },
  ];

  socialMedia = [
    { name: 'Facebook', icon: 'home' as IconProp, url: this.SOCIAL_LINKS.FACEBOOK },
    { name: 'Twitter', icon: 'envelope' as IconProp, url: this.SOCIAL_LINKS.TWITTER },
    { name: 'Instagram', icon: 'heart' as IconProp, url: this.SOCIAL_LINKS.INSTAGRAM },
    { name: 'LinkedIn', icon: 'user' as IconProp, url: this.SOCIAL_LINKS.LINKEDIN },
    { name: 'YouTube', icon: 'star' as IconProp, url: this.SOCIAL_LINKS.YOUTUBE },
  ];

  constructor() {}

  ngOnInit(): void {
    // Any initialization logic for footer
  }

  subscribeToNewsletter(email: string): void {
    if (email && this.isValidEmail(email)) {
      // TODO: Implement newsletter subscription
      console.log('Newsletter subscription for:', email);
      // This will be connected to a newsletter microservice in the future
    }
  }

  private isValidEmail(email: string): boolean {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
  }
}
