import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ISecurityLevel } from '../security-level.model';
import { SecurityLevelService } from '../service/security-level.service';

@Injectable({ providedIn: 'root' })
export class SecurityLevelRoutingResolveService implements Resolve<ISecurityLevel | null> {
  constructor(protected service: SecurityLevelService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<ISecurityLevel | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((securityLevel: HttpResponse<ISecurityLevel>) => {
          if (securityLevel.body) {
            return of(securityLevel.body);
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
