import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IBanner, NewBanner } from '../banner.model';

export type PartialUpdateBanner = Partial<IBanner> & Pick<IBanner, 'id'>;

type RestOf<T extends IBanner | NewBanner> = Omit<T, 'startDate' | 'endDate'> & {
  startDate?: string | null;
  endDate?: string | null;
};

export type RestBanner = RestOf<IBanner>;

export type NewRestBanner = RestOf<NewBanner>;

export type PartialUpdateRestBanner = RestOf<PartialUpdateBanner>;

export type EntityResponseType = HttpResponse<IBanner>;
export type EntityArrayResponseType = HttpResponse<IBanner[]>;

@Injectable({ providedIn: 'root' })
export class BannerService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/banners');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/banners');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(banner: NewBanner): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(banner);
    return this.http
      .post<RestBanner>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(banner: IBanner): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(banner);
    return this.http
      .put<RestBanner>(`${this.resourceUrl}/${this.getBannerIdentifier(banner)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(banner: PartialUpdateBanner): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(banner);
    return this.http
      .patch<RestBanner>(`${this.resourceUrl}/${this.getBannerIdentifier(banner)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestBanner>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestBanner[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestBanner[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getBannerIdentifier(banner: Pick<IBanner, 'id'>): number {
    return banner.id;
  }

  compareBanner(o1: Pick<IBanner, 'id'> | null, o2: Pick<IBanner, 'id'> | null): boolean {
    return o1 && o2 ? this.getBannerIdentifier(o1) === this.getBannerIdentifier(o2) : o1 === o2;
  }

  addBannerToCollectionIfMissing<Type extends Pick<IBanner, 'id'>>(
    bannerCollection: Type[],
    ...bannersToCheck: (Type | null | undefined)[]
  ): Type[] {
    const banners: Type[] = bannersToCheck.filter(isPresent);
    if (banners.length > 0) {
      const bannerCollectionIdentifiers = bannerCollection.map(bannerItem => this.getBannerIdentifier(bannerItem)!);
      const bannersToAdd = banners.filter(bannerItem => {
        const bannerIdentifier = this.getBannerIdentifier(bannerItem);
        if (bannerCollectionIdentifiers.includes(bannerIdentifier)) {
          return false;
        }
        bannerCollectionIdentifiers.push(bannerIdentifier);
        return true;
      });
      return [...bannersToAdd, ...bannerCollection];
    }
    return bannerCollection;
  }

  protected convertDateFromClient<T extends IBanner | NewBanner | PartialUpdateBanner>(banner: T): RestOf<T> {
    return {
      ...banner,
      startDate: banner.startDate?.toJSON() ?? null,
      endDate: banner.endDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restBanner: RestBanner): IBanner {
    return {
      ...restBanner,
      startDate: restBanner.startDate ? dayjs(restBanner.startDate) : undefined,
      endDate: restBanner.endDate ? dayjs(restBanner.endDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestBanner>): HttpResponse<IBanner> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestBanner[]>): HttpResponse<IBanner[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
