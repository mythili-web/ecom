import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { ISecurityLevel, NewSecurityLevel } from '../security-level.model';

export type PartialUpdateSecurityLevel = Partial<ISecurityLevel> & Pick<ISecurityLevel, 'id'>;

type RestOf<T extends ISecurityLevel | NewSecurityLevel> = Omit<T, 'createdAt' | 'updatedAt'> & {
  createdAt?: string | null;
  updatedAt?: string | null;
};

export type RestSecurityLevel = RestOf<ISecurityLevel>;

export type NewRestSecurityLevel = RestOf<NewSecurityLevel>;

export type PartialUpdateRestSecurityLevel = RestOf<PartialUpdateSecurityLevel>;

export type EntityResponseType = HttpResponse<ISecurityLevel>;
export type EntityArrayResponseType = HttpResponse<ISecurityLevel[]>;

@Injectable({ providedIn: 'root' })
export class SecurityLevelService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/security-levels');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/security-levels');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(securityLevel: NewSecurityLevel): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(securityLevel);
    return this.http
      .post<RestSecurityLevel>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(securityLevel: ISecurityLevel): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(securityLevel);
    return this.http
      .put<RestSecurityLevel>(`${this.resourceUrl}/${this.getSecurityLevelIdentifier(securityLevel)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(securityLevel: PartialUpdateSecurityLevel): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(securityLevel);
    return this.http
      .patch<RestSecurityLevel>(`${this.resourceUrl}/${this.getSecurityLevelIdentifier(securityLevel)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestSecurityLevel>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestSecurityLevel[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestSecurityLevel[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getSecurityLevelIdentifier(securityLevel: Pick<ISecurityLevel, 'id'>): number {
    return securityLevel.id;
  }

  compareSecurityLevel(o1: Pick<ISecurityLevel, 'id'> | null, o2: Pick<ISecurityLevel, 'id'> | null): boolean {
    return o1 && o2 ? this.getSecurityLevelIdentifier(o1) === this.getSecurityLevelIdentifier(o2) : o1 === o2;
  }

  addSecurityLevelToCollectionIfMissing<Type extends Pick<ISecurityLevel, 'id'>>(
    securityLevelCollection: Type[],
    ...securityLevelsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const securityLevels: Type[] = securityLevelsToCheck.filter(isPresent);
    if (securityLevels.length > 0) {
      const securityLevelCollectionIdentifiers = securityLevelCollection.map(
        securityLevelItem => this.getSecurityLevelIdentifier(securityLevelItem)!
      );
      const securityLevelsToAdd = securityLevels.filter(securityLevelItem => {
        const securityLevelIdentifier = this.getSecurityLevelIdentifier(securityLevelItem);
        if (securityLevelCollectionIdentifiers.includes(securityLevelIdentifier)) {
          return false;
        }
        securityLevelCollectionIdentifiers.push(securityLevelIdentifier);
        return true;
      });
      return [...securityLevelsToAdd, ...securityLevelCollection];
    }
    return securityLevelCollection;
  }

  protected convertDateFromClient<T extends ISecurityLevel | NewSecurityLevel | PartialUpdateSecurityLevel>(securityLevel: T): RestOf<T> {
    return {
      ...securityLevel,
      createdAt: securityLevel.createdAt?.toJSON() ?? null,
      updatedAt: securityLevel.updatedAt?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restSecurityLevel: RestSecurityLevel): ISecurityLevel {
    return {
      ...restSecurityLevel,
      createdAt: restSecurityLevel.createdAt ? dayjs(restSecurityLevel.createdAt) : undefined,
      updatedAt: restSecurityLevel.updatedAt ? dayjs(restSecurityLevel.updatedAt) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestSecurityLevel>): HttpResponse<ISecurityLevel> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestSecurityLevel[]>): HttpResponse<ISecurityLevel[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
