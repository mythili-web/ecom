import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';
import { myprofileRoute } from './myprofile.route';

@NgModule({
  imports: [RouterModule.forChild([...myprofileRoute])],
  exports: [RouterModule],
})
export class MyprofileRoutingModule {}
