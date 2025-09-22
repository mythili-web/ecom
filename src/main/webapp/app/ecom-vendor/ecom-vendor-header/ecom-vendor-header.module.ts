import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbModule } from '@ng-bootstrap/ng-bootstrap';

import { EcomVendorHeaderComponent } from './ecom-vendor-header.component';

@NgModule({
  declarations: [EcomVendorHeaderComponent],
  imports: [CommonModule, RouterModule, FontAwesomeModule, NgbModule],
  exports: [EcomVendorHeaderComponent],
})
export class EcomVendorHeaderModule {}
