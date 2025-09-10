import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { GiftCardTransactionComponent } from '../list/gift-card-transaction.component';
import { GiftCardTransactionDetailComponent } from '../detail/gift-card-transaction-detail.component';
import { GiftCardTransactionUpdateComponent } from '../update/gift-card-transaction-update.component';
import { GiftCardTransactionRoutingResolveService } from './gift-card-transaction-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const giftCardTransactionRoute: Routes = [
  {
    path: '',
    component: GiftCardTransactionComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: GiftCardTransactionDetailComponent,
    resolve: {
      giftCardTransaction: GiftCardTransactionRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: GiftCardTransactionUpdateComponent,
    resolve: {
      giftCardTransaction: GiftCardTransactionRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: GiftCardTransactionUpdateComponent,
    resolve: {
      giftCardTransaction: GiftCardTransactionRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(giftCardTransactionRoute)],
  exports: [RouterModule],
})
export class GiftCardTransactionRoutingModule {}
