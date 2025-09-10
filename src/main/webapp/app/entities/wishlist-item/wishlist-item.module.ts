import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { WishlistItemComponent } from './list/wishlist-item.component';
import { WishlistItemDetailComponent } from './detail/wishlist-item-detail.component';
import { WishlistItemUpdateComponent } from './update/wishlist-item-update.component';
import { WishlistItemDeleteDialogComponent } from './delete/wishlist-item-delete-dialog.component';
import { WishlistItemRoutingModule } from './route/wishlist-item-routing.module';

@NgModule({
  imports: [SharedModule, WishlistItemRoutingModule],
  declarations: [WishlistItemComponent, WishlistItemDetailComponent, WishlistItemUpdateComponent, WishlistItemDeleteDialogComponent],
})
export class UserServiceWishlistItemModule {}
