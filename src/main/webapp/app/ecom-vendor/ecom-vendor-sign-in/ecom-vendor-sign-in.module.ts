import { NgModule } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { EcomVendorSignInComponent } from './ecom-vendor-sign-in.component';
import { ecomVendorSignInRoute } from './ecom-vendor-sign-in.route';

@NgModule({
  declarations: [EcomVendorSignInComponent],
  imports: [CommonModule, ReactiveFormsModule, RouterModule.forChild([ecomVendorSignInRoute])],
  exports: [EcomVendorSignInComponent],
})
export class EcomVendorSignInModule {}
