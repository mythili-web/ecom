import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IKnowledgeBase, NewKnowledgeBase } from '../knowledge-base.model';

export type PartialUpdateKnowledgeBase = Partial<IKnowledgeBase> & Pick<IKnowledgeBase, 'id'>;

type RestOf<T extends IKnowledgeBase | NewKnowledgeBase> = Omit<
  T,
  'lastReviewDate' | 'publishDate' | 'expiryDate' | 'createdDate' | 'updatedDate'
> & {
  lastReviewDate?: string | null;
  publishDate?: string | null;
  expiryDate?: string | null;
  createdDate?: string | null;
  updatedDate?: string | null;
};

export type RestKnowledgeBase = RestOf<IKnowledgeBase>;

export type NewRestKnowledgeBase = RestOf<NewKnowledgeBase>;

export type PartialUpdateRestKnowledgeBase = RestOf<PartialUpdateKnowledgeBase>;

export type EntityResponseType = HttpResponse<IKnowledgeBase>;
export type EntityArrayResponseType = HttpResponse<IKnowledgeBase[]>;

@Injectable({ providedIn: 'root' })
export class KnowledgeBaseService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/knowledge-bases');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/knowledge-bases');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(knowledgeBase: NewKnowledgeBase): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(knowledgeBase);
    return this.http
      .post<RestKnowledgeBase>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(knowledgeBase: IKnowledgeBase): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(knowledgeBase);
    return this.http
      .put<RestKnowledgeBase>(`${this.resourceUrl}/${this.getKnowledgeBaseIdentifier(knowledgeBase)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(knowledgeBase: PartialUpdateKnowledgeBase): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(knowledgeBase);
    return this.http
      .patch<RestKnowledgeBase>(`${this.resourceUrl}/${this.getKnowledgeBaseIdentifier(knowledgeBase)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestKnowledgeBase>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestKnowledgeBase[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestKnowledgeBase[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getKnowledgeBaseIdentifier(knowledgeBase: Pick<IKnowledgeBase, 'id'>): number {
    return knowledgeBase.id;
  }

  compareKnowledgeBase(o1: Pick<IKnowledgeBase, 'id'> | null, o2: Pick<IKnowledgeBase, 'id'> | null): boolean {
    return o1 && o2 ? this.getKnowledgeBaseIdentifier(o1) === this.getKnowledgeBaseIdentifier(o2) : o1 === o2;
  }

  addKnowledgeBaseToCollectionIfMissing<Type extends Pick<IKnowledgeBase, 'id'>>(
    knowledgeBaseCollection: Type[],
    ...knowledgeBasesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const knowledgeBases: Type[] = knowledgeBasesToCheck.filter(isPresent);
    if (knowledgeBases.length > 0) {
      const knowledgeBaseCollectionIdentifiers = knowledgeBaseCollection.map(
        knowledgeBaseItem => this.getKnowledgeBaseIdentifier(knowledgeBaseItem)!
      );
      const knowledgeBasesToAdd = knowledgeBases.filter(knowledgeBaseItem => {
        const knowledgeBaseIdentifier = this.getKnowledgeBaseIdentifier(knowledgeBaseItem);
        if (knowledgeBaseCollectionIdentifiers.includes(knowledgeBaseIdentifier)) {
          return false;
        }
        knowledgeBaseCollectionIdentifiers.push(knowledgeBaseIdentifier);
        return true;
      });
      return [...knowledgeBasesToAdd, ...knowledgeBaseCollection];
    }
    return knowledgeBaseCollection;
  }

  protected convertDateFromClient<T extends IKnowledgeBase | NewKnowledgeBase | PartialUpdateKnowledgeBase>(knowledgeBase: T): RestOf<T> {
    return {
      ...knowledgeBase,
      lastReviewDate: knowledgeBase.lastReviewDate?.toJSON() ?? null,
      publishDate: knowledgeBase.publishDate?.toJSON() ?? null,
      expiryDate: knowledgeBase.expiryDate?.toJSON() ?? null,
      createdDate: knowledgeBase.createdDate?.toJSON() ?? null,
      updatedDate: knowledgeBase.updatedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restKnowledgeBase: RestKnowledgeBase): IKnowledgeBase {
    return {
      ...restKnowledgeBase,
      lastReviewDate: restKnowledgeBase.lastReviewDate ? dayjs(restKnowledgeBase.lastReviewDate) : undefined,
      publishDate: restKnowledgeBase.publishDate ? dayjs(restKnowledgeBase.publishDate) : undefined,
      expiryDate: restKnowledgeBase.expiryDate ? dayjs(restKnowledgeBase.expiryDate) : undefined,
      createdDate: restKnowledgeBase.createdDate ? dayjs(restKnowledgeBase.createdDate) : undefined,
      updatedDate: restKnowledgeBase.updatedDate ? dayjs(restKnowledgeBase.updatedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestKnowledgeBase>): HttpResponse<IKnowledgeBase> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestKnowledgeBase[]>): HttpResponse<IKnowledgeBase[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
