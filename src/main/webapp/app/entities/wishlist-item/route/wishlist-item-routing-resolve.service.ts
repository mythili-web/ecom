import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IWishlistItem } from '../wishlist-item.model';
import { WishlistItemService } from '../service/wishlist-item.service';

@Injectable({ providedIn: 'root' })
export class WishlistItemRoutingResolveService implements Resolve<IWishlistItem | null> {
  constructor(protected service: WishlistItemService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IWishlistItem | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((wishlistItem: HttpResponse<IWishlistItem>) => {
          if (wishlistItem.body) {
            return of(wishlistItem.body);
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
