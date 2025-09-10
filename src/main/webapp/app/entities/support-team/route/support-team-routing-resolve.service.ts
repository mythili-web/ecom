import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ISupportTeam } from '../support-team.model';
import { SupportTeamService } from '../service/support-team.service';

@Injectable({ providedIn: 'root' })
export class SupportTeamRoutingResolveService implements Resolve<ISupportTeam | null> {
  constructor(protected service: SupportTeamService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<ISupportTeam | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((supportTeam: HttpResponse<ISupportTeam>) => {
          if (supportTeam.body) {
            return of(supportTeam.body);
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
