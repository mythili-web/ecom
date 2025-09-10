import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IProductVariant } from '../product-variant.model';
import { ProductVariantService } from '../service/product-variant.service';

@Injectable({ providedIn: 'root' })
export class ProductVariantRoutingResolveService implements Resolve<IProductVariant | null> {
  constructor(protected service: ProductVariantService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IProductVariant | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((productVariant: HttpResponse<IProductVariant>) => {
          if (productVariant.body) {
            return of(productVariant.body);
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
