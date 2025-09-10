import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { DeliveryAttemptComponent } from './list/delivery-attempt.component';
import { DeliveryAttemptDetailComponent } from './detail/delivery-attempt-detail.component';
import { DeliveryAttemptUpdateComponent } from './update/delivery-attempt-update.component';
import { DeliveryAttemptDeleteDialogComponent } from './delete/delivery-attempt-delete-dialog.component';
import { DeliveryAttemptRoutingModule } from './route/delivery-attempt-routing.module';

@NgModule({
  imports: [SharedModule, DeliveryAttemptRoutingModule],
  declarations: [
    DeliveryAttemptComponent,
    DeliveryAttemptDetailComponent,
    DeliveryAttemptUpdateComponent,
    DeliveryAttemptDeleteDialogComponent,
  ],
})
export class DeliveryAttemptModule {}
