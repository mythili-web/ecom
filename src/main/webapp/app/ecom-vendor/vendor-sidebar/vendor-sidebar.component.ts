import { Component, OnInit, OnDestroy } from '@angular/core';
import { Subscription } from 'rxjs';
import { IconProp } from '@fortawesome/fontawesome-svg-core';
import { SidebarService } from './sidebar.service';

interface MenuItem {
  label: string;
  icon: IconProp;
  route: string;
  children: MenuItem[];
  expanded?: boolean;
}

@Component({
  selector: 'app-vendor-sidebar',
  templateUrl: './vendor-sidebar.component.html',
  styleUrls: ['./vendor-sidebar.component.scss'],
})
export class VendorSidebarComponent implements OnInit, OnDestroy {
  isCollapsed = false;
  private subscription: Subscription = new Subscription();

  menuItems: MenuItem[] = [
    {
      label: 'Dashboard',
      icon: 'tachometer-alt',
      route: '/vendor/dashboard',
      children: [],
    },
    {
      label: 'Products',
      icon: 'box',
      route: '/vendor/products',
      children: [
        { label: 'All Products', route: '/vendor/products', icon: 'box', children: [] },
        { label: 'Add Product', route: '/vendor/products/add', icon: 'plus', children: [] },
        { label: 'Categories', route: '/vendor/categories', icon: 'tags', children: [] },
      ],
    },
    {
      label: 'Orders',
      icon: 'shopping-cart',
      route: '/vendor/orders',
      children: [
        { label: 'All Orders', route: '/vendor/orders', icon: 'shopping-cart', children: [] },
        { label: 'Pending', route: '/vendor/orders/pending', icon: 'clock', children: [] },
        { label: 'Completed', route: '/vendor/orders/completed', icon: 'check', children: [] },
      ],
    },
    {
      label: 'Inventory',
      icon: 'warehouse',
      route: '/vendor/inventory',
      children: [],
    },
    {
      label: 'Reports',
      icon: 'chart-bar',
      route: '/vendor/reports',
      children: [
        { label: 'Sales Report', route: '/vendor/reports/sales', icon: 'chart-line', children: [] },
        { label: 'Inventory Report', route: '/vendor/reports/inventory', icon: 'chart-pie', children: [] },
      ],
    },
    {
      label: 'Settings',
      icon: 'cog',
      route: '/vendor/settings',
      children: [],
    },
  ];

  constructor(private sidebarService: SidebarService) {}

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
}
