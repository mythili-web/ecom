import { Route } from '@angular/router';
import { VendorManagementComponent } from './vendor-management.component';
import { EcomVendorDashboardComponent } from '../ecom-vendor-dashboard/ecom-vendor-dashboard.component';
import { EcomVendorCategoryManagementComponent } from './ecom-vendor-category-management/ecom-vendor-category-management.component';
import { Authority } from 'app/config/authority.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

export const vendorManagementRoute: Route = {
  path: '',
  component: VendorManagementComponent,
  children: [
    {
      path: 'dashboard',
      component: EcomVendorDashboardComponent,
    },
    {
      path: 'category',
      component: EcomVendorCategoryManagementComponent,
      data: {
        authorities: [Authority.ADMIN],
      },
      canActivate: [UserRouteAccessService],
    },
    {
      path: '',
      pathMatch: 'full',
      redirectTo: 'dashboard',
    },
  ],
};
