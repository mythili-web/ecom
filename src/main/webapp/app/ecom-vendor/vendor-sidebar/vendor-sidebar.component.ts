import { Component, OnInit, OnDestroy, Input, ChangeDetectionStrategy } from '@angular/core';
import { Router } from '@angular/router';
import { Subscription } from 'rxjs';
import { IconProp } from '@fortawesome/fontawesome-svg-core';
import { SidebarService } from './sidebar.service';
import { LoginService } from 'app/login/login.service';
import { VENDOR_ROUTE_PREFIX } from 'app/config/ecom.constants';
import { VENDOR_CATEGORY_ROUTES } from 'app/ecom-vendor/ecom-vendor.constants';

interface MenuItem {
  label: string;
  icon: IconProp;
  route: string;
  children: MenuItem[];
  expanded?: boolean;
  action?: () => void;
}

@Component({
  selector: 'app-vendor-sidebar',
  templateUrl: './vendor-sidebar.component.html',
  styleUrls: ['./vendor-sidebar.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class VendorSidebarComponent implements OnInit, OnDestroy {
  private _isVisible = true;

  @Input()
  set isVisible(value: boolean) {
    this._isVisible = value;
  }

  get isVisible(): boolean {
    return this._isVisible;
  }

  isCollapsed = false;
  private subscription: Subscription = new Subscription();

  menuItems: MenuItem[] = [
    {
      label: 'Dashboard',
      icon: 'tachometer-alt',
      route: `${VENDOR_ROUTE_PREFIX}/management/dashboard`,
      children: [],
    },
    {
      label: 'Order Management',
      icon: 'shopping-cart',
      route: '/vendor/orders',
      children: [],
    },
    {
      label: 'Category Management',
      icon: 'tags',
      route: VENDOR_CATEGORY_ROUTES.MANAGEMENT,
      children: [],
    },
    {
      label: 'Inventory Management',
      icon: 'warehouse',
      route: '/vendor/inventory',
      children: [],
    },
    {
      label: 'Banner Management',
      icon: 'image',
      route: '/vendor/banners',
      children: [],
    },
    {
      label: 'Geo Management',
      icon: 'map',
      route: '/vendor/geo',
      children: [
        {
          label: 'Country',
          route: '/vendor/geo/country',
          icon: 'flag',
          children: [
            { label: 'List', route: '/vendor/geo/country', icon: 'list', children: [] },
            { label: 'Create', route: '/vendor/geo/country/create', icon: 'plus', children: [] },
          ],
        },
        {
          label: 'State',
          route: '/vendor/geo/state',
          icon: 'map-marker',
          children: [
            { label: 'List', route: '/vendor/geo/state', icon: 'list', children: [] },
            { label: 'Create', route: '/vendor/geo/state/create', icon: 'plus', children: [] },
          ],
        },
        {
          label: 'District',
          route: '/vendor/geo/district',
          icon: 'building',
          children: [
            { label: 'List', route: '/vendor/geo/district', icon: 'list', children: [] },
            { label: 'Create', route: '/vendor/geo/district/create', icon: 'plus', children: [] },
          ],
        },
      ],
    },
    {
      label: 'User Management',
      icon: 'users',
      route: '/vendor/usermanagement',
      children: [],
    },
    {
      label: 'Sign Out',
      icon: 'sign-out-alt',
      route: '',
      children: [],
      action: () => this.logout(),
    },
  ];

  constructor(private sidebarService: SidebarService, private router: Router, private loginService: LoginService) {}

  ngOnInit(): void {
    this.subscription = this.sidebarService.isCollapsed$.subscribe(isCollapsed => (this.isCollapsed = isCollapsed));
  }

  ngOnDestroy(): void {
    this.subscription.unsubscribe();
  }

  toggleSidebar(): void {
    this.sidebarService.toggleSidebar();
  }

  toggleSubmenu(item: MenuItem): void {
    item.expanded = !item.expanded;
  }

  logout(): void {
    this.loginService.logout();
    // Navigate to vendor signin page after logout
    this.router.navigate([`${VENDOR_ROUTE_PREFIX}/signin`]);
  }
}
