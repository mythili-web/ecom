import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { CouponUsageComponent } from '../list/coupon-usage.component';
import { CouponUsageDetailComponent } from '../detail/coupon-usage-detail.component';
import { CouponUsageUpdateComponent } from '../update/coupon-usage-update.component';
import { CouponUsageRoutingResolveService } from './coupon-usage-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const couponUsageRoute: Routes = [
  {
    path: '',
    component: CouponUsageComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: CouponUsageDetailComponent,
    resolve: {
      couponUsage: CouponUsageRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: CouponUsageUpdateComponent,
    resolve: {
      couponUsage: CouponUsageRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: CouponUsageUpdateComponent,
    resolve: {
      couponUsage: CouponUsageRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(couponUsageRoute)],
  exports: [RouterModule],
})
export class CouponUsageRoutingModule {}
