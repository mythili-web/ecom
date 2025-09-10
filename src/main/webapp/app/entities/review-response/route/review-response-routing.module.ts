import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ReviewResponseComponent } from '../list/review-response.component';
import { ReviewResponseDetailComponent } from '../detail/review-response-detail.component';
import { ReviewResponseUpdateComponent } from '../update/review-response-update.component';
import { ReviewResponseRoutingResolveService } from './review-response-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const reviewResponseRoute: Routes = [
  {
    path: '',
    component: ReviewResponseComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: ReviewResponseDetailComponent,
    resolve: {
      reviewResponse: ReviewResponseRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: ReviewResponseUpdateComponent,
    resolve: {
      reviewResponse: ReviewResponseRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: ReviewResponseUpdateComponent,
    resolve: {
      reviewResponse: ReviewResponseRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(reviewResponseRoute)],
  exports: [RouterModule],
})
export class ReviewResponseRoutingModule {}
