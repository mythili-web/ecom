import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { RegionalInventoryComponent } from './list/regional-inventory.component';
import { RegionalInventoryDetailComponent } from './detail/regional-inventory-detail.component';
import { RegionalInventoryUpdateComponent } from './update/regional-inventory-update.component';
import { RegionalInventoryDeleteDialogComponent } from './delete/regional-inventory-delete-dialog.component';
import { RegionalInventoryRoutingModule } from './route/regional-inventory-routing.module';

@NgModule({
  imports: [SharedModule, RegionalInventoryRoutingModule],
  declarations: [
    RegionalInventoryComponent,
    RegionalInventoryDetailComponent,
    RegionalInventoryUpdateComponent,
    RegionalInventoryDeleteDialogComponent,
  ],
})
export class RegionalInventoryModule {}
