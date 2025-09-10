import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { OrderAdjustmentHistoryComponent } from './list/order-adjustment-history.component';
import { OrderAdjustmentHistoryDetailComponent } from './detail/order-adjustment-history-detail.component';
import { OrderAdjustmentHistoryUpdateComponent } from './update/order-adjustment-history-update.component';
import { OrderAdjustmentHistoryDeleteDialogComponent } from './delete/order-adjustment-history-delete-dialog.component';
import { OrderAdjustmentHistoryRoutingModule } from './route/order-adjustment-history-routing.module';

@NgModule({
  imports: [SharedModule, OrderAdjustmentHistoryRoutingModule],
  declarations: [
    OrderAdjustmentHistoryComponent,
    OrderAdjustmentHistoryDetailComponent,
    OrderAdjustmentHistoryUpdateComponent,
    OrderAdjustmentHistoryDeleteDialogComponent,
  ],
})
export class OrderAdjustmentHistoryModule {}
