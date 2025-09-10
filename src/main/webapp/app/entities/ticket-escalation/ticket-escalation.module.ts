import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { TicketEscalationComponent } from './list/ticket-escalation.component';
import { TicketEscalationDetailComponent } from './detail/ticket-escalation-detail.component';
import { TicketEscalationUpdateComponent } from './update/ticket-escalation-update.component';
import { TicketEscalationDeleteDialogComponent } from './delete/ticket-escalation-delete-dialog.component';
import { TicketEscalationRoutingModule } from './route/ticket-escalation-routing.module';

@NgModule({
  imports: [SharedModule, TicketEscalationRoutingModule],
  declarations: [
    TicketEscalationComponent,
    TicketEscalationDetailComponent,
    TicketEscalationUpdateComponent,
    TicketEscalationDeleteDialogComponent,
  ],
})
export class SupportServiceTicketEscalationModule {}
