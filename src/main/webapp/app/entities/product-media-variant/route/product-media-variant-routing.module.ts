import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ProductMediaVariantComponent } from '../list/product-media-variant.component';
import { ProductMediaVariantDetailComponent } from '../detail/product-media-variant-detail.component';
import { ProductMediaVariantUpdateComponent } from '../update/product-media-variant-update.component';
import { ProductMediaVariantRoutingResolveService } from './product-media-variant-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const productMediaVariantRoute: Routes = [
  {
    path: '',
    component: ProductMediaVariantComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: ProductMediaVariantDetailComponent,
    resolve: {
      productMediaVariant: ProductMediaVariantRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: ProductMediaVariantUpdateComponent,
    resolve: {
      productMediaVariant: ProductMediaVariantRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: ProductMediaVariantUpdateComponent,
    resolve: {
      productMediaVariant: ProductMediaVariantRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(productMediaVariantRoute)],
  exports: [RouterModule],
})
export class ProductMediaVariantRoutingModule {}
