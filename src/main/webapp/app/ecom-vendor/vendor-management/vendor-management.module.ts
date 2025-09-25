import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { SharedModule } from 'app/shared/shared.module';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { VendorManagementComponent } from './vendor-management.component';
import { EcomVendorDashboardComponent } from '../ecom-vendor-dashboard/ecom-vendor-dashboard.component';
import { vendorManagementRoute } from './vendor-management.route';
import { VendorCategoryCreateComponent } from './vendor-category-create/vendor-category-create.component';
import { EcomVendorCategoryListComponent } from './ecom-vendor-category-list/ecom-vendor-category-list.component';

@NgModule({
  declarations: [VendorManagementComponent, EcomVendorDashboardComponent, VendorCategoryCreateComponent, EcomVendorCategoryListComponent],
  imports: [CommonModule, SharedModule, RouterModule.forChild([vendorManagementRoute]), FontAwesomeModule],
  exports: [VendorManagementComponent],
})
export class VendorManagementModule {}
