import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { GiftCardComponent } from './list/gift-card.component';
import { GiftCardDetailComponent } from './detail/gift-card-detail.component';
import { GiftCardUpdateComponent } from './update/gift-card-update.component';
import { GiftCardDeleteDialogComponent } from './delete/gift-card-delete-dialog.component';
import { GiftCardRoutingModule } from './route/gift-card-routing.module';

@NgModule({
  imports: [SharedModule, GiftCardRoutingModule],
  declarations: [GiftCardComponent, GiftCardDetailComponent, GiftCardUpdateComponent, GiftCardDeleteDialogComponent],
})
export class PaymentServiceGiftCardModule {}
