import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IProductMedia } from '../product-media.model';
import { ProductMediaService } from '../service/product-media.service';

@Injectable({ providedIn: 'root' })
export class ProductMediaRoutingResolveService implements Resolve<IProductMedia | null> {
  constructor(protected service: ProductMediaService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IProductMedia | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((productMedia: HttpResponse<IProductMedia>) => {
          if (productMedia.body) {
            return of(productMedia.body);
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
