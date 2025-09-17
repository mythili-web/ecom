import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';
import { SharedModule } from 'app/shared/shared.module';
import { ViewcartComponent } from './viewcart.component';

@NgModule({
  imports: [
    SharedModule,
    RouterModule.forChild([
      {
        path: '',
        component: ViewcartComponent,
        data: {
          pageTitle: 'Shopping Cart',
        },
      },
    ]),
  ],
  declarations: [ViewcartComponent],
})
export class ViewcartModule {}
