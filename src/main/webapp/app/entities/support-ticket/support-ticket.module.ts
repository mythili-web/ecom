import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { SupportTicketComponent } from './list/support-ticket.component';
import { SupportTicketDetailComponent } from './detail/support-ticket-detail.component';
import { SupportTicketUpdateComponent } from './update/support-ticket-update.component';
import { SupportTicketDeleteDialogComponent } from './delete/support-ticket-delete-dialog.component';
import { SupportTicketRoutingModule } from './route/support-ticket-routing.module';

@NgModule({
  imports: [SharedModule, SupportTicketRoutingModule],
  declarations: [SupportTicketComponent, SupportTicketDetailComponent, SupportTicketUpdateComponent, SupportTicketDeleteDialogComponent],
})
export class SupportServiceSupportTicketModule {}
