import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IAuthenticationLog } from '../authentication-log.model';
import { AuthenticationLogService } from '../service/authentication-log.service';

@Injectable({ providedIn: 'root' })
export class AuthenticationLogRoutingResolveService implements Resolve<IAuthenticationLog | null> {
  constructor(protected service: AuthenticationLogService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IAuthenticationLog | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((authenticationLog: HttpResponse<IAuthenticationLog>) => {
          if (authenticationLog.body) {
            return of(authenticationLog.body);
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
