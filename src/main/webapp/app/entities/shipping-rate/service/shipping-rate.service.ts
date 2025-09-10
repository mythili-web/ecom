import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IShippingRate, NewShippingRate } from '../shipping-rate.model';

export type PartialUpdateShippingRate = Partial<IShippingRate> & Pick<IShippingRate, 'id'>;

type RestOf<T extends IShippingRate | NewShippingRate> = Omit<T, 'validFrom' | 'validUntil' | 'createdAt'> & {
  validFrom?: string | null;
  validUntil?: string | null;
  createdAt?: string | null;
};

export type RestShippingRate = RestOf<IShippingRate>;

export type NewRestShippingRate = RestOf<NewShippingRate>;

export type PartialUpdateRestShippingRate = RestOf<PartialUpdateShippingRate>;

export type EntityResponseType = HttpResponse<IShippingRate>;
export type EntityArrayResponseType = HttpResponse<IShippingRate[]>;

@Injectable({ providedIn: 'root' })
export class ShippingRateService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/shipping-rates');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/shipping-rates');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(shippingRate: NewShippingRate): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(shippingRate);
    return this.http
      .post<RestShippingRate>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(shippingRate: IShippingRate): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(shippingRate);
    return this.http
      .put<RestShippingRate>(`${this.resourceUrl}/${this.getShippingRateIdentifier(shippingRate)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(shippingRate: PartialUpdateShippingRate): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(shippingRate);
    return this.http
      .patch<RestShippingRate>(`${this.resourceUrl}/${this.getShippingRateIdentifier(shippingRate)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestShippingRate>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestShippingRate[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestShippingRate[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getShippingRateIdentifier(shippingRate: Pick<IShippingRate, 'id'>): number {
    return shippingRate.id;
  }

  compareShippingRate(o1: Pick<IShippingRate, 'id'> | null, o2: Pick<IShippingRate, 'id'> | null): boolean {
    return o1 && o2 ? this.getShippingRateIdentifier(o1) === this.getShippingRateIdentifier(o2) : o1 === o2;
  }

  addShippingRateToCollectionIfMissing<Type extends Pick<IShippingRate, 'id'>>(
    shippingRateCollection: Type[],
    ...shippingRatesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const shippingRates: Type[] = shippingRatesToCheck.filter(isPresent);
    if (shippingRates.length > 0) {
      const shippingRateCollectionIdentifiers = shippingRateCollection.map(
        shippingRateItem => this.getShippingRateIdentifier(shippingRateItem)!
      );
      const shippingRatesToAdd = shippingRates.filter(shippingRateItem => {
        const shippingRateIdentifier = this.getShippingRateIdentifier(shippingRateItem);
        if (shippingRateCollectionIdentifiers.includes(shippingRateIdentifier)) {
          return false;
        }
        shippingRateCollectionIdentifiers.push(shippingRateIdentifier);
        return true;
      });
      return [...shippingRatesToAdd, ...shippingRateCollection];
    }
    return shippingRateCollection;
  }

  protected convertDateFromClient<T extends IShippingRate | NewShippingRate | PartialUpdateShippingRate>(shippingRate: T): RestOf<T> {
    return {
      ...shippingRate,
      validFrom: shippingRate.validFrom?.format(DATE_FORMAT) ?? null,
      validUntil: shippingRate.validUntil?.format(DATE_FORMAT) ?? null,
      createdAt: shippingRate.createdAt?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restShippingRate: RestShippingRate): IShippingRate {
    return {
      ...restShippingRate,
      validFrom: restShippingRate.validFrom ? dayjs(restShippingRate.validFrom) : undefined,
      validUntil: restShippingRate.validUntil ? dayjs(restShippingRate.validUntil) : undefined,
      createdAt: restShippingRate.createdAt ? dayjs(restShippingRate.createdAt) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestShippingRate>): HttpResponse<IShippingRate> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestShippingRate[]>): HttpResponse<IShippingRate[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
