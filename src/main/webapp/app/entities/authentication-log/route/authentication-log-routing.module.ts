import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { AuthenticationLogComponent } from '../list/authentication-log.component';
import { AuthenticationLogDetailComponent } from '../detail/authentication-log-detail.component';
import { AuthenticationLogUpdateComponent } from '../update/authentication-log-update.component';
import { AuthenticationLogRoutingResolveService } from './authentication-log-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const authenticationLogRoute: Routes = [
  {
    path: '',
    component: AuthenticationLogComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: AuthenticationLogDetailComponent,
    resolve: {
      authenticationLog: AuthenticationLogRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: AuthenticationLogUpdateComponent,
    resolve: {
      authenticationLog: AuthenticationLogRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: AuthenticationLogUpdateComponent,
    resolve: {
      authenticationLog: AuthenticationLogRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(authenticationLogRoute)],
  exports: [RouterModule],
})
export class AuthenticationLogRoutingModule {}
