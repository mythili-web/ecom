import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbModule } from '@ng-bootstrap/ng-bootstrap';

import { SharedModule } from 'app/shared/shared.module';
import { EcomHeaderComponent } from './ecom-header/ecom-header.component';
import { EcomFooterComponent } from './ecom-footer/ecom-footer.component';
import { EcomLayoutService } from './ecom-layout.service';

@NgModule({
  declarations: [EcomHeaderComponent, EcomFooterComponent],
  imports: [CommonModule, RouterModule, FormsModule, FontAwesomeModule, NgbModule, SharedModule],
  exports: [EcomHeaderComponent, EcomFooterComponent],
  providers: [EcomLayoutService],
})
export class EcomLayoutModule {}
