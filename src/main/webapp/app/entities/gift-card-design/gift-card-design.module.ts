import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { GiftCardDesignComponent } from './list/gift-card-design.component';
import { GiftCardDesignDetailComponent } from './detail/gift-card-design-detail.component';
import { GiftCardDesignUpdateComponent } from './update/gift-card-design-update.component';
import { GiftCardDesignDeleteDialogComponent } from './delete/gift-card-design-delete-dialog.component';
import { GiftCardDesignRoutingModule } from './route/gift-card-design-routing.module';

@NgModule({
  imports: [SharedModule, GiftCardDesignRoutingModule],
  declarations: [
    GiftCardDesignComponent,
    GiftCardDesignDetailComponent,
    GiftCardDesignUpdateComponent,
    GiftCardDesignDeleteDialogComponent,
  ],
})
export class CatalogServiceGiftCardDesignModule {}
