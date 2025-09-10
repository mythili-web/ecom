import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IPaymentGateway } from '../payment-gateway.model';
import { PaymentGatewayService } from '../service/payment-gateway.service';

@Injectable({ providedIn: 'root' })
export class PaymentGatewayRoutingResolveService implements Resolve<IPaymentGateway | null> {
  constructor(protected service: PaymentGatewayService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IPaymentGateway | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((paymentGateway: HttpResponse<IPaymentGateway>) => {
          if (paymentGateway.body) {
            return of(paymentGateway.body);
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
