import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IProductAvailability, NewProductAvailability } from '../product-availability.model';

export type PartialUpdateProductAvailability = Partial<IProductAvailability> & Pick<IProductAvailability, 'id'>;

type RestOf<T extends IProductAvailability | NewProductAvailability> = Omit<
  T,
  'availableFromDate' | 'availableToDate' | 'createdDate' | 'modifiedDate'
> & {
  availableFromDate?: string | null;
  availableToDate?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestProductAvailability = RestOf<IProductAvailability>;

export type NewRestProductAvailability = RestOf<NewProductAvailability>;

export type PartialUpdateRestProductAvailability = RestOf<PartialUpdateProductAvailability>;

export type EntityResponseType = HttpResponse<IProductAvailability>;
export type EntityArrayResponseType = HttpResponse<IProductAvailability[]>;

@Injectable({ providedIn: 'root' })
export class ProductAvailabilityService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/product-availabilities');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/product-availabilities');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(productAvailability: NewProductAvailability): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productAvailability);
    return this.http
      .post<RestProductAvailability>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(productAvailability: IProductAvailability): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productAvailability);
    return this.http
      .put<RestProductAvailability>(`${this.resourceUrl}/${this.getProductAvailabilityIdentifier(productAvailability)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(productAvailability: PartialUpdateProductAvailability): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productAvailability);
    return this.http
      .patch<RestProductAvailability>(`${this.resourceUrl}/${this.getProductAvailabilityIdentifier(productAvailability)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestProductAvailability>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestProductAvailability[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestProductAvailability[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getProductAvailabilityIdentifier(productAvailability: Pick<IProductAvailability, 'id'>): number {
    return productAvailability.id;
  }

  compareProductAvailability(o1: Pick<IProductAvailability, 'id'> | null, o2: Pick<IProductAvailability, 'id'> | null): boolean {
    return o1 && o2 ? this.getProductAvailabilityIdentifier(o1) === this.getProductAvailabilityIdentifier(o2) : o1 === o2;
  }

  addProductAvailabilityToCollectionIfMissing<Type extends Pick<IProductAvailability, 'id'>>(
    productAvailabilityCollection: Type[],
    ...productAvailabilitiesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const productAvailabilities: Type[] = productAvailabilitiesToCheck.filter(isPresent);
    if (productAvailabilities.length > 0) {
      const productAvailabilityCollectionIdentifiers = productAvailabilityCollection.map(
        productAvailabilityItem => this.getProductAvailabilityIdentifier(productAvailabilityItem)!
      );
      const productAvailabilitiesToAdd = productAvailabilities.filter(productAvailabilityItem => {
        const productAvailabilityIdentifier = this.getProductAvailabilityIdentifier(productAvailabilityItem);
        if (productAvailabilityCollectionIdentifiers.includes(productAvailabilityIdentifier)) {
          return false;
        }
        productAvailabilityCollectionIdentifiers.push(productAvailabilityIdentifier);
        return true;
      });
      return [...productAvailabilitiesToAdd, ...productAvailabilityCollection];
    }
    return productAvailabilityCollection;
  }

  protected convertDateFromClient<T extends IProductAvailability | NewProductAvailability | PartialUpdateProductAvailability>(
    productAvailability: T
  ): RestOf<T> {
    return {
      ...productAvailability,
      availableFromDate: productAvailability.availableFromDate?.toJSON() ?? null,
      availableToDate: productAvailability.availableToDate?.toJSON() ?? null,
      createdDate: productAvailability.createdDate?.toJSON() ?? null,
      modifiedDate: productAvailability.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restProductAvailability: RestProductAvailability): IProductAvailability {
    return {
      ...restProductAvailability,
      availableFromDate: restProductAvailability.availableFromDate ? dayjs(restProductAvailability.availableFromDate) : undefined,
      availableToDate: restProductAvailability.availableToDate ? dayjs(restProductAvailability.availableToDate) : undefined,
      createdDate: restProductAvailability.createdDate ? dayjs(restProductAvailability.createdDate) : undefined,
      modifiedDate: restProductAvailability.modifiedDate ? dayjs(restProductAvailability.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestProductAvailability>): HttpResponse<IProductAvailability> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestProductAvailability[]>): HttpResponse<IProductAvailability[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
