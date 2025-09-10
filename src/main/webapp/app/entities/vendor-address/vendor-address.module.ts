import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { VendorAddressComponent } from './list/vendor-address.component';
import { VendorAddressDetailComponent } from './detail/vendor-address-detail.component';
import { VendorAddressUpdateComponent } from './update/vendor-address-update.component';
import { VendorAddressDeleteDialogComponent } from './delete/vendor-address-delete-dialog.component';
import { VendorAddressRoutingModule } from './route/vendor-address-routing.module';

@NgModule({
  imports: [SharedModule, VendorAddressRoutingModule],
  declarations: [VendorAddressComponent, VendorAddressDetailComponent, VendorAddressUpdateComponent, VendorAddressDeleteDialogComponent],
})
export class VendorServiceVendorAddressModule {}
