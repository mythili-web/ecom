import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';

import { errorRoute } from './layouts/error/error.route';
// import { navbarRoute } from './layouts/navbar/navbar.route'; // Navbar is now part of ecom-header
import { DEBUG_INFO_ENABLED } from 'app/app.constants';
import { Authority } from 'app/config/authority.constants';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

@NgModule({
  imports: [
    RouterModule.forRoot(
      [
        {
          path: 'admin',
          data: {
            authorities: [Authority.ADMIN],
          },
          canActivate: [UserRouteAccessService],
          loadChildren: () => import('./admin/admin-routing.module').then(m => m.AdminRoutingModule),
        },
        {
          path: 'account',
          loadChildren: () => import('./account/account.module').then(m => m.AccountModule),
        },
        {
          path: 'login',
          loadChildren: () => import('./login/login.module').then(m => m.LoginModule),
        },
        {
          path: 'signin',
          loadChildren: () => import('./signin/signin.module').then(m => m.SignInModule),
        },
        {
          path: 'product/:productId',
          loadChildren: () => import('./pdp/pdp.module').then(m => m.PdpModule),
        },
        {
          path: 'myprofile',
          loadChildren: () => import('./myprofile/myprofile.module').then(m => m.MyprofileModule),
        },
        {
          path: 'viewcart',
          loadChildren: () => import('./viewcart/viewcart.module').then(m => m.ViewcartModule),
        },
        {
          path: 'checkout',
          loadChildren: () => import('./checkout/checkout.module').then(m => m.CheckoutModule),
        },
        {
          path: 'checkout/address',
          loadChildren: () => import('./checkout/address/checkout-address.module').then(m => m.CheckoutAddressModule),
        },
        {
          path: 'checkout/payment',
          loadChildren: () => import('./checkout/payment/checkout-payment.module').then(m => m.CheckoutPaymentModule),
        },
        {
          path: 'user/addresses',
          loadChildren: () => import('./account/addresses/user-addresses.module').then(m => m.UserAddressesModule),
        },
        {
          path: 'shop/category/:categoryId',
          loadChildren: () => import('./category/plp/plp.module').then(m => m.PlpModule),
        },
        {
          path: '',
          loadChildren: () => import(`./entities/entity-routing.module`).then(m => m.EntityRoutingModule),
        },
        {
          path: 'signup',
          loadChildren: () => import('./auth/sign-up/sign-up.module').then(m => m.SignUpModule),
        },
        {
          path: 'auth',
          loadChildren: () => import('./auth/auth.module').then(m => m.AuthModule),
        },
        // navbarRoute, // Navbar is now part of ecom-header
        ...errorRoute,
      ],
      { enableTracing: DEBUG_INFO_ENABLED }
    ),
  ],
  exports: [RouterModule],
})
export class AppRoutingModule {}
