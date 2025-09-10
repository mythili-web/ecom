import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { OrderAdjustmentHistoryComponent } from '../list/order-adjustment-history.component';
import { OrderAdjustmentHistoryDetailComponent } from '../detail/order-adjustment-history-detail.component';
import { OrderAdjustmentHistoryUpdateComponent } from '../update/order-adjustment-history-update.component';
import { OrderAdjustmentHistoryRoutingResolveService } from './order-adjustment-history-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const orderAdjustmentHistoryRoute: Routes = [
  {
    path: '',
    component: OrderAdjustmentHistoryComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: OrderAdjustmentHistoryDetailComponent,
    resolve: {
      orderAdjustmentHistory: OrderAdjustmentHistoryRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: OrderAdjustmentHistoryUpdateComponent,
    resolve: {
      orderAdjustmentHistory: OrderAdjustmentHistoryRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: OrderAdjustmentHistoryUpdateComponent,
    resolve: {
      orderAdjustmentHistory: OrderAdjustmentHistoryRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(orderAdjustmentHistoryRoute)],
  exports: [RouterModule],
})
export class OrderAdjustmentHistoryRoutingModule {}
