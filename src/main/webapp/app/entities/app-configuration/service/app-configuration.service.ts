import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { Search } from 'app/core/request/request.model';
import { IAppConfiguration, NewAppConfiguration } from '../app-configuration.model';

export type PartialUpdateAppConfiguration = Partial<IAppConfiguration> & Pick<IAppConfiguration, 'id'>;

type RestOf<T extends IAppConfiguration | NewAppConfiguration> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestAppConfiguration = RestOf<IAppConfiguration>;

export type NewRestAppConfiguration = RestOf<NewAppConfiguration>;

export type PartialUpdateRestAppConfiguration = RestOf<PartialUpdateAppConfiguration>;

export type EntityResponseType = HttpResponse<IAppConfiguration>;
export type EntityArrayResponseType = HttpResponse<IAppConfiguration[]>;

@Injectable({ providedIn: 'root' })
export class AppConfigurationService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/app-configurations');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/app-configurations');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(appConfiguration: NewAppConfiguration): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(appConfiguration);
    return this.http
      .post<RestAppConfiguration>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(appConfiguration: IAppConfiguration): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(appConfiguration);
    return this.http
      .put<RestAppConfiguration>(`${this.resourceUrl}/${this.getAppConfigurationIdentifier(appConfiguration)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(appConfiguration: PartialUpdateAppConfiguration): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(appConfiguration);
    return this.http
      .patch<RestAppConfiguration>(`${this.resourceUrl}/${this.getAppConfigurationIdentifier(appConfiguration)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestAppConfiguration>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestAppConfiguration[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: Search): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestAppConfiguration[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getAppConfigurationIdentifier(appConfiguration: Pick<IAppConfiguration, 'id'>): number {
    return appConfiguration.id;
  }

  compareAppConfiguration(o1: Pick<IAppConfiguration, 'id'> | null, o2: Pick<IAppConfiguration, 'id'> | null): boolean {
    return o1 && o2 ? this.getAppConfigurationIdentifier(o1) === this.getAppConfigurationIdentifier(o2) : o1 === o2;
  }

  addAppConfigurationToCollectionIfMissing<Type extends Pick<IAppConfiguration, 'id'>>(
    appConfigurationCollection: Type[],
    ...appConfigurationsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const appConfigurations: Type[] = appConfigurationsToCheck.filter(isPresent);
    if (appConfigurations.length > 0) {
      const appConfigurationCollectionIdentifiers = appConfigurationCollection.map(
        appConfigurationItem => this.getAppConfigurationIdentifier(appConfigurationItem)!
      );
      const appConfigurationsToAdd = appConfigurations.filter(appConfigurationItem => {
        const appConfigurationIdentifier = this.getAppConfigurationIdentifier(appConfigurationItem);
        if (appConfigurationCollectionIdentifiers.includes(appConfigurationIdentifier)) {
          return false;
        }
        appConfigurationCollectionIdentifiers.push(appConfigurationIdentifier);
        return true;
      });
      return [...appConfigurationsToAdd, ...appConfigurationCollection];
    }
    return appConfigurationCollection;
  }

  protected convertDateFromClient<T extends IAppConfiguration | NewAppConfiguration | PartialUpdateAppConfiguration>(
    appConfiguration: T
  ): RestOf<T> {
    return {
      ...appConfiguration,
      createdDate: appConfiguration.createdDate?.toJSON() ?? null,
      modifiedDate: appConfiguration.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restAppConfiguration: RestAppConfiguration): IAppConfiguration {
    return {
      ...restAppConfiguration,
      createdDate: restAppConfiguration.createdDate ? dayjs(restAppConfiguration.createdDate) : undefined,
      modifiedDate: restAppConfiguration.modifiedDate ? dayjs(restAppConfiguration.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestAppConfiguration>): HttpResponse<IAppConfiguration> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestAppConfiguration[]>): HttpResponse<IAppConfiguration[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
