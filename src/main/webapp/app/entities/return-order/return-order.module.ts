import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { ReturnOrderComponent } from './list/return-order.component';
import { ReturnOrderDetailComponent } from './detail/return-order-detail.component';
import { ReturnOrderUpdateComponent } from './update/return-order-update.component';
import { ReturnOrderDeleteDialogComponent } from './delete/return-order-delete-dialog.component';
import { ReturnOrderRoutingModule } from './route/return-order-routing.module';

@NgModule({
  imports: [SharedModule, ReturnOrderRoutingModule],
  declarations: [ReturnOrderComponent, ReturnOrderDetailComponent, ReturnOrderUpdateComponent, ReturnOrderDeleteDialogComponent],
})
export class ReturnOrderModule {}
