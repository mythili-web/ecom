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
          path: 'profile',
          loadChildren: () => import('./myprofile/myprofile.module').then(m => m.MyprofileModule),
          canActivate: [UserRouteAccessService],
        },
        {
          path: 'viewcart',
          loadChildren: () => import('./viewcart/viewcart.module').then(m => m.ViewcartModule),
        },
        {
          path: 'checkout',
          loadChildren: () => import('./checkout/checkout.module').then(m => m.CheckoutModule),
          canActivate: [UserRouteAccessService],
        },
        {
          path: 'checkout/address',
          loadChildren: () => import('./checkout/address/checkout-address.module').then(m => m.CheckoutAddressModule),
          canActivate: [UserRouteAccessService],
        },
        {
          path: 'checkout/payment',
          loadChildren: () => import('./checkout/payment/checkout-payment.module').then(m => m.CheckoutPaymentModule),
          canActivate: [UserRouteAccessService],
        },
        {
          path: 'order-confirmation',
          loadChildren: () => import('./order-confirmation/ecom-order-confirmation.module').then(m => m.EcomOrderConfirmationModule),
          canActivate: [UserRouteAccessService],
        },
        {
          path: 'user/addresses',
          loadChildren: () => import('./account/addresses/user-addresses.module').then(m => m.UserAddressesModule),
          canActivate: [UserRouteAccessService],
        },
        {
          path: 'user/orders',
          loadChildren: () => import('./user-orders/user-orders.module').then(m => m.UserOrdersModule),
          canActivate: [UserRouteAccessService],
        },
        {
          path: 'user/wishlist',
          loadChildren: () => import('./ecom-wishlist/ecom-wishlist.module').then(m => m.EcomWishlistModule),
          canActivate: [UserRouteAccessService],
        },
        {
          path: 'shop/category/:categoryId',
          loadChildren: () => import('./category/plp/plp.module').then(m => m.PlpModule),
        },
        {
          path: 'search',
          loadChildren: () => import('./ecom-search/ecom-search.module').then(m => m.EcomSearchModule),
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
          path: 'forgot-password',
          loadChildren: () => import('./auth/ecom-forgot-password/ecom-forgot-password.module').then(m => m.EcomForgotPasswordModule),
        },
        {
          path: 'auth',
          loadChildren: () => import('./auth/auth.module').then(m => m.AuthModule),
        },
        {
          path: 'vendor/signin',
          loadChildren: () => import('./ecom-vendor/ecom-vendor-sign-in/ecom-vendor-sign-in.module').then(m => m.EcomVendorSignInModule),
        },
        {
          path: 'vendor/signup',
          loadChildren: () => import('./ecom-vendor/ecom-vendor-sign-up/ecom-vendor-sign-up.module').then(m => m.EcomVendorSignUpModule),
        },
        {
          path: 'vendor/orders',
          loadChildren: () => import('./ecom-vendor/vendor-orders/vendor-orders.module').then(m => m.VendorOrdersModule),
        },
        {
          path: 'vendor/management',
          loadChildren: () => import('./ecom-vendor/vendor-management/vendor-management.module').then(m => m.VendorManagementModule),
        },
        {
          path: 'vendor/usermanagement',
          data: {
            authorities: [Authority.ADMIN],
          },
          canActivate: [UserRouteAccessService],
          loadChildren: () =>
            import('./ecom-vendor/ecom-vendor-user-management/ecom-vendor-user-management.module').then(
              m => m.EcomVendorUserManagementModule
            ),
        },
        {
          path: 'vendor/forgot-password',
          loadChildren: () => import('./auth/ecom-forgot-password/ecom-forgot-password.module').then(m => m.EcomForgotPasswordModule),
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
