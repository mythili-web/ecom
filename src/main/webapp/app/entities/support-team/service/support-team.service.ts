import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { ISupportTeam, NewSupportTeam } from '../support-team.model';

export type PartialUpdateSupportTeam = Partial<ISupportTeam> & Pick<ISupportTeam, 'id'>;

type RestOf<T extends ISupportTeam | NewSupportTeam> = Omit<T, 'createdDate' | 'updatedDate'> & {
  createdDate?: string | null;
  updatedDate?: string | null;
};

export type RestSupportTeam = RestOf<ISupportTeam>;

export type NewRestSupportTeam = RestOf<NewSupportTeam>;

export type PartialUpdateRestSupportTeam = RestOf<PartialUpdateSupportTeam>;

export type EntityResponseType = HttpResponse<ISupportTeam>;
export type EntityArrayResponseType = HttpResponse<ISupportTeam[]>;

@Injectable({ providedIn: 'root' })
export class SupportTeamService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/support-teams');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/support-teams');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(supportTeam: NewSupportTeam): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(supportTeam);
    return this.http
      .post<RestSupportTeam>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(supportTeam: ISupportTeam): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(supportTeam);
    return this.http
      .put<RestSupportTeam>(`${this.resourceUrl}/${this.getSupportTeamIdentifier(supportTeam)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(supportTeam: PartialUpdateSupportTeam): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(supportTeam);
    return this.http
      .patch<RestSupportTeam>(`${this.resourceUrl}/${this.getSupportTeamIdentifier(supportTeam)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestSupportTeam>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestSupportTeam[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestSupportTeam[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getSupportTeamIdentifier(supportTeam: Pick<ISupportTeam, 'id'>): number {
    return supportTeam.id;
  }

  compareSupportTeam(o1: Pick<ISupportTeam, 'id'> | null, o2: Pick<ISupportTeam, 'id'> | null): boolean {
    return o1 && o2 ? this.getSupportTeamIdentifier(o1) === this.getSupportTeamIdentifier(o2) : o1 === o2;
  }

  addSupportTeamToCollectionIfMissing<Type extends Pick<ISupportTeam, 'id'>>(
    supportTeamCollection: Type[],
    ...supportTeamsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const supportTeams: Type[] = supportTeamsToCheck.filter(isPresent);
    if (supportTeams.length > 0) {
      const supportTeamCollectionIdentifiers = supportTeamCollection.map(
        supportTeamItem => this.getSupportTeamIdentifier(supportTeamItem)!
      );
      const supportTeamsToAdd = supportTeams.filter(supportTeamItem => {
        const supportTeamIdentifier = this.getSupportTeamIdentifier(supportTeamItem);
        if (supportTeamCollectionIdentifiers.includes(supportTeamIdentifier)) {
          return false;
        }
        supportTeamCollectionIdentifiers.push(supportTeamIdentifier);
        return true;
      });
      return [...supportTeamsToAdd, ...supportTeamCollection];
    }
    return supportTeamCollection;
  }

  protected convertDateFromClient<T extends ISupportTeam | NewSupportTeam | PartialUpdateSupportTeam>(supportTeam: T): RestOf<T> {
    return {
      ...supportTeam,
      createdDate: supportTeam.createdDate?.toJSON() ?? null,
      updatedDate: supportTeam.updatedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restSupportTeam: RestSupportTeam): ISupportTeam {
    return {
      ...restSupportTeam,
      createdDate: restSupportTeam.createdDate ? dayjs(restSupportTeam.createdDate) : undefined,
      updatedDate: restSupportTeam.updatedDate ? dayjs(restSupportTeam.updatedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestSupportTeam>): HttpResponse<ISupportTeam> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestSupportTeam[]>): HttpResponse<ISupportTeam[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
