import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { TicketMessageComponent } from './list/ticket-message.component';
import { TicketMessageDetailComponent } from './detail/ticket-message-detail.component';
import { TicketMessageUpdateComponent } from './update/ticket-message-update.component';
import { TicketMessageDeleteDialogComponent } from './delete/ticket-message-delete-dialog.component';
import { TicketMessageRoutingModule } from './route/ticket-message-routing.module';

@NgModule({
  imports: [SharedModule, TicketMessageRoutingModule],
  declarations: [TicketMessageComponent, TicketMessageDetailComponent, TicketMessageUpdateComponent, TicketMessageDeleteDialogComponent],
})
export class SupportServiceTicketMessageModule {}
