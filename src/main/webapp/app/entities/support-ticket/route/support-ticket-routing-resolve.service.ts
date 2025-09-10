import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ISupportTicket } from '../support-ticket.model';
import { SupportTicketService } from '../service/support-ticket.service';

@Injectable({ providedIn: 'root' })
export class SupportTicketRoutingResolveService implements Resolve<ISupportTicket | null> {
  constructor(protected service: SupportTicketService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<ISupportTicket | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((supportTicket: HttpResponse<ISupportTicket>) => {
          if (supportTicket.body) {
            return of(supportTicket.body);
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
