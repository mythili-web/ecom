import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ShippingMethodComponent } from '../list/shipping-method.component';
import { ShippingMethodDetailComponent } from '../detail/shipping-method-detail.component';
import { ShippingMethodUpdateComponent } from '../update/shipping-method-update.component';
import { ShippingMethodRoutingResolveService } from './shipping-method-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const shippingMethodRoute: Routes = [
  {
    path: '',
    component: ShippingMethodComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: ShippingMethodDetailComponent,
    resolve: {
      shippingMethod: ShippingMethodRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: ShippingMethodUpdateComponent,
    resolve: {
      shippingMethod: ShippingMethodRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: ShippingMethodUpdateComponent,
    resolve: {
      shippingMethod: ShippingMethodRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(shippingMethodRoute)],
  exports: [RouterModule],
})
export class ShippingMethodRoutingModule {}
