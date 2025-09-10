import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IDeliveryAttempt } from '../delivery-attempt.model';
import { DeliveryAttemptService } from '../service/delivery-attempt.service';

@Injectable({ providedIn: 'root' })
export class DeliveryAttemptRoutingResolveService implements Resolve<IDeliveryAttempt | null> {
  constructor(protected service: DeliveryAttemptService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IDeliveryAttempt | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((deliveryAttempt: HttpResponse<IDeliveryAttempt>) => {
          if (deliveryAttempt.body) {
            return of(deliveryAttempt.body);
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
