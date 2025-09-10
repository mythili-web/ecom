import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { PincodeComponent } from './list/pincode.component';
import { PincodeDetailComponent } from './detail/pincode-detail.component';
import { PincodeUpdateComponent } from './update/pincode-update.component';
import { PincodeDeleteDialogComponent } from './delete/pincode-delete-dialog.component';
import { PincodeRoutingModule } from './route/pincode-routing.module';

@NgModule({
  imports: [SharedModule, PincodeRoutingModule],
  declarations: [PincodeComponent, PincodeDetailComponent, PincodeUpdateComponent, PincodeDeleteDialogComponent],
})
export class PincodeModule {}
