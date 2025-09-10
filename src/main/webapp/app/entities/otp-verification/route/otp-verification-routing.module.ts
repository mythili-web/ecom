import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { OtpVerificationComponent } from '../list/otp-verification.component';
import { OtpVerificationDetailComponent } from '../detail/otp-verification-detail.component';
import { OtpVerificationUpdateComponent } from '../update/otp-verification-update.component';
import { OtpVerificationRoutingResolveService } from './otp-verification-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const otpVerificationRoute: Routes = [
  {
    path: '',
    component: OtpVerificationComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: OtpVerificationDetailComponent,
    resolve: {
      otpVerification: OtpVerificationRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: OtpVerificationUpdateComponent,
    resolve: {
      otpVerification: OtpVerificationRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: OtpVerificationUpdateComponent,
    resolve: {
      otpVerification: OtpVerificationRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(otpVerificationRoute)],
  exports: [RouterModule],
})
export class OtpVerificationRoutingModule {}
