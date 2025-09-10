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
import { IReturnOrder, NewReturnOrder } from '../return-order.model';

export type PartialUpdateReturnOrder = Partial<IReturnOrder> & Pick<IReturnOrder, 'id'>;

type RestOf<T extends IReturnOrder | NewReturnOrder> = Omit<
  T,
  'returnDate' | 'refundDate' | 'pickupDate' | 'processedDate' | 'createdDate' | 'modifiedDate'
> & {
  returnDate?: string | null;
  refundDate?: string | null;
  pickupDate?: string | null;
  processedDate?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestReturnOrder = RestOf<IReturnOrder>;

export type NewRestReturnOrder = RestOf<NewReturnOrder>;

export type PartialUpdateRestReturnOrder = RestOf<PartialUpdateReturnOrder>;

export type EntityResponseType = HttpResponse<IReturnOrder>;
export type EntityArrayResponseType = HttpResponse<IReturnOrder[]>;

@Injectable({ providedIn: 'root' })
export class ReturnOrderService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/return-orders');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/return-orders');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(returnOrder: NewReturnOrder): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(returnOrder);
    return this.http
      .post<RestReturnOrder>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(returnOrder: IReturnOrder): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(returnOrder);
    return this.http
      .put<RestReturnOrder>(`${this.resourceUrl}/${this.getReturnOrderIdentifier(returnOrder)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(returnOrder: PartialUpdateReturnOrder): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(returnOrder);
    return this.http
      .patch<RestReturnOrder>(`${this.resourceUrl}/${this.getReturnOrderIdentifier(returnOrder)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestReturnOrder>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestReturnOrder[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestReturnOrder[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getReturnOrderIdentifier(returnOrder: Pick<IReturnOrder, 'id'>): number {
    return returnOrder.id;
  }

  compareReturnOrder(o1: Pick<IReturnOrder, 'id'> | null, o2: Pick<IReturnOrder, 'id'> | null): boolean {
    return o1 && o2 ? this.getReturnOrderIdentifier(o1) === this.getReturnOrderIdentifier(o2) : o1 === o2;
  }

  addReturnOrderToCollectionIfMissing<Type extends Pick<IReturnOrder, 'id'>>(
    returnOrderCollection: Type[],
    ...returnOrdersToCheck: (Type | null | undefined)[]
  ): Type[] {
    const returnOrders: Type[] = returnOrdersToCheck.filter(isPresent);
    if (returnOrders.length > 0) {
      const returnOrderCollectionIdentifiers = returnOrderCollection.map(
        returnOrderItem => this.getReturnOrderIdentifier(returnOrderItem)!
      );
      const returnOrdersToAdd = returnOrders.filter(returnOrderItem => {
        const returnOrderIdentifier = this.getReturnOrderIdentifier(returnOrderItem);
        if (returnOrderCollectionIdentifiers.includes(returnOrderIdentifier)) {
          return false;
        }
        returnOrderCollectionIdentifiers.push(returnOrderIdentifier);
        return true;
      });
      return [...returnOrdersToAdd, ...returnOrderCollection];
    }
    return returnOrderCollection;
  }

  protected convertDateFromClient<T extends IReturnOrder | NewReturnOrder | PartialUpdateReturnOrder>(returnOrder: T): RestOf<T> {
    return {
      ...returnOrder,
      returnDate: returnOrder.returnDate?.toJSON() ?? null,
      refundDate: returnOrder.refundDate?.toJSON() ?? null,
      pickupDate: returnOrder.pickupDate?.format(DATE_FORMAT) ?? null,
      processedDate: returnOrder.processedDate?.toJSON() ?? null,
      createdDate: returnOrder.createdDate?.toJSON() ?? null,
      modifiedDate: returnOrder.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restReturnOrder: RestReturnOrder): IReturnOrder {
    return {
      ...restReturnOrder,
      returnDate: restReturnOrder.returnDate ? dayjs(restReturnOrder.returnDate) : undefined,
      refundDate: restReturnOrder.refundDate ? dayjs(restReturnOrder.refundDate) : undefined,
      pickupDate: restReturnOrder.pickupDate ? dayjs(restReturnOrder.pickupDate) : undefined,
      processedDate: restReturnOrder.processedDate ? dayjs(restReturnOrder.processedDate) : undefined,
      createdDate: restReturnOrder.createdDate ? dayjs(restReturnOrder.createdDate) : undefined,
      modifiedDate: restReturnOrder.modifiedDate ? dayjs(restReturnOrder.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestReturnOrder>): HttpResponse<IReturnOrder> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestReturnOrder[]>): HttpResponse<IReturnOrder[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
