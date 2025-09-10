import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IShipmentTracking, NewShipmentTracking } from '../shipment-tracking.model';

export type PartialUpdateShipmentTracking = Partial<IShipmentTracking> & Pick<IShipmentTracking, 'id'>;

type RestOf<T extends IShipmentTracking | NewShipmentTracking> = Omit<T, 'timestamp' | 'nextExpectedUpdate'> & {
  timestamp?: string | null;
  nextExpectedUpdate?: string | null;
};

export type RestShipmentTracking = RestOf<IShipmentTracking>;

export type NewRestShipmentTracking = RestOf<NewShipmentTracking>;

export type PartialUpdateRestShipmentTracking = RestOf<PartialUpdateShipmentTracking>;

export type EntityResponseType = HttpResponse<IShipmentTracking>;
export type EntityArrayResponseType = HttpResponse<IShipmentTracking[]>;

@Injectable({ providedIn: 'root' })
export class ShipmentTrackingService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/shipment-trackings');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/shipment-trackings');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(shipmentTracking: NewShipmentTracking): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(shipmentTracking);
    return this.http
      .post<RestShipmentTracking>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(shipmentTracking: IShipmentTracking): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(shipmentTracking);
    return this.http
      .put<RestShipmentTracking>(`${this.resourceUrl}/${this.getShipmentTrackingIdentifier(shipmentTracking)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(shipmentTracking: PartialUpdateShipmentTracking): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(shipmentTracking);
    return this.http
      .patch<RestShipmentTracking>(`${this.resourceUrl}/${this.getShipmentTrackingIdentifier(shipmentTracking)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestShipmentTracking>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestShipmentTracking[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestShipmentTracking[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getShipmentTrackingIdentifier(shipmentTracking: Pick<IShipmentTracking, 'id'>): number {
    return shipmentTracking.id;
  }

  compareShipmentTracking(o1: Pick<IShipmentTracking, 'id'> | null, o2: Pick<IShipmentTracking, 'id'> | null): boolean {
    return o1 && o2 ? this.getShipmentTrackingIdentifier(o1) === this.getShipmentTrackingIdentifier(o2) : o1 === o2;
  }

  addShipmentTrackingToCollectionIfMissing<Type extends Pick<IShipmentTracking, 'id'>>(
    shipmentTrackingCollection: Type[],
    ...shipmentTrackingsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const shipmentTrackings: Type[] = shipmentTrackingsToCheck.filter(isPresent);
    if (shipmentTrackings.length > 0) {
      const shipmentTrackingCollectionIdentifiers = shipmentTrackingCollection.map(
        shipmentTrackingItem => this.getShipmentTrackingIdentifier(shipmentTrackingItem)!
      );
      const shipmentTrackingsToAdd = shipmentTrackings.filter(shipmentTrackingItem => {
        const shipmentTrackingIdentifier = this.getShipmentTrackingIdentifier(shipmentTrackingItem);
        if (shipmentTrackingCollectionIdentifiers.includes(shipmentTrackingIdentifier)) {
          return false;
        }
        shipmentTrackingCollectionIdentifiers.push(shipmentTrackingIdentifier);
        return true;
      });
      return [...shipmentTrackingsToAdd, ...shipmentTrackingCollection];
    }
    return shipmentTrackingCollection;
  }

  protected convertDateFromClient<T extends IShipmentTracking | NewShipmentTracking | PartialUpdateShipmentTracking>(
    shipmentTracking: T
  ): RestOf<T> {
    return {
      ...shipmentTracking,
      timestamp: shipmentTracking.timestamp?.toJSON() ?? null,
      nextExpectedUpdate: shipmentTracking.nextExpectedUpdate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restShipmentTracking: RestShipmentTracking): IShipmentTracking {
    return {
      ...restShipmentTracking,
      timestamp: restShipmentTracking.timestamp ? dayjs(restShipmentTracking.timestamp) : undefined,
      nextExpectedUpdate: restShipmentTracking.nextExpectedUpdate ? dayjs(restShipmentTracking.nextExpectedUpdate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestShipmentTracking>): HttpResponse<IShipmentTracking> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestShipmentTracking[]>): HttpResponse<IShipmentTracking[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
