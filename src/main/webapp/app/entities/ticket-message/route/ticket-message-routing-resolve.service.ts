import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ITicketMessage } from '../ticket-message.model';
import { TicketMessageService } from '../service/ticket-message.service';

@Injectable({ providedIn: 'root' })
export class TicketMessageRoutingResolveService implements Resolve<ITicketMessage | null> {
  constructor(protected service: TicketMessageService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<ITicketMessage | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((ticketMessage: HttpResponse<ITicketMessage>) => {
          if (ticketMessage.body) {
            return of(ticketMessage.body);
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
