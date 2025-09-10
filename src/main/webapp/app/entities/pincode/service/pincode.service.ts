import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IPincode, NewPincode } from '../pincode.model';

export type PartialUpdatePincode = Partial<IPincode> & Pick<IPincode, 'id'>;

type RestOf<T extends IPincode | NewPincode> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestPincode = RestOf<IPincode>;

export type NewRestPincode = RestOf<NewPincode>;

export type PartialUpdateRestPincode = RestOf<PartialUpdatePincode>;

export type EntityResponseType = HttpResponse<IPincode>;
export type EntityArrayResponseType = HttpResponse<IPincode[]>;

@Injectable({ providedIn: 'root' })
export class PincodeService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/pincodes');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/pincodes');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(pincode: NewPincode): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(pincode);
    return this.http
      .post<RestPincode>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(pincode: IPincode): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(pincode);
    return this.http
      .put<RestPincode>(`${this.resourceUrl}/${this.getPincodeIdentifier(pincode)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(pincode: PartialUpdatePincode): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(pincode);
    return this.http
      .patch<RestPincode>(`${this.resourceUrl}/${this.getPincodeIdentifier(pincode)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestPincode>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestPincode[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestPincode[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getPincodeIdentifier(pincode: Pick<IPincode, 'id'>): number {
    return pincode.id;
  }

  comparePincode(o1: Pick<IPincode, 'id'> | null, o2: Pick<IPincode, 'id'> | null): boolean {
    return o1 && o2 ? this.getPincodeIdentifier(o1) === this.getPincodeIdentifier(o2) : o1 === o2;
  }

  addPincodeToCollectionIfMissing<Type extends Pick<IPincode, 'id'>>(
    pincodeCollection: Type[],
    ...pincodesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const pincodes: Type[] = pincodesToCheck.filter(isPresent);
    if (pincodes.length > 0) {
      const pincodeCollectionIdentifiers = pincodeCollection.map(pincodeItem => this.getPincodeIdentifier(pincodeItem)!);
      const pincodesToAdd = pincodes.filter(pincodeItem => {
        const pincodeIdentifier = this.getPincodeIdentifier(pincodeItem);
        if (pincodeCollectionIdentifiers.includes(pincodeIdentifier)) {
          return false;
        }
        pincodeCollectionIdentifiers.push(pincodeIdentifier);
        return true;
      });
      return [...pincodesToAdd, ...pincodeCollection];
    }
    return pincodeCollection;
  }

  protected convertDateFromClient<T extends IPincode | NewPincode | PartialUpdatePincode>(pincode: T): RestOf<T> {
    return {
      ...pincode,
      createdDate: pincode.createdDate?.toJSON() ?? null,
      modifiedDate: pincode.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restPincode: RestPincode): IPincode {
    return {
      ...restPincode,
      createdDate: restPincode.createdDate ? dayjs(restPincode.createdDate) : undefined,
      modifiedDate: restPincode.modifiedDate ? dayjs(restPincode.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestPincode>): HttpResponse<IPincode> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestPincode[]>): HttpResponse<IPincode[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
