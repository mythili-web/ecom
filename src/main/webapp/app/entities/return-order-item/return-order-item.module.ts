import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { ReturnOrderItemComponent } from './list/return-order-item.component';
import { ReturnOrderItemDetailComponent } from './detail/return-order-item-detail.component';
import { ReturnOrderItemUpdateComponent } from './update/return-order-item-update.component';
import { ReturnOrderItemDeleteDialogComponent } from './delete/return-order-item-delete-dialog.component';
import { ReturnOrderItemRoutingModule } from './route/return-order-item-routing.module';

@NgModule({
  imports: [SharedModule, ReturnOrderItemRoutingModule],
  declarations: [
    ReturnOrderItemComponent,
    ReturnOrderItemDetailComponent,
    ReturnOrderItemUpdateComponent,
    ReturnOrderItemDeleteDialogComponent,
  ],
})
export class ReturnOrderItemModule {}
