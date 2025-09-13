import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PdpComponent } from './pdp.component';
import { SafeUrlPipe } from './safe-url.pipe';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';

@NgModule({
  declarations: [PdpComponent, SafeUrlPipe],
  imports: [
    CommonModule,
    FormsModule,
    RouterModule.forChild([
      {
        path: '',
        component: PdpComponent,
      },
    ]),
  ],
})
export class PdpModule {}
