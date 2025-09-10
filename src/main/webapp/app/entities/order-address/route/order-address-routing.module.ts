import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { OrderAddressComponent } from '../list/order-address.component';
import { OrderAddressDetailComponent } from '../detail/order-address-detail.component';
import { OrderAddressUpdateComponent } from '../update/order-address-update.component';
import { OrderAddressRoutingResolveService } from './order-address-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const orderAddressRoute: Routes = [
  {
    path: '',
    component: OrderAddressComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: OrderAddressDetailComponent,
    resolve: {
      orderAddress: OrderAddressRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: OrderAddressUpdateComponent,
    resolve: {
      orderAddress: OrderAddressRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: OrderAddressUpdateComponent,
    resolve: {
      orderAddress: OrderAddressRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(orderAddressRoute)],
  exports: [RouterModule],
})
export class OrderAddressRoutingModule {}
