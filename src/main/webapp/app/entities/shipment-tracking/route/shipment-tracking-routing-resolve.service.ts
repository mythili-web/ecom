import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IShipmentTracking } from '../shipment-tracking.model';
import { ShipmentTrackingService } from '../service/shipment-tracking.service';

@Injectable({ providedIn: 'root' })
export class ShipmentTrackingRoutingResolveService implements Resolve<IShipmentTracking | null> {
  constructor(protected service: ShipmentTrackingService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IShipmentTracking | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((shipmentTracking: HttpResponse<IShipmentTracking>) => {
          if (shipmentTracking.body) {
            return of(shipmentTracking.body);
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
