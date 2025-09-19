import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { SharedModule } from 'app/shared/shared.module';
import { NgbModalModule } from '@ng-bootstrap/ng-bootstrap';

import { UserOrdersComponent } from './user-orders.component';
import { OrderDetailsModalComponent } from './order-details-modal.component';

const routes: Routes = [
  {
    path: '',
    component: UserOrdersComponent,
  },
];

@NgModule({
  imports: [SharedModule, RouterModule.forChild(routes), NgbModalModule],
  declarations: [UserOrdersComponent, OrderDetailsModalComponent],
})
export class UserOrdersModule {}
