import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ResponseTemplateComponent } from '../list/response-template.component';
import { ResponseTemplateDetailComponent } from '../detail/response-template-detail.component';
import { ResponseTemplateUpdateComponent } from '../update/response-template-update.component';
import { ResponseTemplateRoutingResolveService } from './response-template-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const responseTemplateRoute: Routes = [
  {
    path: '',
    component: ResponseTemplateComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: ResponseTemplateDetailComponent,
    resolve: {
      responseTemplate: ResponseTemplateRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: ResponseTemplateUpdateComponent,
    resolve: {
      responseTemplate: ResponseTemplateRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: ResponseTemplateUpdateComponent,
    resolve: {
      responseTemplate: ResponseTemplateRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(responseTemplateRoute)],
  exports: [RouterModule],
})
export class ResponseTemplateRoutingModule {}
