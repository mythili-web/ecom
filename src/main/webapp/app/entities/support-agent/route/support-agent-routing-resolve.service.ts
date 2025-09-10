import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ISupportAgent } from '../support-agent.model';
import { SupportAgentService } from '../service/support-agent.service';

@Injectable({ providedIn: 'root' })
export class SupportAgentRoutingResolveService implements Resolve<ISupportAgent | null> {
  constructor(protected service: SupportAgentService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<ISupportAgent | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((supportAgent: HttpResponse<ISupportAgent>) => {
          if (supportAgent.body) {
            return of(supportAgent.body);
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
