import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ReturnOrderItemComponent } from '../list/return-order-item.component';
import { ReturnOrderItemDetailComponent } from '../detail/return-order-item-detail.component';
import { ReturnOrderItemUpdateComponent } from '../update/return-order-item-update.component';
import { ReturnOrderItemRoutingResolveService } from './return-order-item-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const returnOrderItemRoute: Routes = [
  {
    path: '',
    component: ReturnOrderItemComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: ReturnOrderItemDetailComponent,
    resolve: {
      returnOrderItem: ReturnOrderItemRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: ReturnOrderItemUpdateComponent,
    resolve: {
      returnOrderItem: ReturnOrderItemRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: ReturnOrderItemUpdateComponent,
    resolve: {
      returnOrderItem: ReturnOrderItemRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(returnOrderItemRoute)],
  exports: [RouterModule],
})
export class ReturnOrderItemRoutingModule {}
