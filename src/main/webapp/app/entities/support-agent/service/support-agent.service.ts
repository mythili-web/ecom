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
import { ISupportAgent, NewSupportAgent } from '../support-agent.model';

export type PartialUpdateSupportAgent = Partial<ISupportAgent> & Pick<ISupportAgent, 'id'>;

type RestOf<T extends ISupportAgent | NewSupportAgent> = Omit<T, 'hireDate' | 'lastLoginDate' | 'createdDate' | 'updatedDate'> & {
  hireDate?: string | null;
  lastLoginDate?: string | null;
  createdDate?: string | null;
  updatedDate?: string | null;
};

export type RestSupportAgent = RestOf<ISupportAgent>;

export type NewRestSupportAgent = RestOf<NewSupportAgent>;

export type PartialUpdateRestSupportAgent = RestOf<PartialUpdateSupportAgent>;

export type EntityResponseType = HttpResponse<ISupportAgent>;
export type EntityArrayResponseType = HttpResponse<ISupportAgent[]>;

@Injectable({ providedIn: 'root' })
export class SupportAgentService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/support-agents');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/support-agents');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(supportAgent: NewSupportAgent): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(supportAgent);
    return this.http
      .post<RestSupportAgent>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(supportAgent: ISupportAgent): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(supportAgent);
    return this.http
      .put<RestSupportAgent>(`${this.resourceUrl}/${this.getSupportAgentIdentifier(supportAgent)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(supportAgent: PartialUpdateSupportAgent): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(supportAgent);
    return this.http
      .patch<RestSupportAgent>(`${this.resourceUrl}/${this.getSupportAgentIdentifier(supportAgent)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestSupportAgent>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestSupportAgent[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestSupportAgent[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getSupportAgentIdentifier(supportAgent: Pick<ISupportAgent, 'id'>): number {
    return supportAgent.id;
  }

  compareSupportAgent(o1: Pick<ISupportAgent, 'id'> | null, o2: Pick<ISupportAgent, 'id'> | null): boolean {
    return o1 && o2 ? this.getSupportAgentIdentifier(o1) === this.getSupportAgentIdentifier(o2) : o1 === o2;
  }

  addSupportAgentToCollectionIfMissing<Type extends Pick<ISupportAgent, 'id'>>(
    supportAgentCollection: Type[],
    ...supportAgentsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const supportAgents: Type[] = supportAgentsToCheck.filter(isPresent);
    if (supportAgents.length > 0) {
      const supportAgentCollectionIdentifiers = supportAgentCollection.map(
        supportAgentItem => this.getSupportAgentIdentifier(supportAgentItem)!
      );
      const supportAgentsToAdd = supportAgents.filter(supportAgentItem => {
        const supportAgentIdentifier = this.getSupportAgentIdentifier(supportAgentItem);
        if (supportAgentCollectionIdentifiers.includes(supportAgentIdentifier)) {
          return false;
        }
        supportAgentCollectionIdentifiers.push(supportAgentIdentifier);
        return true;
      });
      return [...supportAgentsToAdd, ...supportAgentCollection];
    }
    return supportAgentCollection;
  }

  protected convertDateFromClient<T extends ISupportAgent | NewSupportAgent | PartialUpdateSupportAgent>(supportAgent: T): RestOf<T> {
    return {
      ...supportAgent,
      hireDate: supportAgent.hireDate?.format(DATE_FORMAT) ?? null,
      lastLoginDate: supportAgent.lastLoginDate?.toJSON() ?? null,
      createdDate: supportAgent.createdDate?.toJSON() ?? null,
      updatedDate: supportAgent.updatedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restSupportAgent: RestSupportAgent): ISupportAgent {
    return {
      ...restSupportAgent,
      hireDate: restSupportAgent.hireDate ? dayjs(restSupportAgent.hireDate) : undefined,
      lastLoginDate: restSupportAgent.lastLoginDate ? dayjs(restSupportAgent.lastLoginDate) : undefined,
      createdDate: restSupportAgent.createdDate ? dayjs(restSupportAgent.createdDate) : undefined,
      updatedDate: restSupportAgent.updatedDate ? dayjs(restSupportAgent.updatedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestSupportAgent>): HttpResponse<ISupportAgent> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestSupportAgent[]>): HttpResponse<ISupportAgent[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
