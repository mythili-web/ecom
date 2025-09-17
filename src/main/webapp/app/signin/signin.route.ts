import { Route } from '@angular/router';
import { SignInComponent } from './signin.component';
import { NoAuthGuard } from 'app/core/auth/no-auth.guard';

export const signinRoute: Route = {
  path: '',
  component: SignInComponent,
  canActivate: [NoAuthGuard],
};
