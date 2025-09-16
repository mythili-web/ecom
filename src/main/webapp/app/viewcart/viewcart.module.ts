import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { SharedModule } from 'app/shared/shared.module';

import { ViewcartComponent } from './viewcart.component';

const routes: Routes = [
  {
    path: '',
    component: ViewcartComponent,
    data: {
      pageTitle: 'Shopping Cart',
    },
  },
];

@NgModule({
  imports: [SharedModule, RouterModule.forChild(routes)],
  declarations: [ViewcartComponent],
})
export class ViewcartModule {}
