import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IVendorAddress } from '../vendor-address.model';
import { VendorAddressService } from '../service/vendor-address.service';

@Injectable({ providedIn: 'root' })
export class VendorAddressRoutingResolveService implements Resolve<IVendorAddress | null> {
  constructor(protected service: VendorAddressService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IVendorAddress | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((vendorAddress: HttpResponse<IVendorAddress>) => {
          if (vendorAddress.body) {
            return of(vendorAddress.body);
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
