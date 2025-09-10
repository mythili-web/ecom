import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IAppConfiguration } from '../app-configuration.model';
import { AppConfigurationService } from '../service/app-configuration.service';

@Injectable({ providedIn: 'root' })
export class AppConfigurationRoutingResolveService implements Resolve<IAppConfiguration | null> {
  constructor(protected service: AppConfigurationService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IAppConfiguration | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((appConfiguration: HttpResponse<IAppConfiguration>) => {
          if (appConfiguration.body) {
            return of(appConfiguration.body);
          } else {
            this.router.navigate(['404']);
            return EMPTY;
          }
        })
      );
    }
    return of(null);
  }
}
