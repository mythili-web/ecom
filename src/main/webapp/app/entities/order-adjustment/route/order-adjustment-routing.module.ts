import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { OrderAdjustmentComponent } from '../list/order-adjustment.component';
import { OrderAdjustmentDetailComponent } from '../detail/order-adjustment-detail.component';
import { OrderAdjustmentUpdateComponent } from '../update/order-adjustment-update.component';
import { OrderAdjustmentRoutingResolveService } from './order-adjustment-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const orderAdjustmentRoute: Routes = [
  {
    path: '',
    component: OrderAdjustmentComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: OrderAdjustmentDetailComponent,
    resolve: {
      orderAdjustment: OrderAdjustmentRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: OrderAdjustmentUpdateComponent,
    resolve: {
      orderAdjustment: OrderAdjustmentRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: OrderAdjustmentUpdateComponent,
    resolve: {
      orderAdjustment: OrderAdjustmentRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(orderAdjustmentRoute)],
  exports: [RouterModule],
})
export class OrderAdjustmentRoutingModule {}
