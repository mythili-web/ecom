import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HttpClientModule } from '@angular/common/http';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { EcomVendorUserManagementComponent } from './ecom-vendor-user-management.component';
import { ecomVendorUserManagementRoute } from './ecom-vendor-user-management.route';

@NgModule({
  declarations: [EcomVendorUserManagementComponent],
  imports: [CommonModule, RouterModule.forChild([ecomVendorUserManagementRoute]), HttpClientModule, FontAwesomeModule],
  exports: [EcomVendorUserManagementComponent],
})
export class EcomVendorUserManagementModule {}
