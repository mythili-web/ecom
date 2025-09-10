import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IUserAddress } from '../user-address.model';
import { UserAddressService } from '../service/user-address.service';

@Injectable({ providedIn: 'root' })
export class UserAddressRoutingResolveService implements Resolve<IUserAddress | null> {
  constructor(protected service: UserAddressService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IUserAddress | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((userAddress: HttpResponse<IUserAddress>) => {
          if (userAddress.body) {
            return of(userAddress.body);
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
