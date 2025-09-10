import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { UserAddressComponent } from './list/user-address.component';
import { UserAddressDetailComponent } from './detail/user-address-detail.component';
import { UserAddressUpdateComponent } from './update/user-address-update.component';
import { UserAddressDeleteDialogComponent } from './delete/user-address-delete-dialog.component';
import { UserAddressRoutingModule } from './route/user-address-routing.module';

@NgModule({
  imports: [SharedModule, UserAddressRoutingModule],
  declarations: [UserAddressComponent, UserAddressDetailComponent, UserAddressUpdateComponent, UserAddressDeleteDialogComponent],
})
export class UserServiceUserAddressModule {}
