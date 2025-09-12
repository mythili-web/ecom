import { SIGN_UP_ROUTES } from './sign-up.constants';
import { SignUpComponent } from './sign-up.component';

export const signUpRoute = [
  {
    path: '',
    component: SignUpComponent,
    data: {
      pageTitle: 'Sign Up',
    },
  },
];
