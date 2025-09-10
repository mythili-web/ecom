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
import { IRegionalInventory, NewRegionalInventory } from '../regional-inventory.model';

export type PartialUpdateRegionalInventory = Partial<IRegionalInventory> & Pick<IRegionalInventory, 'id'>;

type RestOf<T extends IRegionalInventory | NewRegionalInventory> = Omit<T, 'lastRestockedAt' | 'lastSoldAt' | 'expiryDate'> & {
  lastRestockedAt?: string | null;
  lastSoldAt?: string | null;
  expiryDate?: string | null;
};

export type RestRegionalInventory = RestOf<IRegionalInventory>;

export type NewRestRegionalInventory = RestOf<NewRegionalInventory>;

export type PartialUpdateRestRegionalInventory = RestOf<PartialUpdateRegionalInventory>;

export type EntityResponseType = HttpResponse<IRegionalInventory>;
export type EntityArrayResponseType = HttpResponse<IRegionalInventory[]>;

@Injectable({ providedIn: 'root' })
export class RegionalInventoryService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/regional-inventories');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/regional-inventories');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(regionalInventory: NewRegionalInventory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(regionalInventory);
    return this.http
      .post<RestRegionalInventory>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(regionalInventory: IRegionalInventory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(regionalInventory);
    return this.http
      .put<RestRegionalInventory>(`${this.resourceUrl}/${this.getRegionalInventoryIdentifier(regionalInventory)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(regionalInventory: PartialUpdateRegionalInventory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(regionalInventory);
    return this.http
      .patch<RestRegionalInventory>(`${this.resourceUrl}/${this.getRegionalInventoryIdentifier(regionalInventory)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestRegionalInventory>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestRegionalInventory[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestRegionalInventory[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getRegionalInventoryIdentifier(regionalInventory: Pick<IRegionalInventory, 'id'>): number {
    return regionalInventory.id;
  }

  compareRegionalInventory(o1: Pick<IRegionalInventory, 'id'> | null, o2: Pick<IRegionalInventory, 'id'> | null): boolean {
    return o1 && o2 ? this.getRegionalInventoryIdentifier(o1) === this.getRegionalInventoryIdentifier(o2) : o1 === o2;
  }

  addRegionalInventoryToCollectionIfMissing<Type extends Pick<IRegionalInventory, 'id'>>(
    regionalInventoryCollection: Type[],
    ...regionalInventoriesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const regionalInventories: Type[] = regionalInventoriesToCheck.filter(isPresent);
    if (regionalInventories.length > 0) {
      const regionalInventoryCollectionIdentifiers = regionalInventoryCollection.map(
        regionalInventoryItem => this.getRegionalInventoryIdentifier(regionalInventoryItem)!
      );
      const regionalInventoriesToAdd = regionalInventories.filter(regionalInventoryItem => {
        const regionalInventoryIdentifier = this.getRegionalInventoryIdentifier(regionalInventoryItem);
        if (regionalInventoryCollectionIdentifiers.includes(regionalInventoryIdentifier)) {
          return false;
        }
        regionalInventoryCollectionIdentifiers.push(regionalInventoryIdentifier);
        return true;
      });
      return [...regionalInventoriesToAdd, ...regionalInventoryCollection];
    }
    return regionalInventoryCollection;
  }

  protected convertDateFromClient<T extends IRegionalInventory | NewRegionalInventory | PartialUpdateRegionalInventory>(
    regionalInventory: T
  ): RestOf<T> {
    return {
      ...regionalInventory,
      lastRestockedAt: regionalInventory.lastRestockedAt?.toJSON() ?? null,
      lastSoldAt: regionalInventory.lastSoldAt?.toJSON() ?? null,
      expiryDate: regionalInventory.expiryDate?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertDateFromServer(restRegionalInventory: RestRegionalInventory): IRegionalInventory {
    return {
      ...restRegionalInventory,
      lastRestockedAt: restRegionalInventory.lastRestockedAt ? dayjs(restRegionalInventory.lastRestockedAt) : undefined,
      lastSoldAt: restRegionalInventory.lastSoldAt ? dayjs(restRegionalInventory.lastSoldAt) : undefined,
      expiryDate: restRegionalInventory.expiryDate ? dayjs(restRegionalInventory.expiryDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestRegionalInventory>): HttpResponse<IRegionalInventory> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestRegionalInventory[]>): HttpResponse<IRegionalInventory[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
