import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { SecurityLevelComponent } from './list/security-level.component';
import { SecurityLevelDetailComponent } from './detail/security-level-detail.component';
import { SecurityLevelUpdateComponent } from './update/security-level-update.component';
import { SecurityLevelDeleteDialogComponent } from './delete/security-level-delete-dialog.component';
import { SecurityLevelRoutingModule } from './route/security-level-routing.module';

@NgModule({
  imports: [SharedModule, SecurityLevelRoutingModule],
  declarations: [SecurityLevelComponent, SecurityLevelDetailComponent, SecurityLevelUpdateComponent, SecurityLevelDeleteDialogComponent],
})
export class PaymentServiceSecurityLevelModule {}
