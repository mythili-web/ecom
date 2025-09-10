import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IRegionalInventory } from '../regional-inventory.model';
import { RegionalInventoryService } from '../service/regional-inventory.service';

@Injectable({ providedIn: 'root' })
export class RegionalInventoryRoutingResolveService implements Resolve<IRegionalInventory | null> {
  constructor(protected service: RegionalInventoryService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IRegionalInventory | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((regionalInventory: HttpResponse<IRegionalInventory>) => {
          if (regionalInventory.body) {
            return of(regionalInventory.body);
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
