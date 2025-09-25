import { Route } from '@angular/router';
import { VendorManagementComponent } from './vendor-management.component';
import { EcomVendorDashboardComponent } from '../ecom-vendor-dashboard/ecom-vendor-dashboard.component';

export const vendorManagementRoute: Route = {
  path: '',
  component: VendorManagementComponent,
  children: [
    {
      path: 'dashboard',
      component: EcomVendorDashboardComponent,
    },
    {
      path: '',
      pathMatch: 'full',
      redirectTo: 'dashboard',
    },
  ],
};
