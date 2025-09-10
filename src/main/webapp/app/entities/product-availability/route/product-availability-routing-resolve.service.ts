import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IProductAvailability } from '../product-availability.model';
import { ProductAvailabilityService } from '../service/product-availability.service';

@Injectable({ providedIn: 'root' })
export class ProductAvailabilityRoutingResolveService implements Resolve<IProductAvailability | null> {
  constructor(protected service: ProductAvailabilityService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IProductAvailability | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((productAvailability: HttpResponse<IProductAvailability>) => {
          if (productAvailability.body) {
            return of(productAvailability.body);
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
