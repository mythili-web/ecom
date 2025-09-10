import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IVendorAddress, NewVendorAddress } from '../vendor-address.model';

export type PartialUpdateVendorAddress = Partial<IVendorAddress> & Pick<IVendorAddress, 'id'>;

export type EntityResponseType = HttpResponse<IVendorAddress>;
export type EntityArrayResponseType = HttpResponse<IVendorAddress[]>;

@Injectable({ providedIn: 'root' })
export class VendorAddressService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/vendor-addresses');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/vendor-addresses');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(vendorAddress: NewVendorAddress): Observable<EntityResponseType> {
    return this.http.post<IVendorAddress>(this.resourceUrl, vendorAddress, { observe: 'response' });
  }

  update(vendorAddress: IVendorAddress): Observable<EntityResponseType> {
    return this.http.put<IVendorAddress>(`${this.resourceUrl}/${this.getVendorAddressIdentifier(vendorAddress)}`, vendorAddress, {
      observe: 'response',
    });
  }

  partialUpdate(vendorAddress: PartialUpdateVendorAddress): Observable<EntityResponseType> {
    return this.http.patch<IVendorAddress>(`${this.resourceUrl}/${this.getVendorAddressIdentifier(vendorAddress)}`, vendorAddress, {
      observe: 'response',
    });
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http.get<IVendorAddress>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<IVendorAddress[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<IVendorAddress[]>(this.resourceSearchUrl, { params: options, observe: 'response' });
  }

  getVendorAddressIdentifier(vendorAddress: Pick<IVendorAddress, 'id'>): number {
    return vendorAddress.id;
  }

  compareVendorAddress(o1: Pick<IVendorAddress, 'id'> | null, o2: Pick<IVendorAddress, 'id'> | null): boolean {
    return o1 && o2 ? this.getVendorAddressIdentifier(o1) === this.getVendorAddressIdentifier(o2) : o1 === o2;
  }

  addVendorAddressToCollectionIfMissing<Type extends Pick<IVendorAddress, 'id'>>(
    vendorAddressCollection: Type[],
    ...vendorAddressesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const vendorAddresses: Type[] = vendorAddressesToCheck.filter(isPresent);
    if (vendorAddresses.length > 0) {
      const vendorAddressCollectionIdentifiers = vendorAddressCollection.map(
        vendorAddressItem => this.getVendorAddressIdentifier(vendorAddressItem)!
      );
      const vendorAddressesToAdd = vendorAddresses.filter(vendorAddressItem => {
        const vendorAddressIdentifier = this.getVendorAddressIdentifier(vendorAddressItem);
        if (vendorAddressCollectionIdentifiers.includes(vendorAddressIdentifier)) {
          return false;
        }
        vendorAddressCollectionIdentifiers.push(vendorAddressIdentifier);
        return true;
      });
      return [...vendorAddressesToAdd, ...vendorAddressCollection];
    }
    return vendorAddressCollection;
  }
}
