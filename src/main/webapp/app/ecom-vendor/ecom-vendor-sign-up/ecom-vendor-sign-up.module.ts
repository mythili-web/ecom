import { NgModule } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { EcomVendorSignUpComponent } from './ecom-vendor-sign-up.component';
import { ecomVendorSignUpRoute } from './ecom-vendor-sign-up.route';

@NgModule({
  declarations: [EcomVendorSignUpComponent],
  imports: [CommonModule, ReactiveFormsModule, RouterModule.forChild([ecomVendorSignUpRoute])],
  exports: [EcomVendorSignUpComponent],
})
export class EcomVendorSignUpModule {}
