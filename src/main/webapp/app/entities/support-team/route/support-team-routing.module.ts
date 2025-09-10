import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { SupportTeamComponent } from '../list/support-team.component';
import { SupportTeamDetailComponent } from '../detail/support-team-detail.component';
import { SupportTeamUpdateComponent } from '../update/support-team-update.component';
import { SupportTeamRoutingResolveService } from './support-team-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const supportTeamRoute: Routes = [
  {
    path: '',
    component: SupportTeamComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: SupportTeamDetailComponent,
    resolve: {
      supportTeam: SupportTeamRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: SupportTeamUpdateComponent,
    resolve: {
      supportTeam: SupportTeamRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: SupportTeamUpdateComponent,
    resolve: {
      supportTeam: SupportTeamRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(supportTeamRoute)],
  exports: [RouterModule],
})
export class SupportTeamRoutingModule {}
