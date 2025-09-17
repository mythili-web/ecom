import { Routes } from '@angular/router';
import { MyprofileComponent } from './myprofile.component';

export const myprofileRoute: Routes = [
  {
    path: '',
    component: MyprofileComponent,
    data: {
      pageTitle: 'My Profile',
    },
  },
];
