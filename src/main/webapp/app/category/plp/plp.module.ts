import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PlpComponent } from './plp.component';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { SharedModule } from 'app/shared/shared.module';

@NgModule({
  declarations: [PlpComponent],
  imports: [CommonModule, FormsModule, SharedModule, RouterModule.forChild([{ path: '', component: PlpComponent }])],
})
export class PlpModule {}
