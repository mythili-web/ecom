import { Route } from '@angular/router';
import { VendorManagementComponent } from './vendor-management.component';
import { EcomVendorDashboardComponent } from '../ecom-vendor-dashboard/ecom-vendor-dashboard.component';
import { VendorCategoryCreateComponent } from './vendor-category-create/vendor-category-create.component';
import { EcomVendorCategoryListComponent } from './ecom-vendor-category-list/ecom-vendor-category-list.component';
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
      path: 'category/list',
      component: EcomVendorCategoryListComponent,
    },
    {
      path: 'category/create',
      component: VendorCategoryCreateComponent,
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
