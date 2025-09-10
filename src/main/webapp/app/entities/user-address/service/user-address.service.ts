import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IUserAddress, NewUserAddress } from '../user-address.model';

export type PartialUpdateUserAddress = Partial<IUserAddress> & Pick<IUserAddress, 'id'>;

type RestOf<T extends IUserAddress | NewUserAddress> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestUserAddress = RestOf<IUserAddress>;

export type NewRestUserAddress = RestOf<NewUserAddress>;

export type PartialUpdateRestUserAddress = RestOf<PartialUpdateUserAddress>;

export type EntityResponseType = HttpResponse<IUserAddress>;
export type EntityArrayResponseType = HttpResponse<IUserAddress[]>;

@Injectable({ providedIn: 'root' })
export class UserAddressService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/user-addresses');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/user-addresses');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(userAddress: NewUserAddress): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(userAddress);
    return this.http
      .post<RestUserAddress>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(userAddress: IUserAddress): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(userAddress);
    return this.http
      .put<RestUserAddress>(`${this.resourceUrl}/${this.getUserAddressIdentifier(userAddress)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(userAddress: PartialUpdateUserAddress): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(userAddress);
    return this.http
      .patch<RestUserAddress>(`${this.resourceUrl}/${this.getUserAddressIdentifier(userAddress)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestUserAddress>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestUserAddress[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestUserAddress[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getUserAddressIdentifier(userAddress: Pick<IUserAddress, 'id'>): number {
    return userAddress.id;
  }

  compareUserAddress(o1: Pick<IUserAddress, 'id'> | null, o2: Pick<IUserAddress, 'id'> | null): boolean {
    return o1 && o2 ? this.getUserAddressIdentifier(o1) === this.getUserAddressIdentifier(o2) : o1 === o2;
  }

  addUserAddressToCollectionIfMissing<Type extends Pick<IUserAddress, 'id'>>(
    userAddressCollection: Type[],
    ...userAddressesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const userAddresses: Type[] = userAddressesToCheck.filter(isPresent);
    if (userAddresses.length > 0) {
      const userAddressCollectionIdentifiers = userAddressCollection.map(
        userAddressItem => this.getUserAddressIdentifier(userAddressItem)!
      );
      const userAddressesToAdd = userAddresses.filter(userAddressItem => {
        const userAddressIdentifier = this.getUserAddressIdentifier(userAddressItem);
        if (userAddressCollectionIdentifiers.includes(userAddressIdentifier)) {
          return false;
        }
        userAddressCollectionIdentifiers.push(userAddressIdentifier);
        return true;
      });
      return [...userAddressesToAdd, ...userAddressCollection];
    }
    return userAddressCollection;
  }

  protected convertDateFromClient<T extends IUserAddress | NewUserAddress | PartialUpdateUserAddress>(userAddress: T): RestOf<T> {
    return {
      ...userAddress,
      createdDate: userAddress.createdDate?.toJSON() ?? null,
      modifiedDate: userAddress.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restUserAddress: RestUserAddress): IUserAddress {
    return {
      ...restUserAddress,
      createdDate: restUserAddress.createdDate ? dayjs(restUserAddress.createdDate) : undefined,
      modifiedDate: restUserAddress.modifiedDate ? dayjs(restUserAddress.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestUserAddress>): HttpResponse<IUserAddress> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestUserAddress[]>): HttpResponse<IUserAddress[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
