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
import { IInventory, NewInventory } from '../inventory.model';

export type PartialUpdateInventory = Partial<IInventory> & Pick<IInventory, 'id'>;

type RestOf<T extends IInventory | NewInventory> = Omit<
  T,
  'lastRestockedAt' | 'lastSoldAt' | 'expiryDate' | 'createdDate' | 'modifiedDate'
> & {
  lastRestockedAt?: string | null;
  lastSoldAt?: string | null;
  expiryDate?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestInventory = RestOf<IInventory>;

export type NewRestInventory = RestOf<NewInventory>;

export type PartialUpdateRestInventory = RestOf<PartialUpdateInventory>;

export type EntityResponseType = HttpResponse<IInventory>;
export type EntityArrayResponseType = HttpResponse<IInventory[]>;

@Injectable({ providedIn: 'root' })
export class InventoryService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/inventories');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/inventories');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(inventory: NewInventory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(inventory);
    return this.http
      .post<RestInventory>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(inventory: IInventory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(inventory);
    return this.http
      .put<RestInventory>(`${this.resourceUrl}/${this.getInventoryIdentifier(inventory)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(inventory: PartialUpdateInventory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(inventory);
    return this.http
      .patch<RestInventory>(`${this.resourceUrl}/${this.getInventoryIdentifier(inventory)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestInventory>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestInventory[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestInventory[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getInventoryIdentifier(inventory: Pick<IInventory, 'id'>): number {
    return inventory.id;
  }

  compareInventory(o1: Pick<IInventory, 'id'> | null, o2: Pick<IInventory, 'id'> | null): boolean {
    return o1 && o2 ? this.getInventoryIdentifier(o1) === this.getInventoryIdentifier(o2) : o1 === o2;
  }

  addInventoryToCollectionIfMissing<Type extends Pick<IInventory, 'id'>>(
    inventoryCollection: Type[],
    ...inventoriesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const inventories: Type[] = inventoriesToCheck.filter(isPresent);
    if (inventories.length > 0) {
      const inventoryCollectionIdentifiers = inventoryCollection.map(inventoryItem => this.getInventoryIdentifier(inventoryItem)!);
      const inventoriesToAdd = inventories.filter(inventoryItem => {
        const inventoryIdentifier = this.getInventoryIdentifier(inventoryItem);
        if (inventoryCollectionIdentifiers.includes(inventoryIdentifier)) {
          return false;
        }
        inventoryCollectionIdentifiers.push(inventoryIdentifier);
        return true;
      });
      return [...inventoriesToAdd, ...inventoryCollection];
    }
    return inventoryCollection;
  }

  protected convertDateFromClient<T extends IInventory | NewInventory | PartialUpdateInventory>(inventory: T): RestOf<T> {
    return {
      ...inventory,
      lastRestockedAt: inventory.lastRestockedAt?.toJSON() ?? null,
      lastSoldAt: inventory.lastSoldAt?.toJSON() ?? null,
      expiryDate: inventory.expiryDate?.format(DATE_FORMAT) ?? null,
      createdDate: inventory.createdDate?.toJSON() ?? null,
      modifiedDate: inventory.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restInventory: RestInventory): IInventory {
    return {
      ...restInventory,
      lastRestockedAt: restInventory.lastRestockedAt ? dayjs(restInventory.lastRestockedAt) : undefined,
      lastSoldAt: restInventory.lastSoldAt ? dayjs(restInventory.lastSoldAt) : undefined,
      expiryDate: restInventory.expiryDate ? dayjs(restInventory.expiryDate) : undefined,
      createdDate: restInventory.createdDate ? dayjs(restInventory.createdDate) : undefined,
      modifiedDate: restInventory.modifiedDate ? dayjs(restInventory.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestInventory>): HttpResponse<IInventory> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestInventory[]>): HttpResponse<IInventory[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
