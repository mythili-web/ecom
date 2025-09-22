import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';

import { VendorSidebarComponent } from './vendor-sidebar.component';

@NgModule({
  declarations: [VendorSidebarComponent],
  imports: [CommonModule, RouterModule, FontAwesomeModule],
  exports: [VendorSidebarComponent],
})
export class VendorSidebarModule {}
