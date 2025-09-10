import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { PaymentMethodTypeComponent } from '../list/payment-method-type.component';
import { PaymentMethodTypeDetailComponent } from '../detail/payment-method-type-detail.component';
import { PaymentMethodTypeUpdateComponent } from '../update/payment-method-type-update.component';
import { PaymentMethodTypeRoutingResolveService } from './payment-method-type-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const paymentMethodTypeRoute: Routes = [
  {
    path: '',
    component: PaymentMethodTypeComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: PaymentMethodTypeDetailComponent,
    resolve: {
      paymentMethodType: PaymentMethodTypeRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: PaymentMethodTypeUpdateComponent,
    resolve: {
      paymentMethodType: PaymentMethodTypeRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: PaymentMethodTypeUpdateComponent,
    resolve: {
      paymentMethodType: PaymentMethodTypeRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(paymentMethodTypeRoute)],
  exports: [RouterModule],
})
export class PaymentMethodTypeRoutingModule {}
