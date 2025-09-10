import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IRegionalPaymentMethod, NewRegionalPaymentMethod } from '../regional-payment-method.model';

export type PartialUpdateRegionalPaymentMethod = Partial<IRegionalPaymentMethod> & Pick<IRegionalPaymentMethod, 'id'>;

export type EntityResponseType = HttpResponse<IRegionalPaymentMethod>;
export type EntityArrayResponseType = HttpResponse<IRegionalPaymentMethod[]>;

@Injectable({ providedIn: 'root' })
export class RegionalPaymentMethodService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/regional-payment-methods');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/regional-payment-methods');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(regionalPaymentMethod: NewRegionalPaymentMethod): Observable<EntityResponseType> {
    return this.http.post<IRegionalPaymentMethod>(this.resourceUrl, regionalPaymentMethod, { observe: 'response' });
  }

  update(regionalPaymentMethod: IRegionalPaymentMethod): Observable<EntityResponseType> {
    return this.http.put<IRegionalPaymentMethod>(
      `${this.resourceUrl}/${this.getRegionalPaymentMethodIdentifier(regionalPaymentMethod)}`,
      regionalPaymentMethod,
      { observe: 'response' }
    );
  }

  partialUpdate(regionalPaymentMethod: PartialUpdateRegionalPaymentMethod): Observable<EntityResponseType> {
    return this.http.patch<IRegionalPaymentMethod>(
      `${this.resourceUrl}/${this.getRegionalPaymentMethodIdentifier(regionalPaymentMethod)}`,
      regionalPaymentMethod,
      { observe: 'response' }
    );
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http.get<IRegionalPaymentMethod>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<IRegionalPaymentMethod[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<IRegionalPaymentMethod[]>(this.resourceSearchUrl, { params: options, observe: 'response' });
  }

  getRegionalPaymentMethodIdentifier(regionalPaymentMethod: Pick<IRegionalPaymentMethod, 'id'>): number {
    return regionalPaymentMethod.id;
  }

  compareRegionalPaymentMethod(o1: Pick<IRegionalPaymentMethod, 'id'> | null, o2: Pick<IRegionalPaymentMethod, 'id'> | null): boolean {
    return o1 && o2 ? this.getRegionalPaymentMethodIdentifier(o1) === this.getRegionalPaymentMethodIdentifier(o2) : o1 === o2;
  }

  addRegionalPaymentMethodToCollectionIfMissing<Type extends Pick<IRegionalPaymentMethod, 'id'>>(
    regionalPaymentMethodCollection: Type[],
    ...regionalPaymentMethodsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const regionalPaymentMethods: Type[] = regionalPaymentMethodsToCheck.filter(isPresent);
    if (regionalPaymentMethods.length > 0) {
      const regionalPaymentMethodCollectionIdentifiers = regionalPaymentMethodCollection.map(
        regionalPaymentMethodItem => this.getRegionalPaymentMethodIdentifier(regionalPaymentMethodItem)!
      );
      const regionalPaymentMethodsToAdd = regionalPaymentMethods.filter(regionalPaymentMethodItem => {
        const regionalPaymentMethodIdentifier = this.getRegionalPaymentMethodIdentifier(regionalPaymentMethodItem);
        if (regionalPaymentMethodCollectionIdentifiers.includes(regionalPaymentMethodIdentifier)) {
          return false;
        }
        regionalPaymentMethodCollectionIdentifiers.push(regionalPaymentMethodIdentifier);
        return true;
      });
      return [...regionalPaymentMethodsToAdd, ...regionalPaymentMethodCollection];
    }
    return regionalPaymentMethodCollection;
  }
}
