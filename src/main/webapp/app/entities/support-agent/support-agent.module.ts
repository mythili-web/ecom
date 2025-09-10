import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { SupportAgentComponent } from './list/support-agent.component';
import { SupportAgentDetailComponent } from './detail/support-agent-detail.component';
import { SupportAgentUpdateComponent } from './update/support-agent-update.component';
import { SupportAgentDeleteDialogComponent } from './delete/support-agent-delete-dialog.component';
import { SupportAgentRoutingModule } from './route/support-agent-routing.module';

@NgModule({
  imports: [SharedModule, SupportAgentRoutingModule],
  declarations: [SupportAgentComponent, SupportAgentDetailComponent, SupportAgentUpdateComponent, SupportAgentDeleteDialogComponent],
})
export class SupportServiceSupportAgentModule {}
