import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { SecurityLevelComponent } from '../list/security-level.component';
import { SecurityLevelDetailComponent } from '../detail/security-level-detail.component';
import { SecurityLevelUpdateComponent } from '../update/security-level-update.component';
import { SecurityLevelRoutingResolveService } from './security-level-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const securityLevelRoute: Routes = [
  {
    path: '',
    component: SecurityLevelComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: SecurityLevelDetailComponent,
    resolve: {
      securityLevel: SecurityLevelRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: SecurityLevelUpdateComponent,
    resolve: {
      securityLevel: SecurityLevelRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: SecurityLevelUpdateComponent,
    resolve: {
      securityLevel: SecurityLevelRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(securityLevelRoute)],
  exports: [RouterModule],
})
export class SecurityLevelRoutingModule {}
