import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { VendorManagementComponent } from './vendor-management.component';
import { vendorManagementRoute } from './vendor-management.route';

@NgModule({
  declarations: [VendorManagementComponent],
  imports: [CommonModule, RouterModule.forChild([vendorManagementRoute])],
  exports: [VendorManagementComponent],
})
export class VendorManagementModule {}
