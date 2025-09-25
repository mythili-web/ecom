import { Component, OnInit, OnDestroy, RendererFactory2, Renderer2, ChangeDetectorRef } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { Router, ActivatedRouteSnapshot, NavigationEnd } from '@angular/router';
import { TranslateService, LangChangeEvent } from '@ngx-translate/core';
import { Subscription } from 'rxjs';
import dayjs from 'dayjs/esm';

import { Account } from 'app/core/auth/account.model';
import { AccountService } from 'app/core/auth/account.service';
import { ProfileService } from 'app/layouts/profiles/profile.service';
import { VENDOR_ROUTE_PREFIX } from 'app/config/ecom.constants';
import { SidebarService } from 'app/ecom-vendor/vendor-sidebar/sidebar.service';

@Component({
  selector: 'sys-main',
  templateUrl: './main.component.html',
  styleUrls: ['./main.component.scss'],
})
export class MainComponent implements OnInit, OnDestroy {
  private renderer: Renderer2;
  private subscription: Subscription = new Subscription();
  account: Account | null = null;
  isDevProfile = false;
  isVendorRoute = false;
  isSidebarCollapsed = false;
  isCategoryManagementRoute = false;

  constructor(
    private accountService: AccountService,
    private titleService: Title,
    private router: Router,
    private translateService: TranslateService,
    rootRenderer: RendererFactory2,
    private profileService: ProfileService,
    private sidebarService: SidebarService,
    private changeDetectorRef: ChangeDetectorRef
  ) {
    this.renderer = rootRenderer.createRenderer(document.querySelector('html'), null);
  }

  ngOnInit(): void {
    // try to log in automatically for both user and vendor routes
    this.accountService.identity().subscribe();

    // Subscribe to authentication state
    this.subscription.add(
      this.accountService.getAuthenticationState().subscribe(account => {
        this.account = account;
      })
    );

    // Set initial vendor route state based on current URL
    this.isVendorRoute = this.router.url.startsWith(VENDOR_ROUTE_PREFIX);
    this.isCategoryManagementRoute = this.router.url.startsWith(`${VENDOR_ROUTE_PREFIX}/management/category`);

    this.profileService.getProfileInfo().subscribe(profileInfo => {
      this.isDevProfile = profileInfo.activeProfiles?.includes('dev') ?? false;
    });

    this.router.events.subscribe(event => {
      if (event instanceof NavigationEnd) {
        this.updateTitle();
        this.isVendorRoute = event.url.startsWith(VENDOR_ROUTE_PREFIX);
        this.isCategoryManagementRoute = event.url.startsWith(`${VENDOR_ROUTE_PREFIX}/management/category`);
        // Force change detection to update sidebar visibility immediately
        this.changeDetectorRef.detectChanges();
      }
    });

    this.subscription.add(this.sidebarService.isCollapsed$.subscribe(isCollapsed => (this.isSidebarCollapsed = isCollapsed)));

    this.translateService.onLangChange.subscribe((langChangeEvent: LangChangeEvent) => {
      this.updateTitle();
      dayjs.locale(langChangeEvent.lang);
      this.renderer.setAttribute(document.querySelector('html'), 'lang', langChangeEvent.lang);
    });
  }

  ngOnDestroy(): void {
    this.subscription.unsubscribe();
  }

  private getPageTitle(routeSnapshot: ActivatedRouteSnapshot): string {
    const title: string = routeSnapshot.data['pageTitle'] ?? '';
    if (routeSnapshot.firstChild) {
      return this.getPageTitle(routeSnapshot.firstChild) || title;
    }
    return title;
  }

  private updateTitle(): void {
    let pageTitle = this.getPageTitle(this.router.routerState.snapshot.root);
    if (!pageTitle) {
      pageTitle = 'global.title';
    }
    this.translateService.get(pageTitle).subscribe(title => this.titleService.setTitle(title));
  }
}
