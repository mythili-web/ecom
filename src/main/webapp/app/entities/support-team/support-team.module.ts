import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { SupportTeamComponent } from './list/support-team.component';
import { SupportTeamDetailComponent } from './detail/support-team-detail.component';
import { SupportTeamUpdateComponent } from './update/support-team-update.component';
import { SupportTeamDeleteDialogComponent } from './delete/support-team-delete-dialog.component';
import { SupportTeamRoutingModule } from './route/support-team-routing.module';

@NgModule({
  imports: [SharedModule, SupportTeamRoutingModule],
  declarations: [SupportTeamComponent, SupportTeamDetailComponent, SupportTeamUpdateComponent, SupportTeamDeleteDialogComponent],
})
export class SupportServiceSupportTeamModule {}
