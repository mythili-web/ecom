import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { GiftCardTransactionComponent } from './list/gift-card-transaction.component';
import { GiftCardTransactionDetailComponent } from './detail/gift-card-transaction-detail.component';
import { GiftCardTransactionUpdateComponent } from './update/gift-card-transaction-update.component';
import { GiftCardTransactionDeleteDialogComponent } from './delete/gift-card-transaction-delete-dialog.component';
import { GiftCardTransactionRoutingModule } from './route/gift-card-transaction-routing.module';

@NgModule({
  imports: [SharedModule, GiftCardTransactionRoutingModule],
  declarations: [
    GiftCardTransactionComponent,
    GiftCardTransactionDetailComponent,
    GiftCardTransactionUpdateComponent,
    GiftCardTransactionDeleteDialogComponent,
  ],
})
export class PaymentServiceGiftCardTransactionModule {}
