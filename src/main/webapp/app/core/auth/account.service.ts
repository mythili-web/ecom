import { Injectable } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { TranslateService } from '@ngx-translate/core';
import { SessionStorageService } from 'ngx-webstorage';
import { Observable, ReplaySubject, of } from 'rxjs';
import { shareReplay, tap, catchError } from 'rxjs/operators';

import { StateStorageService } from 'app/core/auth/state-storage.service';
import { ApplicationConfigService } from '../config/application-config.service';
import { Account } from 'app/core/auth/account.model';
import { TrackerService } from '../tracker/tracker.service';

@Injectable({ providedIn: 'root' })
export class AccountService {
  private userIdentity: Account | null = null;
  private authenticationState = new ReplaySubject<Account | null>(1);
  private accountCache$?: Observable<Account> | null;
  private isNavigating = false;

  constructor(
    private translateService: TranslateService,
    private sessionStorageService: SessionStorageService,
    private http: HttpClient,
    private trackerService: TrackerService,
    private stateStorageService: StateStorageService,
    private router: Router,
    private applicationConfigService: ApplicationConfigService
  ) {}

  save(account: Account): Observable<{}> {
    return this.http.post(this.applicationConfigService.getEndpointFor('api/account'), account);
  }

  authenticate(identity: Account | null): void {
    this.userIdentity = identity;
    this.authenticationState.next(this.userIdentity);
    if (!identity) {
      this.accountCache$ = null;
    }
    if (identity) {
      this.trackerService.connect();
    } else {
      this.trackerService.disconnect();
    }
  }

  hasAnyAuthority(authorities: string[] | string): boolean {
    if (!this.userIdentity) {
      return false;
    }
    if (!Array.isArray(authorities)) {
      authorities = [authorities];
    }
    return this.userIdentity.authorities.some((authority: string) => authorities.includes(authority));
  }

  identity(force?: boolean): Observable<Account | null> {
    if (!this.accountCache$ || force) {
      this.accountCache$ = this.fetch().pipe(
        tap((account: Account) => {
          this.authenticate(account);

          // After retrieve the account info, the language will be changed to
          // the user's preferred language configured in the account setting
          // unless user have choosed other language in the current session
          if (!this.sessionStorageService.retrieve('locale')) {
            this.translateService.use(account.langKey);
          }

          this.navigateToStoredUrl();
        }),
        shareReplay()
      );
    }
    return this.accountCache$.pipe(catchError(() => of(null)));
  }

  isAuthenticated(): boolean {
    return this.userIdentity !== null;
  }

  getAuthenticationState(): Observable<Account | null> {
    return this.authenticationState.asObservable();
  }

  private fetch(): Observable<Account> {
    return this.http.get<Account>(this.applicationConfigService.getEndpointFor('api/account'));
  }

  private navigateToStoredUrl(): void {
    // Prevent multiple rapid navigation attempts
    if (this.isNavigating) {
      console.log('Navigation already in progress, skipping...');
      return;
    }

    this.isNavigating = true;

    // previousState can be set in the authExpiredInterceptor and in the userRouteAccessService
    // if login is successful, go to stored previousState and clear previousState
    const previousUrl = this.stateStorageService.getUrl();
    if (previousUrl) {
      this.stateStorageService.clearUrl();
      this.router.navigateByUrl(previousUrl);
      setTimeout(() => {
        this.isNavigating = false;
      }, 100);
      return;
    }

    // No stored URL: wait for router to be ready before checking current URL
    // Use router events to ensure navigation has stabilized
    const checkNavigation = () => {
      // Use router state snapshot for more reliable URL detection
      const currentUrl = this.router.routerState.snapshot.url;

      // Check if current URL is valid (not root, not empty, and not just a fragment)
      if (
        currentUrl &&
        currentUrl !== '/' &&
        currentUrl !== '' &&
        currentUrl !== '/#' &&
        !currentUrl.startsWith('/?') &&
        currentUrl.length > 1
      ) {
        // User is already on a valid page, don't navigate away
        console.log('Preserving current route:', currentUrl);
        this.isNavigating = false;
        return;
      }

      // Only navigate to home as default if we're actually at root or undefined URL
      console.log('Navigating to home from:', currentUrl);
      this.router.navigate(['']);
      this.isNavigating = false;
    };

    // Check if router is already stable
    if (this.router.navigated) {
      checkNavigation();
    } else {
      // Wait for first navigation to complete
      const subscription = this.router.events.subscribe(event => {
        if (event instanceof NavigationEnd) {
          subscription.unsubscribe();
          checkNavigation();
        }
      });
    }
  }
}
