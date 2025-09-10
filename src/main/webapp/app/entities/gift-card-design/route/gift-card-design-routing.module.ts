import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { GiftCardDesignComponent } from '../list/gift-card-design.component';
import { GiftCardDesignDetailComponent } from '../detail/gift-card-design-detail.component';
import { GiftCardDesignUpdateComponent } from '../update/gift-card-design-update.component';
import { GiftCardDesignRoutingResolveService } from './gift-card-design-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const giftCardDesignRoute: Routes = [
  {
    path: '',
    component: GiftCardDesignComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: GiftCardDesignDetailComponent,
    resolve: {
      giftCardDesign: GiftCardDesignRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: GiftCardDesignUpdateComponent,
    resolve: {
      giftCardDesign: GiftCardDesignRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: GiftCardDesignUpdateComponent,
    resolve: {
      giftCardDesign: GiftCardDesignRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(giftCardDesignRoute)],
  exports: [RouterModule],
})
export class GiftCardDesignRoutingModule {}
