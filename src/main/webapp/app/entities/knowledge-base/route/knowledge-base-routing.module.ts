import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { KnowledgeBaseComponent } from '../list/knowledge-base.component';
import { KnowledgeBaseDetailComponent } from '../detail/knowledge-base-detail.component';
import { KnowledgeBaseUpdateComponent } from '../update/knowledge-base-update.component';
import { KnowledgeBaseRoutingResolveService } from './knowledge-base-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const knowledgeBaseRoute: Routes = [
  {
    path: '',
    component: KnowledgeBaseComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: KnowledgeBaseDetailComponent,
    resolve: {
      knowledgeBase: KnowledgeBaseRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: KnowledgeBaseUpdateComponent,
    resolve: {
      knowledgeBase: KnowledgeBaseRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: KnowledgeBaseUpdateComponent,
    resolve: {
      knowledgeBase: KnowledgeBaseRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(knowledgeBaseRoute)],
  exports: [RouterModule],
})
export class KnowledgeBaseRoutingModule {}
