import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IResponseTemplate, NewResponseTemplate } from '../response-template.model';

export type PartialUpdateResponseTemplate = Partial<IResponseTemplate> & Pick<IResponseTemplate, 'id'>;

type RestOf<T extends IResponseTemplate | NewResponseTemplate> = Omit<T, 'lastUsedDate' | 'createdDate' | 'updatedDate'> & {
  lastUsedDate?: string | null;
  createdDate?: string | null;
  updatedDate?: string | null;
};

export type RestResponseTemplate = RestOf<IResponseTemplate>;

export type NewRestResponseTemplate = RestOf<NewResponseTemplate>;

export type PartialUpdateRestResponseTemplate = RestOf<PartialUpdateResponseTemplate>;

export type EntityResponseType = HttpResponse<IResponseTemplate>;
export type EntityArrayResponseType = HttpResponse<IResponseTemplate[]>;

@Injectable({ providedIn: 'root' })
export class ResponseTemplateService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/response-templates');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/response-templates');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(responseTemplate: NewResponseTemplate): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(responseTemplate);
    return this.http
      .post<RestResponseTemplate>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(responseTemplate: IResponseTemplate): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(responseTemplate);
    return this.http
      .put<RestResponseTemplate>(`${this.resourceUrl}/${this.getResponseTemplateIdentifier(responseTemplate)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(responseTemplate: PartialUpdateResponseTemplate): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(responseTemplate);
    return this.http
      .patch<RestResponseTemplate>(`${this.resourceUrl}/${this.getResponseTemplateIdentifier(responseTemplate)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestResponseTemplate>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestResponseTemplate[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestResponseTemplate[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getResponseTemplateIdentifier(responseTemplate: Pick<IResponseTemplate, 'id'>): number {
    return responseTemplate.id;
  }

  compareResponseTemplate(o1: Pick<IResponseTemplate, 'id'> | null, o2: Pick<IResponseTemplate, 'id'> | null): boolean {
    return o1 && o2 ? this.getResponseTemplateIdentifier(o1) === this.getResponseTemplateIdentifier(o2) : o1 === o2;
  }

  addResponseTemplateToCollectionIfMissing<Type extends Pick<IResponseTemplate, 'id'>>(
    responseTemplateCollection: Type[],
    ...responseTemplatesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const responseTemplates: Type[] = responseTemplatesToCheck.filter(isPresent);
    if (responseTemplates.length > 0) {
      const responseTemplateCollectionIdentifiers = responseTemplateCollection.map(
        responseTemplateItem => this.getResponseTemplateIdentifier(responseTemplateItem)!
      );
      const responseTemplatesToAdd = responseTemplates.filter(responseTemplateItem => {
        const responseTemplateIdentifier = this.getResponseTemplateIdentifier(responseTemplateItem);
        if (responseTemplateCollectionIdentifiers.includes(responseTemplateIdentifier)) {
          return false;
        }
        responseTemplateCollectionIdentifiers.push(responseTemplateIdentifier);
        return true;
      });
      return [...responseTemplatesToAdd, ...responseTemplateCollection];
    }
    return responseTemplateCollection;
  }

  protected convertDateFromClient<T extends IResponseTemplate | NewResponseTemplate | PartialUpdateResponseTemplate>(
    responseTemplate: T
  ): RestOf<T> {
    return {
      ...responseTemplate,
      lastUsedDate: responseTemplate.lastUsedDate?.toJSON() ?? null,
      createdDate: responseTemplate.createdDate?.toJSON() ?? null,
      updatedDate: responseTemplate.updatedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restResponseTemplate: RestResponseTemplate): IResponseTemplate {
    return {
      ...restResponseTemplate,
      lastUsedDate: restResponseTemplate.lastUsedDate ? dayjs(restResponseTemplate.lastUsedDate) : undefined,
      createdDate: restResponseTemplate.createdDate ? dayjs(restResponseTemplate.createdDate) : undefined,
      updatedDate: restResponseTemplate.updatedDate ? dayjs(restResponseTemplate.updatedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestResponseTemplate>): HttpResponse<IResponseTemplate> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestResponseTemplate[]>): HttpResponse<IResponseTemplate[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
