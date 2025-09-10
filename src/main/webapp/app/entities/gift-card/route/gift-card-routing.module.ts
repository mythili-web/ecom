import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { GiftCardComponent } from '../list/gift-card.component';
import { GiftCardDetailComponent } from '../detail/gift-card-detail.component';
import { GiftCardUpdateComponent } from '../update/gift-card-update.component';
import { GiftCardRoutingResolveService } from './gift-card-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const giftCardRoute: Routes = [
  {
    path: '',
    component: GiftCardComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: GiftCardDetailComponent,
    resolve: {
      giftCard: GiftCardRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: GiftCardUpdateComponent,
    resolve: {
      giftCard: GiftCardRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: GiftCardUpdateComponent,
    resolve: {
      giftCard: GiftCardRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(giftCardRoute)],
  exports: [RouterModule],
})
export class GiftCardRoutingModule {}
