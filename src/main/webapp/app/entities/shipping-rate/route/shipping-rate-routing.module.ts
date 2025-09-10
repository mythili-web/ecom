import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ShippingRateComponent } from '../list/shipping-rate.component';
import { ShippingRateDetailComponent } from '../detail/shipping-rate-detail.component';
import { ShippingRateUpdateComponent } from '../update/shipping-rate-update.component';
import { ShippingRateRoutingResolveService } from './shipping-rate-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const shippingRateRoute: Routes = [
  {
    path: '',
    component: ShippingRateComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: ShippingRateDetailComponent,
    resolve: {
      shippingRate: ShippingRateRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: ShippingRateUpdateComponent,
    resolve: {
      shippingRate: ShippingRateRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: ShippingRateUpdateComponent,
    resolve: {
      shippingRate: ShippingRateRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(shippingRateRoute)],
  exports: [RouterModule],
})
export class ShippingRateRoutingModule {}
