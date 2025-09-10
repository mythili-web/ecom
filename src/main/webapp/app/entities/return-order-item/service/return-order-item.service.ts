import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IReturnOrderItem, NewReturnOrderItem } from '../return-order-item.model';

export type PartialUpdateReturnOrderItem = Partial<IReturnOrderItem> & Pick<IReturnOrderItem, 'id'>;

export type EntityResponseType = HttpResponse<IReturnOrderItem>;
export type EntityArrayResponseType = HttpResponse<IReturnOrderItem[]>;

@Injectable({ providedIn: 'root' })
export class ReturnOrderItemService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/return-order-items');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/return-order-items');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(returnOrderItem: NewReturnOrderItem): Observable<EntityResponseType> {
    return this.http.post<IReturnOrderItem>(this.resourceUrl, returnOrderItem, { observe: 'response' });
  }

  update(returnOrderItem: IReturnOrderItem): Observable<EntityResponseType> {
    return this.http.put<IReturnOrderItem>(`${this.resourceUrl}/${this.getReturnOrderItemIdentifier(returnOrderItem)}`, returnOrderItem, {
      observe: 'response',
    });
  }

  partialUpdate(returnOrderItem: PartialUpdateReturnOrderItem): Observable<EntityResponseType> {
    return this.http.patch<IReturnOrderItem>(`${this.resourceUrl}/${this.getReturnOrderItemIdentifier(returnOrderItem)}`, returnOrderItem, {
      observe: 'response',
    });
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http.get<IReturnOrderItem>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<IReturnOrderItem[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<IReturnOrderItem[]>(this.resourceSearchUrl, { params: options, observe: 'response' });
  }

  getReturnOrderItemIdentifier(returnOrderItem: Pick<IReturnOrderItem, 'id'>): number {
    return returnOrderItem.id;
  }

  compareReturnOrderItem(o1: Pick<IReturnOrderItem, 'id'> | null, o2: Pick<IReturnOrderItem, 'id'> | null): boolean {
    return o1 && o2 ? this.getReturnOrderItemIdentifier(o1) === this.getReturnOrderItemIdentifier(o2) : o1 === o2;
  }

  addReturnOrderItemToCollectionIfMissing<Type extends Pick<IReturnOrderItem, 'id'>>(
    returnOrderItemCollection: Type[],
    ...returnOrderItemsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const returnOrderItems: Type[] = returnOrderItemsToCheck.filter(isPresent);
    if (returnOrderItems.length > 0) {
      const returnOrderItemCollectionIdentifiers = returnOrderItemCollection.map(
        returnOrderItemItem => this.getReturnOrderItemIdentifier(returnOrderItemItem)!
      );
      const returnOrderItemsToAdd = returnOrderItems.filter(returnOrderItemItem => {
        const returnOrderItemIdentifier = this.getReturnOrderItemIdentifier(returnOrderItemItem);
        if (returnOrderItemCollectionIdentifiers.includes(returnOrderItemIdentifier)) {
          return false;
        }
        returnOrderItemCollectionIdentifiers.push(returnOrderItemIdentifier);
        return true;
      });
      return [...returnOrderItemsToAdd, ...returnOrderItemCollection];
    }
    return returnOrderItemCollection;
  }
}
