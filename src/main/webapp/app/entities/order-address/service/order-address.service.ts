import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IOrderAddress, NewOrderAddress } from '../order-address.model';

export type PartialUpdateOrderAddress = Partial<IOrderAddress> & Pick<IOrderAddress, 'id'>;

export type EntityResponseType = HttpResponse<IOrderAddress>;
export type EntityArrayResponseType = HttpResponse<IOrderAddress[]>;

@Injectable({ providedIn: 'root' })
export class OrderAddressService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/order-addresses');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/order-addresses');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(orderAddress: NewOrderAddress): Observable<EntityResponseType> {
    return this.http.post<IOrderAddress>(this.resourceUrl, orderAddress, { observe: 'response' });
  }

  update(orderAddress: IOrderAddress): Observable<EntityResponseType> {
    return this.http.put<IOrderAddress>(`${this.resourceUrl}/${this.getOrderAddressIdentifier(orderAddress)}`, orderAddress, {
      observe: 'response',
    });
  }

  partialUpdate(orderAddress: PartialUpdateOrderAddress): Observable<EntityResponseType> {
    return this.http.patch<IOrderAddress>(`${this.resourceUrl}/${this.getOrderAddressIdentifier(orderAddress)}`, orderAddress, {
      observe: 'response',
    });
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http.get<IOrderAddress>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<IOrderAddress[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<IOrderAddress[]>(this.resourceSearchUrl, { params: options, observe: 'response' });
  }

  getOrderAddressIdentifier(orderAddress: Pick<IOrderAddress, 'id'>): number {
    return orderAddress.id;
  }

  compareOrderAddress(o1: Pick<IOrderAddress, 'id'> | null, o2: Pick<IOrderAddress, 'id'> | null): boolean {
    return o1 && o2 ? this.getOrderAddressIdentifier(o1) === this.getOrderAddressIdentifier(o2) : o1 === o2;
  }

  addOrderAddressToCollectionIfMissing<Type extends Pick<IOrderAddress, 'id'>>(
    orderAddressCollection: Type[],
    ...orderAddressesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const orderAddresses: Type[] = orderAddressesToCheck.filter(isPresent);
    if (orderAddresses.length > 0) {
      const orderAddressCollectionIdentifiers = orderAddressCollection.map(
        orderAddressItem => this.getOrderAddressIdentifier(orderAddressItem)!
      );
      const orderAddressesToAdd = orderAddresses.filter(orderAddressItem => {
        const orderAddressIdentifier = this.getOrderAddressIdentifier(orderAddressItem);
        if (orderAddressCollectionIdentifiers.includes(orderAddressIdentifier)) {
          return false;
        }
        orderAddressCollectionIdentifiers.push(orderAddressIdentifier);
        return true;
      });
      return [...orderAddressesToAdd, ...orderAddressCollection];
    }
    return orderAddressCollection;
  }
}
