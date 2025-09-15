import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PdpComponent } from './pdp.component';
import { SafeUrlPipe } from './safe-url.pipe';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';

@NgModule({
  declarations: [PdpComponent, SafeUrlPipe],
  imports: [
    CommonModule,
    FormsModule,
    FontAwesomeModule,
    RouterModule.forChild([
      {
        path: '',
        component: PdpComponent,
      },
    ]),
  ],
})
export class PdpModule {}
