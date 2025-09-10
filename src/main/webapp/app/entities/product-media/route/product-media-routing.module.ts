import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ProductMediaComponent } from '../list/product-media.component';
import { ProductMediaDetailComponent } from '../detail/product-media-detail.component';
import { ProductMediaUpdateComponent } from '../update/product-media-update.component';
import { ProductMediaRoutingResolveService } from './product-media-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const productMediaRoute: Routes = [
  {
    path: '',
    component: ProductMediaComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: ProductMediaDetailComponent,
    resolve: {
      productMedia: ProductMediaRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: ProductMediaUpdateComponent,
    resolve: {
      productMedia: ProductMediaRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: ProductMediaUpdateComponent,
    resolve: {
      productMedia: ProductMediaRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(productMediaRoute)],
  exports: [RouterModule],
})
export class ProductMediaRoutingModule {}
