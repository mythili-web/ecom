import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ITicketEscalation } from '../ticket-escalation.model';
import { TicketEscalationService } from '../service/ticket-escalation.service';

@Injectable({ providedIn: 'root' })
export class TicketEscalationRoutingResolveService implements Resolve<ITicketEscalation | null> {
  constructor(protected service: TicketEscalationService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<ITicketEscalation | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((ticketEscalation: HttpResponse<ITicketEscalation>) => {
          if (ticketEscalation.body) {
            return of(ticketEscalation.body);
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
