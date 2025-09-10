import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { ReviewResponseComponent } from './list/review-response.component';
import { ReviewResponseDetailComponent } from './detail/review-response-detail.component';
import { ReviewResponseUpdateComponent } from './update/review-response-update.component';
import { ReviewResponseDeleteDialogComponent } from './delete/review-response-delete-dialog.component';
import { ReviewResponseRoutingModule } from './route/review-response-routing.module';

@NgModule({
  imports: [SharedModule, ReviewResponseRoutingModule],
  declarations: [
    ReviewResponseComponent,
    ReviewResponseDetailComponent,
    ReviewResponseUpdateComponent,
    ReviewResponseDeleteDialogComponent,
  ],
})
export class ReviewServiceReviewResponseModule {}
