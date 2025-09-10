import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IOrderAdjustment, NewOrderAdjustment } from '../order-adjustment.model';

export type PartialUpdateOrderAdjustment = Partial<IOrderAdjustment> & Pick<IOrderAdjustment, 'id'>;

type RestOf<T extends IOrderAdjustment | NewOrderAdjustment> = Omit<
  T,
  'startDate' | 'endDate' | 'approvedAt' | 'createdDate' | 'modifiedDate'
> & {
  startDate?: string | null;
  endDate?: string | null;
  approvedAt?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestOrderAdjustment = RestOf<IOrderAdjustment>;

export type NewRestOrderAdjustment = RestOf<NewOrderAdjustment>;

export type PartialUpdateRestOrderAdjustment = RestOf<PartialUpdateOrderAdjustment>;

export type EntityResponseType = HttpResponse<IOrderAdjustment>;
export type EntityArrayResponseType = HttpResponse<IOrderAdjustment[]>;

@Injectable({ providedIn: 'root' })
export class OrderAdjustmentService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/order-adjustments');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/order-adjustments');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(orderAdjustment: NewOrderAdjustment): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(orderAdjustment);
    return this.http
      .post<RestOrderAdjustment>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(orderAdjustment: IOrderAdjustment): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(orderAdjustment);
    return this.http
      .put<RestOrderAdjustment>(`${this.resourceUrl}/${this.getOrderAdjustmentIdentifier(orderAdjustment)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(orderAdjustment: PartialUpdateOrderAdjustment): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(orderAdjustment);
    return this.http
      .patch<RestOrderAdjustment>(`${this.resourceUrl}/${this.getOrderAdjustmentIdentifier(orderAdjustment)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestOrderAdjustment>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestOrderAdjustment[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestOrderAdjustment[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getOrderAdjustmentIdentifier(orderAdjustment: Pick<IOrderAdjustment, 'id'>): number {
    return orderAdjustment.id;
  }

  compareOrderAdjustment(o1: Pick<IOrderAdjustment, 'id'> | null, o2: Pick<IOrderAdjustment, 'id'> | null): boolean {
    return o1 && o2 ? this.getOrderAdjustmentIdentifier(o1) === this.getOrderAdjustmentIdentifier(o2) : o1 === o2;
  }

  addOrderAdjustmentToCollectionIfMissing<Type extends Pick<IOrderAdjustment, 'id'>>(
    orderAdjustmentCollection: Type[],
    ...orderAdjustmentsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const orderAdjustments: Type[] = orderAdjustmentsToCheck.filter(isPresent);
    if (orderAdjustments.length > 0) {
      const orderAdjustmentCollectionIdentifiers = orderAdjustmentCollection.map(
        orderAdjustmentItem => this.getOrderAdjustmentIdentifier(orderAdjustmentItem)!
      );
      const orderAdjustmentsToAdd = orderAdjustments.filter(orderAdjustmentItem => {
        const orderAdjustmentIdentifier = this.getOrderAdjustmentIdentifier(orderAdjustmentItem);
        if (orderAdjustmentCollectionIdentifiers.includes(orderAdjustmentIdentifier)) {
          return false;
        }
        orderAdjustmentCollectionIdentifiers.push(orderAdjustmentIdentifier);
        return true;
      });
      return [...orderAdjustmentsToAdd, ...orderAdjustmentCollection];
    }
    return orderAdjustmentCollection;
  }

  protected convertDateFromClient<T extends IOrderAdjustment | NewOrderAdjustment | PartialUpdateOrderAdjustment>(
    orderAdjustment: T
  ): RestOf<T> {
    return {
      ...orderAdjustment,
      startDate: orderAdjustment.startDate?.toJSON() ?? null,
      endDate: orderAdjustment.endDate?.toJSON() ?? null,
      approvedAt: orderAdjustment.approvedAt?.toJSON() ?? null,
      createdDate: orderAdjustment.createdDate?.toJSON() ?? null,
      modifiedDate: orderAdjustment.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restOrderAdjustment: RestOrderAdjustment): IOrderAdjustment {
    return {
      ...restOrderAdjustment,
      startDate: restOrderAdjustment.startDate ? dayjs(restOrderAdjustment.startDate) : undefined,
      endDate: restOrderAdjustment.endDate ? dayjs(restOrderAdjustment.endDate) : undefined,
      approvedAt: restOrderAdjustment.approvedAt ? dayjs(restOrderAdjustment.approvedAt) : undefined,
      createdDate: restOrderAdjustment.createdDate ? dayjs(restOrderAdjustment.createdDate) : undefined,
      modifiedDate: restOrderAdjustment.modifiedDate ? dayjs(restOrderAdjustment.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestOrderAdjustment>): HttpResponse<IOrderAdjustment> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestOrderAdjustment[]>): HttpResponse<IOrderAdjustment[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
