import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { SharedModule } from 'app/shared/shared.module';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { VendorManagementComponent } from './vendor-management.component';
import { EcomVendorDashboardComponent } from '../ecom-vendor-dashboard/ecom-vendor-dashboard.component';
import { vendorManagementRoute } from './vendor-management.route';
import { EcomVendorCategoryManagementComponent } from './ecom-vendor-category-management/ecom-vendor-category-management.component';

@NgModule({
  declarations: [VendorManagementComponent, EcomVendorDashboardComponent, EcomVendorCategoryManagementComponent],
  imports: [CommonModule, SharedModule, RouterModule.forChild([vendorManagementRoute]), FontAwesomeModule],
  exports: [VendorManagementComponent],
})
export class VendorManagementModule {}
