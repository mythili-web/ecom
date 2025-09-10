import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { WishlistItemComponent } from '../list/wishlist-item.component';
import { WishlistItemDetailComponent } from '../detail/wishlist-item-detail.component';
import { WishlistItemUpdateComponent } from '../update/wishlist-item-update.component';
import { WishlistItemRoutingResolveService } from './wishlist-item-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const wishlistItemRoute: Routes = [
  {
    path: '',
    component: WishlistItemComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: WishlistItemDetailComponent,
    resolve: {
      wishlistItem: WishlistItemRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: WishlistItemUpdateComponent,
    resolve: {
      wishlistItem: WishlistItemRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: WishlistItemUpdateComponent,
    resolve: {
      wishlistItem: WishlistItemRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(wishlistItemRoute)],
  exports: [RouterModule],
})
export class WishlistItemRoutingModule {}
