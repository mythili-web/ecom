import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ReturnOrderComponent } from '../list/return-order.component';
import { ReturnOrderDetailComponent } from '../detail/return-order-detail.component';
import { ReturnOrderUpdateComponent } from '../update/return-order-update.component';
import { ReturnOrderRoutingResolveService } from './return-order-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const returnOrderRoute: Routes = [
  {
    path: '',
    component: ReturnOrderComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: ReturnOrderDetailComponent,
    resolve: {
      returnOrder: ReturnOrderRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: ReturnOrderUpdateComponent,
    resolve: {
      returnOrder: ReturnOrderRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: ReturnOrderUpdateComponent,
    resolve: {
      returnOrder: ReturnOrderRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(returnOrderRoute)],
  exports: [RouterModule],
})
export class ReturnOrderRoutingModule {}
