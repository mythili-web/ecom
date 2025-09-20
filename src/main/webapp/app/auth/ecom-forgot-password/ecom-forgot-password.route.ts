import { Route } from '@angular/router';
import { EcomForgotPasswordComponent } from './ecom-forgot-password.component';

export const ecomForgotPasswordRoute: Route = {
  path: '',
  component: EcomForgotPasswordComponent,
  data: {
    pageTitle: 'Forgot Password',
  },
};
