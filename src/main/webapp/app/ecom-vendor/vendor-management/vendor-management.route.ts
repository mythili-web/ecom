import { Route } from '@angular/router';
import { VendorManagementComponent } from './vendor-management.component';
import { EcomVendorDashboardComponent } from '../ecom-vendor-dashboard/ecom-vendor-dashboard.component';
import { VendorCategoryCreateComponent } from './vendor-category-create/vendor-category-create.component';

export const vendorManagementRoute: Route = {
  path: '',
  component: VendorManagementComponent,
  children: [
    {
      path: 'dashboard',
      component: EcomVendorDashboardComponent,
    },
    {
      path: 'category/create',
      component: VendorCategoryCreateComponent,
    },
    {
      path: '',
      pathMatch: 'full',
      redirectTo: 'dashboard',
    },
  ],
};
