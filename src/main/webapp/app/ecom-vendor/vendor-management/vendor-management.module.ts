import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { VendorManagementComponent } from './vendor-management.component';
import { EcomVendorDashboardComponent } from '../ecom-vendor-dashboard/ecom-vendor-dashboard.component';
import { vendorManagementRoute } from './vendor-management.route';

@NgModule({
  declarations: [VendorManagementComponent, EcomVendorDashboardComponent],
  imports: [CommonModule, RouterModule.forChild([vendorManagementRoute]), FontAwesomeModule],
  exports: [VendorManagementComponent],
})
export class VendorManagementModule {}
