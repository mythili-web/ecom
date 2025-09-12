import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { signUpRoute } from './sign-up/sign-up.route';

const routes: Routes = [
  {
    path: 'sign-up',
    children: signUpRoute,
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class AuthRoutingModule {}
