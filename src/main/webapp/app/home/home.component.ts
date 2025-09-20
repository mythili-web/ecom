import { Component, OnInit, OnDestroy } from '@angular/core';
import { CountryService } from './country.service';
import { COUNTRY_NAME } from './home.constants';
import { SessionStorageService } from 'ngx-webstorage';
import { Router } from '@angular/router';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

import { AccountService } from 'app/core/auth/account.service';
import { Account } from 'app/core/auth/account.model';
import { ECOMMERCE_ROUTES } from 'app/config/ecom.constants';

@Component({
  selector: 'sys-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss'],
})
export class HomeComponent implements OnInit, OnDestroy {
  account: Account | null = null;
  private readonly destroy$ = new Subject<void>();

  constructor(
    private accountService: AccountService,
    private router: Router,
    private countryService: CountryService,
    private sessionStorage: SessionStorageService
  ) {}

  ngOnInit(): void {
    this.accountService
      .getAuthenticationState()
      .pipe(takeUntil(this.destroy$))
      .subscribe(account => (this.account = account));

    // Call country-id-by-name API and store countryId in sessionStorage
    this.countryService.getCountryIdByName(COUNTRY_NAME).subscribe({
      next: res => {
        // Store countryId using the 'output' property from API response
        const countryId = res.output;
        this.sessionStorage.store('countryId', countryId);
        window.localStorage.setItem('countryId', countryId.toString());
        document.cookie = `countryId=${countryId.toString()}; path=/; SameSite=Strict`;
      },
      error: () => {
        // handle error if needed
      },
    });
  }

  login(): void {
    this.router.navigate([ECOMMERCE_ROUTES.LOGIN]);
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
}
