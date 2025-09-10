import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { ICouponUsage, NewCouponUsage } from '../coupon-usage.model';

export type PartialUpdateCouponUsage = Partial<ICouponUsage> & Pick<ICouponUsage, 'id'>;

type RestOf<T extends ICouponUsage | NewCouponUsage> = Omit<T, 'usageDate'> & {
  usageDate?: string | null;
};

export type RestCouponUsage = RestOf<ICouponUsage>;

export type NewRestCouponUsage = RestOf<NewCouponUsage>;

export type PartialUpdateRestCouponUsage = RestOf<PartialUpdateCouponUsage>;

export type EntityResponseType = HttpResponse<ICouponUsage>;
export type EntityArrayResponseType = HttpResponse<ICouponUsage[]>;

@Injectable({ providedIn: 'root' })
export class CouponUsageService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/coupon-usages');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/coupon-usages');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(couponUsage: NewCouponUsage): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(couponUsage);
    return this.http
      .post<RestCouponUsage>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(couponUsage: ICouponUsage): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(couponUsage);
    return this.http
      .put<RestCouponUsage>(`${this.resourceUrl}/${this.getCouponUsageIdentifier(couponUsage)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(couponUsage: PartialUpdateCouponUsage): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(couponUsage);
    return this.http
      .patch<RestCouponUsage>(`${this.resourceUrl}/${this.getCouponUsageIdentifier(couponUsage)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestCouponUsage>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestCouponUsage[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestCouponUsage[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getCouponUsageIdentifier(couponUsage: Pick<ICouponUsage, 'id'>): number {
    return couponUsage.id;
  }

  compareCouponUsage(o1: Pick<ICouponUsage, 'id'> | null, o2: Pick<ICouponUsage, 'id'> | null): boolean {
    return o1 && o2 ? this.getCouponUsageIdentifier(o1) === this.getCouponUsageIdentifier(o2) : o1 === o2;
  }

  addCouponUsageToCollectionIfMissing<Type extends Pick<ICouponUsage, 'id'>>(
    couponUsageCollection: Type[],
    ...couponUsagesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const couponUsages: Type[] = couponUsagesToCheck.filter(isPresent);
    if (couponUsages.length > 0) {
      const couponUsageCollectionIdentifiers = couponUsageCollection.map(
        couponUsageItem => this.getCouponUsageIdentifier(couponUsageItem)!
      );
      const couponUsagesToAdd = couponUsages.filter(couponUsageItem => {
        const couponUsageIdentifier = this.getCouponUsageIdentifier(couponUsageItem);
        if (couponUsageCollectionIdentifiers.includes(couponUsageIdentifier)) {
          return false;
        }
        couponUsageCollectionIdentifiers.push(couponUsageIdentifier);
        return true;
      });
      return [...couponUsagesToAdd, ...couponUsageCollection];
    }
    return couponUsageCollection;
  }

  protected convertDateFromClient<T extends ICouponUsage | NewCouponUsage | PartialUpdateCouponUsage>(couponUsage: T): RestOf<T> {
    return {
      ...couponUsage,
      usageDate: couponUsage.usageDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restCouponUsage: RestCouponUsage): ICouponUsage {
    return {
      ...restCouponUsage,
      usageDate: restCouponUsage.usageDate ? dayjs(restCouponUsage.usageDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestCouponUsage>): HttpResponse<ICouponUsage> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestCouponUsage[]>): HttpResponse<ICouponUsage[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
