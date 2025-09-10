import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { SupportMetricsComponent } from './list/support-metrics.component';
import { SupportMetricsDetailComponent } from './detail/support-metrics-detail.component';
import { SupportMetricsUpdateComponent } from './update/support-metrics-update.component';
import { SupportMetricsDeleteDialogComponent } from './delete/support-metrics-delete-dialog.component';
import { SupportMetricsRoutingModule } from './route/support-metrics-routing.module';

@NgModule({
  imports: [SharedModule, SupportMetricsRoutingModule],
  declarations: [
    SupportMetricsComponent,
    SupportMetricsDetailComponent,
    SupportMetricsUpdateComponent,
    SupportMetricsDeleteDialogComponent,
  ],
})
export class SupportServiceSupportMetricsModule {}
