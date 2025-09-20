import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { ReactiveFormsModule } from '@angular/forms';
import { EcomForgotPasswordComponent } from './ecom-forgot-password.component';
import { ecomForgotPasswordRoute } from './ecom-forgot-password.route';

@NgModule({
  imports: [CommonModule, RouterModule.forChild([ecomForgotPasswordRoute]), ReactiveFormsModule],
  declarations: [EcomForgotPasswordComponent],
  exports: [EcomForgotPasswordComponent],
})
export class EcomForgotPasswordModule {}
