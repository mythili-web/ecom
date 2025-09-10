import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IOtpVerification, NewOtpVerification } from '../otp-verification.model';

export type PartialUpdateOtpVerification = Partial<IOtpVerification> & Pick<IOtpVerification, 'id'>;

type RestOf<T extends IOtpVerification | NewOtpVerification> = Omit<
  T,
  'generatedAt' | 'expiresAt' | 'verifiedAt' | 'createdDate' | 'modifiedDate'
> & {
  generatedAt?: string | null;
  expiresAt?: string | null;
  verifiedAt?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestOtpVerification = RestOf<IOtpVerification>;

export type NewRestOtpVerification = RestOf<NewOtpVerification>;

export type PartialUpdateRestOtpVerification = RestOf<PartialUpdateOtpVerification>;

export type EntityResponseType = HttpResponse<IOtpVerification>;
export type EntityArrayResponseType = HttpResponse<IOtpVerification[]>;

@Injectable({ providedIn: 'root' })
export class OtpVerificationService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/otp-verifications');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/otp-verifications');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(otpVerification: NewOtpVerification): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(otpVerification);
    return this.http
      .post<RestOtpVerification>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(otpVerification: IOtpVerification): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(otpVerification);
    return this.http
      .put<RestOtpVerification>(`${this.resourceUrl}/${this.getOtpVerificationIdentifier(otpVerification)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(otpVerification: PartialUpdateOtpVerification): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(otpVerification);
    return this.http
      .patch<RestOtpVerification>(`${this.resourceUrl}/${this.getOtpVerificationIdentifier(otpVerification)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestOtpVerification>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestOtpVerification[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestOtpVerification[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getOtpVerificationIdentifier(otpVerification: Pick<IOtpVerification, 'id'>): number {
    return otpVerification.id;
  }

  compareOtpVerification(o1: Pick<IOtpVerification, 'id'> | null, o2: Pick<IOtpVerification, 'id'> | null): boolean {
    return o1 && o2 ? this.getOtpVerificationIdentifier(o1) === this.getOtpVerificationIdentifier(o2) : o1 === o2;
  }

  addOtpVerificationToCollectionIfMissing<Type extends Pick<IOtpVerification, 'id'>>(
    otpVerificationCollection: Type[],
    ...otpVerificationsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const otpVerifications: Type[] = otpVerificationsToCheck.filter(isPresent);
    if (otpVerifications.length > 0) {
      const otpVerificationCollectionIdentifiers = otpVerificationCollection.map(
        otpVerificationItem => this.getOtpVerificationIdentifier(otpVerificationItem)!
      );
      const otpVerificationsToAdd = otpVerifications.filter(otpVerificationItem => {
        const otpVerificationIdentifier = this.getOtpVerificationIdentifier(otpVerificationItem);
        if (otpVerificationCollectionIdentifiers.includes(otpVerificationIdentifier)) {
          return false;
        }
        otpVerificationCollectionIdentifiers.push(otpVerificationIdentifier);
        return true;
      });
      return [...otpVerificationsToAdd, ...otpVerificationCollection];
    }
    return otpVerificationCollection;
  }

  protected convertDateFromClient<T extends IOtpVerification | NewOtpVerification | PartialUpdateOtpVerification>(
    otpVerification: T
  ): RestOf<T> {
    return {
      ...otpVerification,
      generatedAt: otpVerification.generatedAt?.toJSON() ?? null,
      expiresAt: otpVerification.expiresAt?.toJSON() ?? null,
      verifiedAt: otpVerification.verifiedAt?.toJSON() ?? null,
      createdDate: otpVerification.createdDate?.toJSON() ?? null,
      modifiedDate: otpVerification.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restOtpVerification: RestOtpVerification): IOtpVerification {
    return {
      ...restOtpVerification,
      generatedAt: restOtpVerification.generatedAt ? dayjs(restOtpVerification.generatedAt) : undefined,
      expiresAt: restOtpVerification.expiresAt ? dayjs(restOtpVerification.expiresAt) : undefined,
      verifiedAt: restOtpVerification.verifiedAt ? dayjs(restOtpVerification.verifiedAt) : undefined,
      createdDate: restOtpVerification.createdDate ? dayjs(restOtpVerification.createdDate) : undefined,
      modifiedDate: restOtpVerification.modifiedDate ? dayjs(restOtpVerification.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestOtpVerification>): HttpResponse<IOtpVerification> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestOtpVerification[]>): HttpResponse<IOtpVerification[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
