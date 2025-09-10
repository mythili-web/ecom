import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IUserRole, NewUserRole } from '../user-role.model';

export type PartialUpdateUserRole = Partial<IUserRole> & Pick<IUserRole, 'id'>;

type RestOf<T extends IUserRole | NewUserRole> = Omit<
  T,
  'assignedAt' | 'expiresAt' | 'suspendedAt' | 'approvedAt' | 'revokedAt' | 'createdDate' | 'modifiedDate'
> & {
  assignedAt?: string | null;
  expiresAt?: string | null;
  suspendedAt?: string | null;
  approvedAt?: string | null;
  revokedAt?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestUserRole = RestOf<IUserRole>;

export type NewRestUserRole = RestOf<NewUserRole>;

export type PartialUpdateRestUserRole = RestOf<PartialUpdateUserRole>;

export type EntityResponseType = HttpResponse<IUserRole>;
export type EntityArrayResponseType = HttpResponse<IUserRole[]>;

@Injectable({ providedIn: 'root' })
export class UserRoleService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/user-roles');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/user-roles');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(userRole: NewUserRole): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(userRole);
    return this.http
      .post<RestUserRole>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(userRole: IUserRole): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(userRole);
    return this.http
      .put<RestUserRole>(`${this.resourceUrl}/${this.getUserRoleIdentifier(userRole)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(userRole: PartialUpdateUserRole): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(userRole);
    return this.http
      .patch<RestUserRole>(`${this.resourceUrl}/${this.getUserRoleIdentifier(userRole)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestUserRole>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestUserRole[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestUserRole[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getUserRoleIdentifier(userRole: Pick<IUserRole, 'id'>): number {
    return userRole.id;
  }

  compareUserRole(o1: Pick<IUserRole, 'id'> | null, o2: Pick<IUserRole, 'id'> | null): boolean {
    return o1 && o2 ? this.getUserRoleIdentifier(o1) === this.getUserRoleIdentifier(o2) : o1 === o2;
  }

  addUserRoleToCollectionIfMissing<Type extends Pick<IUserRole, 'id'>>(
    userRoleCollection: Type[],
    ...userRolesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const userRoles: Type[] = userRolesToCheck.filter(isPresent);
    if (userRoles.length > 0) {
      const userRoleCollectionIdentifiers = userRoleCollection.map(userRoleItem => this.getUserRoleIdentifier(userRoleItem)!);
      const userRolesToAdd = userRoles.filter(userRoleItem => {
        const userRoleIdentifier = this.getUserRoleIdentifier(userRoleItem);
        if (userRoleCollectionIdentifiers.includes(userRoleIdentifier)) {
          return false;
        }
        userRoleCollectionIdentifiers.push(userRoleIdentifier);
        return true;
      });
      return [...userRolesToAdd, ...userRoleCollection];
    }
    return userRoleCollection;
  }

  protected convertDateFromClient<T extends IUserRole | NewUserRole | PartialUpdateUserRole>(userRole: T): RestOf<T> {
    return {
      ...userRole,
      assignedAt: userRole.assignedAt?.toJSON() ?? null,
      expiresAt: userRole.expiresAt?.toJSON() ?? null,
      suspendedAt: userRole.suspendedAt?.toJSON() ?? null,
      approvedAt: userRole.approvedAt?.toJSON() ?? null,
      revokedAt: userRole.revokedAt?.toJSON() ?? null,
      createdDate: userRole.createdDate?.toJSON() ?? null,
      modifiedDate: userRole.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restUserRole: RestUserRole): IUserRole {
    return {
      ...restUserRole,
      assignedAt: restUserRole.assignedAt ? dayjs(restUserRole.assignedAt) : undefined,
      expiresAt: restUserRole.expiresAt ? dayjs(restUserRole.expiresAt) : undefined,
      suspendedAt: restUserRole.suspendedAt ? dayjs(restUserRole.suspendedAt) : undefined,
      approvedAt: restUserRole.approvedAt ? dayjs(restUserRole.approvedAt) : undefined,
      revokedAt: restUserRole.revokedAt ? dayjs(restUserRole.revokedAt) : undefined,
      createdDate: restUserRole.createdDate ? dayjs(restUserRole.createdDate) : undefined,
      modifiedDate: restUserRole.modifiedDate ? dayjs(restUserRole.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestUserRole>): HttpResponse<IUserRole> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestUserRole[]>): HttpResponse<IUserRole[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
