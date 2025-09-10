import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ProductVariantComponent } from '../list/product-variant.component';
import { ProductVariantDetailComponent } from '../detail/product-variant-detail.component';
import { ProductVariantUpdateComponent } from '../update/product-variant-update.component';
import { ProductVariantRoutingResolveService } from './product-variant-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const productVariantRoute: Routes = [
  {
    path: '',
    component: ProductVariantComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: ProductVariantDetailComponent,
    resolve: {
      productVariant: ProductVariantRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: ProductVariantUpdateComponent,
    resolve: {
      productVariant: ProductVariantRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: ProductVariantUpdateComponent,
    resolve: {
      productVariant: ProductVariantRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(productVariantRoute)],
  exports: [RouterModule],
})
export class ProductVariantRoutingModule {}
