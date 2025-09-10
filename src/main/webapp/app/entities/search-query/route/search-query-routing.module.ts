import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { SearchQueryComponent } from '../list/search-query.component';
import { SearchQueryDetailComponent } from '../detail/search-query-detail.component';
import { SearchQueryUpdateComponent } from '../update/search-query-update.component';
import { SearchQueryRoutingResolveService } from './search-query-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const searchQueryRoute: Routes = [
  {
    path: '',
    component: SearchQueryComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: SearchQueryDetailComponent,
    resolve: {
      searchQuery: SearchQueryRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: SearchQueryUpdateComponent,
    resolve: {
      searchQuery: SearchQueryRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: SearchQueryUpdateComponent,
    resolve: {
      searchQuery: SearchQueryRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(searchQueryRoute)],
  exports: [RouterModule],
})
export class SearchQueryRoutingModule {}
