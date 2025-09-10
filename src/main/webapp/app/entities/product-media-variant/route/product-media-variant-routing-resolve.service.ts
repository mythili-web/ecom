import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IProductMediaVariant } from '../product-media-variant.model';
import { ProductMediaVariantService } from '../service/product-media-variant.service';

@Injectable({ providedIn: 'root' })
export class ProductMediaVariantRoutingResolveService implements Resolve<IProductMediaVariant | null> {
  constructor(protected service: ProductMediaVariantService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IProductMediaVariant | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((productMediaVariant: HttpResponse<IProductMediaVariant>) => {
          if (productMediaVariant.body) {
            return of(productMediaVariant.body);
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
