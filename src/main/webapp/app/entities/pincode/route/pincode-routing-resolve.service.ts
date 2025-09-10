import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IPincode } from '../pincode.model';
import { PincodeService } from '../service/pincode.service';

@Injectable({ providedIn: 'root' })
export class PincodeRoutingResolveService implements Resolve<IPincode | null> {
  constructor(protected service: PincodeService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IPincode | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((pincode: HttpResponse<IPincode>) => {
          if (pincode.body) {
            return of(pincode.body);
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
