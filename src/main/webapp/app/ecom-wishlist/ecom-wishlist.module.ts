import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { SharedModule } from 'app/shared/shared.module';
import { EcomWishlistComponent } from './ecom-wishlist.component';

const routes: Routes = [
  {
    path: '',
    component: EcomWishlistComponent,
  },
];

@NgModule({
  imports: [SharedModule, RouterModule.forChild(routes)],
  declarations: [EcomWishlistComponent],
})
export class EcomWishlistModule {}
