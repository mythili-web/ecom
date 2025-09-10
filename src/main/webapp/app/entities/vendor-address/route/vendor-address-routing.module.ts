import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { VendorAddressComponent } from '../list/vendor-address.component';
import { VendorAddressDetailComponent } from '../detail/vendor-address-detail.component';
import { VendorAddressUpdateComponent } from '../update/vendor-address-update.component';
import { VendorAddressRoutingResolveService } from './vendor-address-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const vendorAddressRoute: Routes = [
  {
    path: '',
    component: VendorAddressComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: VendorAddressDetailComponent,
    resolve: {
      vendorAddress: VendorAddressRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: VendorAddressUpdateComponent,
    resolve: {
      vendorAddress: VendorAddressRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: VendorAddressUpdateComponent,
    resolve: {
      vendorAddress: VendorAddressRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(vendorAddressRoute)],
  exports: [RouterModule],
})
export class VendorAddressRoutingModule {}
