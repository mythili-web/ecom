import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IVendor, NewVendor } from '../vendor.model';

export type PartialUpdateVendor = Partial<IVendor> & Pick<IVendor, 'id'>;

type RestOf<T extends IVendor | NewVendor> = Omit<T, 'verificationDate' | 'joinedDate' | 'lastActiveDate'> & {
  verificationDate?: string | null;
  joinedDate?: string | null;
  lastActiveDate?: string | null;
};

export type RestVendor = RestOf<IVendor>;

export type NewRestVendor = RestOf<NewVendor>;

export type PartialUpdateRestVendor = RestOf<PartialUpdateVendor>;

export type EntityResponseType = HttpResponse<IVendor>;
export type EntityArrayResponseType = HttpResponse<IVendor[]>;

@Injectable({ providedIn: 'root' })
export class VendorService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/vendors');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/vendors');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(vendor: NewVendor): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(vendor);
    return this.http
      .post<RestVendor>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(vendor: IVendor): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(vendor);
    return this.http
      .put<RestVendor>(`${this.resourceUrl}/${this.getVendorIdentifier(vendor)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(vendor: PartialUpdateVendor): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(vendor);
    return this.http
      .patch<RestVendor>(`${this.resourceUrl}/${this.getVendorIdentifier(vendor)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestVendor>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestVendor[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestVendor[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getVendorIdentifier(vendor: Pick<IVendor, 'id'>): number {
    return vendor.id;
  }

  compareVendor(o1: Pick<IVendor, 'id'> | null, o2: Pick<IVendor, 'id'> | null): boolean {
    return o1 && o2 ? this.getVendorIdentifier(o1) === this.getVendorIdentifier(o2) : o1 === o2;
  }

  addVendorToCollectionIfMissing<Type extends Pick<IVendor, 'id'>>(
    vendorCollection: Type[],
    ...vendorsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const vendors: Type[] = vendorsToCheck.filter(isPresent);
    if (vendors.length > 0) {
      const vendorCollectionIdentifiers = vendorCollection.map(vendorItem => this.getVendorIdentifier(vendorItem)!);
      const vendorsToAdd = vendors.filter(vendorItem => {
        const vendorIdentifier = this.getVendorIdentifier(vendorItem);
        if (vendorCollectionIdentifiers.includes(vendorIdentifier)) {
          return false;
        }
        vendorCollectionIdentifiers.push(vendorIdentifier);
        return true;
      });
      return [...vendorsToAdd, ...vendorCollection];
    }
    return vendorCollection;
  }

  protected convertDateFromClient<T extends IVendor | NewVendor | PartialUpdateVendor>(vendor: T): RestOf<T> {
    return {
      ...vendor,
      verificationDate: vendor.verificationDate?.toJSON() ?? null,
      joinedDate: vendor.joinedDate?.toJSON() ?? null,
      lastActiveDate: vendor.lastActiveDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restVendor: RestVendor): IVendor {
    return {
      ...restVendor,
      verificationDate: restVendor.verificationDate ? dayjs(restVendor.verificationDate) : undefined,
      joinedDate: restVendor.joinedDate ? dayjs(restVendor.joinedDate) : undefined,
      lastActiveDate: restVendor.lastActiveDate ? dayjs(restVendor.lastActiveDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestVendor>): HttpResponse<IVendor> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestVendor[]>): HttpResponse<IVendor[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
