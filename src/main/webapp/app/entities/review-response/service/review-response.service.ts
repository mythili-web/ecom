import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IReviewResponse, NewReviewResponse } from '../review-response.model';

export type PartialUpdateReviewResponse = Partial<IReviewResponse> & Pick<IReviewResponse, 'id'>;

type RestOf<T extends IReviewResponse | NewReviewResponse> = Omit<T, 'responseDate'> & {
  responseDate?: string | null;
};

export type RestReviewResponse = RestOf<IReviewResponse>;

export type NewRestReviewResponse = RestOf<NewReviewResponse>;

export type PartialUpdateRestReviewResponse = RestOf<PartialUpdateReviewResponse>;

export type EntityResponseType = HttpResponse<IReviewResponse>;
export type EntityArrayResponseType = HttpResponse<IReviewResponse[]>;

@Injectable({ providedIn: 'root' })
export class ReviewResponseService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/review-responses');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/review-responses');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(reviewResponse: NewReviewResponse): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(reviewResponse);
    return this.http
      .post<RestReviewResponse>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(reviewResponse: IReviewResponse): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(reviewResponse);
    return this.http
      .put<RestReviewResponse>(`${this.resourceUrl}/${this.getReviewResponseIdentifier(reviewResponse)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(reviewResponse: PartialUpdateReviewResponse): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(reviewResponse);
    return this.http
      .patch<RestReviewResponse>(`${this.resourceUrl}/${this.getReviewResponseIdentifier(reviewResponse)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestReviewResponse>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestReviewResponse[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestReviewResponse[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getReviewResponseIdentifier(reviewResponse: Pick<IReviewResponse, 'id'>): number {
    return reviewResponse.id;
  }

  compareReviewResponse(o1: Pick<IReviewResponse, 'id'> | null, o2: Pick<IReviewResponse, 'id'> | null): boolean {
    return o1 && o2 ? this.getReviewResponseIdentifier(o1) === this.getReviewResponseIdentifier(o2) : o1 === o2;
  }

  addReviewResponseToCollectionIfMissing<Type extends Pick<IReviewResponse, 'id'>>(
    reviewResponseCollection: Type[],
    ...reviewResponsesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const reviewResponses: Type[] = reviewResponsesToCheck.filter(isPresent);
    if (reviewResponses.length > 0) {
      const reviewResponseCollectionIdentifiers = reviewResponseCollection.map(
        reviewResponseItem => this.getReviewResponseIdentifier(reviewResponseItem)!
      );
      const reviewResponsesToAdd = reviewResponses.filter(reviewResponseItem => {
        const reviewResponseIdentifier = this.getReviewResponseIdentifier(reviewResponseItem);
        if (reviewResponseCollectionIdentifiers.includes(reviewResponseIdentifier)) {
          return false;
        }
        reviewResponseCollectionIdentifiers.push(reviewResponseIdentifier);
        return true;
      });
      return [...reviewResponsesToAdd, ...reviewResponseCollection];
    }
    return reviewResponseCollection;
  }

  protected convertDateFromClient<T extends IReviewResponse | NewReviewResponse | PartialUpdateReviewResponse>(
    reviewResponse: T
  ): RestOf<T> {
    return {
      ...reviewResponse,
      responseDate: reviewResponse.responseDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restReviewResponse: RestReviewResponse): IReviewResponse {
    return {
      ...restReviewResponse,
      responseDate: restReviewResponse.responseDate ? dayjs(restReviewResponse.responseDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestReviewResponse>): HttpResponse<IReviewResponse> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestReviewResponse[]>): HttpResponse<IReviewResponse[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
