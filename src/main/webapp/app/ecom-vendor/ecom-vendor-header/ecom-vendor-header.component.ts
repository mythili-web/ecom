import { Component, OnInit, OnDestroy } from '@angular/core';
import { Router } from '@angular/router';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { IconProp } from '@fortawesome/fontawesome-svg-core';

import { Account } from 'app/core/auth/account.model';
import { AccountService } from 'app/core/auth/account.service';
import { LoginService } from 'app/login/login.service';
import { ECOMMERCE_ROUTES, VENDOR_ROUTE_PREFIX } from 'app/config/ecom.constants';

@Component({
  selector: 'app-ecom-vendor-header',
  templateUrl: './ecom-vendor-header.component.html',
  styleUrls: ['./ecom-vendor-header.component.scss'],
})
export class EcomVendorHeaderComponent implements OnInit, OnDestroy {
  account: Account | null = null;
  private destroy$ = new Subject<void>();

  // Constants
  readonly ROUTES = ECOMMERCE_ROUTES;

  // Vendor-specific user menu items
  userMenuItems = [
    { label: 'Vendor Management', route: `${VENDOR_ROUTE_PREFIX}/management`, icon: 'cog' as IconProp },
    { label: 'SignOut', route: '', icon: 'sign-out-alt' as IconProp },
  ];

  constructor(private accountService: AccountService, private loginService: LoginService, private router: Router) {}

  ngOnInit(): void {
    // Load account data when vendor header is initialized
    this.accountService.identity().subscribe();

    this.accountService
      .getAuthenticationState()
      .pipe(takeUntil(this.destroy$))
      .subscribe(account => {
        this.account = account;
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  logout(): void {
    this.loginService.logout();
    // Navigate to vendor signin page after logout
    this.router.navigate([`${VENDOR_ROUTE_PREFIX}/signin`]);
  }

  goToSignin(): void {
    this.router.navigate([`${VENDOR_ROUTE_PREFIX}/signin`]);
  }
}
