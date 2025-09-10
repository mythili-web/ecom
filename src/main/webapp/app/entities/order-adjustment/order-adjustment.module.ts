import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { OrderAdjustmentComponent } from './list/order-adjustment.component';
import { OrderAdjustmentDetailComponent } from './detail/order-adjustment-detail.component';
import { OrderAdjustmentUpdateComponent } from './update/order-adjustment-update.component';
import { OrderAdjustmentDeleteDialogComponent } from './delete/order-adjustment-delete-dialog.component';
import { OrderAdjustmentRoutingModule } from './route/order-adjustment-routing.module';

@NgModule({
  imports: [SharedModule, OrderAdjustmentRoutingModule],
  declarations: [
    OrderAdjustmentComponent,
    OrderAdjustmentDetailComponent,
    OrderAdjustmentUpdateComponent,
    OrderAdjustmentDeleteDialogComponent,
  ],
})
export class OrderAdjustmentModule {}
