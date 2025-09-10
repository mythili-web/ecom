import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IOrderAdjustmentHistory, NewOrderAdjustmentHistory } from '../order-adjustment-history.model';

export type PartialUpdateOrderAdjustmentHistory = Partial<IOrderAdjustmentHistory> & Pick<IOrderAdjustmentHistory, 'id'>;

type RestOf<T extends IOrderAdjustmentHistory | NewOrderAdjustmentHistory> = Omit<
  T,
  'appliedAt' | 'reversedAt' | 'createdDate' | 'modifiedDate'
> & {
  appliedAt?: string | null;
  reversedAt?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestOrderAdjustmentHistory = RestOf<IOrderAdjustmentHistory>;

export type NewRestOrderAdjustmentHistory = RestOf<NewOrderAdjustmentHistory>;

export type PartialUpdateRestOrderAdjustmentHistory = RestOf<PartialUpdateOrderAdjustmentHistory>;

export type EntityResponseType = HttpResponse<IOrderAdjustmentHistory>;
export type EntityArrayResponseType = HttpResponse<IOrderAdjustmentHistory[]>;

@Injectable({ providedIn: 'root' })
export class OrderAdjustmentHistoryService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/order-adjustment-histories');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/order-adjustment-histories');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(orderAdjustmentHistory: NewOrderAdjustmentHistory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(orderAdjustmentHistory);
    return this.http
      .post<RestOrderAdjustmentHistory>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(orderAdjustmentHistory: IOrderAdjustmentHistory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(orderAdjustmentHistory);
    return this.http
      .put<RestOrderAdjustmentHistory>(`${this.resourceUrl}/${this.getOrderAdjustmentHistoryIdentifier(orderAdjustmentHistory)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(orderAdjustmentHistory: PartialUpdateOrderAdjustmentHistory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(orderAdjustmentHistory);
    return this.http
      .patch<RestOrderAdjustmentHistory>(`${this.resourceUrl}/${this.getOrderAdjustmentHistoryIdentifier(orderAdjustmentHistory)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestOrderAdjustmentHistory>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestOrderAdjustmentHistory[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestOrderAdjustmentHistory[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getOrderAdjustmentHistoryIdentifier(orderAdjustmentHistory: Pick<IOrderAdjustmentHistory, 'id'>): number {
    return orderAdjustmentHistory.id;
  }

  compareOrderAdjustmentHistory(o1: Pick<IOrderAdjustmentHistory, 'id'> | null, o2: Pick<IOrderAdjustmentHistory, 'id'> | null): boolean {
    return o1 && o2 ? this.getOrderAdjustmentHistoryIdentifier(o1) === this.getOrderAdjustmentHistoryIdentifier(o2) : o1 === o2;
  }

  addOrderAdjustmentHistoryToCollectionIfMissing<Type extends Pick<IOrderAdjustmentHistory, 'id'>>(
    orderAdjustmentHistoryCollection: Type[],
    ...orderAdjustmentHistoriesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const orderAdjustmentHistories: Type[] = orderAdjustmentHistoriesToCheck.filter(isPresent);
    if (orderAdjustmentHistories.length > 0) {
      const orderAdjustmentHistoryCollectionIdentifiers = orderAdjustmentHistoryCollection.map(
        orderAdjustmentHistoryItem => this.getOrderAdjustmentHistoryIdentifier(orderAdjustmentHistoryItem)!
      );
      const orderAdjustmentHistoriesToAdd = orderAdjustmentHistories.filter(orderAdjustmentHistoryItem => {
        const orderAdjustmentHistoryIdentifier = this.getOrderAdjustmentHistoryIdentifier(orderAdjustmentHistoryItem);
        if (orderAdjustmentHistoryCollectionIdentifiers.includes(orderAdjustmentHistoryIdentifier)) {
          return false;
        }
        orderAdjustmentHistoryCollectionIdentifiers.push(orderAdjustmentHistoryIdentifier);
        return true;
      });
      return [...orderAdjustmentHistoriesToAdd, ...orderAdjustmentHistoryCollection];
    }
    return orderAdjustmentHistoryCollection;
  }

  protected convertDateFromClient<T extends IOrderAdjustmentHistory | NewOrderAdjustmentHistory | PartialUpdateOrderAdjustmentHistory>(
    orderAdjustmentHistory: T
  ): RestOf<T> {
    return {
      ...orderAdjustmentHistory,
      appliedAt: orderAdjustmentHistory.appliedAt?.toJSON() ?? null,
      reversedAt: orderAdjustmentHistory.reversedAt?.toJSON() ?? null,
      createdDate: orderAdjustmentHistory.createdDate?.toJSON() ?? null,
      modifiedDate: orderAdjustmentHistory.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restOrderAdjustmentHistory: RestOrderAdjustmentHistory): IOrderAdjustmentHistory {
    return {
      ...restOrderAdjustmentHistory,
      appliedAt: restOrderAdjustmentHistory.appliedAt ? dayjs(restOrderAdjustmentHistory.appliedAt) : undefined,
      reversedAt: restOrderAdjustmentHistory.reversedAt ? dayjs(restOrderAdjustmentHistory.reversedAt) : undefined,
      createdDate: restOrderAdjustmentHistory.createdDate ? dayjs(restOrderAdjustmentHistory.createdDate) : undefined,
      modifiedDate: restOrderAdjustmentHistory.modifiedDate ? dayjs(restOrderAdjustmentHistory.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestOrderAdjustmentHistory>): HttpResponse<IOrderAdjustmentHistory> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestOrderAdjustmentHistory[]>): HttpResponse<IOrderAdjustmentHistory[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
