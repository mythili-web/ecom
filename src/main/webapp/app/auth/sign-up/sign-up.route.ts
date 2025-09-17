import { SIGN_UP_ROUTES } from './sign-up.constants';
import { SignUpComponent } from './sign-up.component';
import { NoAuthGuard } from 'app/core/auth/no-auth.guard';

export const signUpRoute = [
  {
    path: '',
    component: SignUpComponent,
    canActivate: [NoAuthGuard],
    data: {
      pageTitle: 'Sign Up',
    },
  },
];
