import { Route } from '@angular/router';
import { VendorOrdersComponent } from './vendor-orders.component';

export const vendorOrdersRoute: Route = {
  path: '',
  component: VendorOrdersComponent,
  data: {
    pageTitle: 'Vendor Orders',
  },
};
