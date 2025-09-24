import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Routes } from '@angular/router';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';

import { EcomSearchComponent } from './ecom-search.component';

const routes: Routes = [
  {
    path: '',
    component: EcomSearchComponent,
    data: {
      pageTitle: 'Search Results',
    },
  },
];

@NgModule({
  declarations: [EcomSearchComponent],
  imports: [CommonModule, FormsModule, RouterModule.forChild(routes), FontAwesomeModule],
  providers: [],
})
export class EcomSearchModule {}
