import { NgModule } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { SignInComponent } from './signin.component';
import { signinRoute } from './signin.route';

@NgModule({
  declarations: [SignInComponent],
  imports: [CommonModule, ReactiveFormsModule, RouterModule.forChild([signinRoute])],
  exports: [SignInComponent],
})
export class SignInModule {}
