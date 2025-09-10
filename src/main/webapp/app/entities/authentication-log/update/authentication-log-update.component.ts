import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { AuthenticationLogFormService, AuthenticationLogFormGroup } from './authentication-log-form.service';
import { IAuthenticationLog } from '../authentication-log.model';
import { AuthenticationLogService } from '../service/authentication-log.service';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { AuthMethod } from 'app/entities/enumerations/auth-method.model';
import { AuthStatus } from 'app/entities/enumerations/auth-status.model';

@Component({
  selector: 'sys-authentication-log-update',
  templateUrl: './authentication-log-update.component.html',
})
export class AuthenticationLogUpdateComponent implements OnInit {
  isSaving = false;
  authenticationLog: IAuthenticationLog | null = null;
  authMethodValues = Object.keys(AuthMethod);
  authStatusValues = Object.keys(AuthStatus);

  countriesSharedCollection: ICountry[] = [];
  usersSharedCollection: IUser[] = [];
  userProfilesSharedCollection: IUserProfile[] = [];

  editForm: AuthenticationLogFormGroup = this.authenticationLogFormService.createAuthenticationLogFormGroup();

  constructor(
    protected authenticationLogService: AuthenticationLogService,
    protected authenticationLogFormService: AuthenticationLogFormService,
    protected countryService: CountryService,
    protected userService: UserService,
    protected userProfileService: UserProfileService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareCountry = (o1: ICountry | null, o2: ICountry | null): boolean => this.countryService.compareCountry(o1, o2);

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ authenticationLog }) => {
      this.authenticationLog = authenticationLog;
      if (authenticationLog) {
        this.updateForm(authenticationLog);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const authenticationLog = this.authenticationLogFormService.getAuthenticationLog(this.editForm);
    if (authenticationLog.id !== null) {
      this.subscribeToSaveResponse(this.authenticationLogService.update(authenticationLog));
    } else {
      this.subscribeToSaveResponse(this.authenticationLogService.create(authenticationLog));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IAuthenticationLog>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(authenticationLog: IAuthenticationLog): void {
    this.authenticationLog = authenticationLog;
    this.authenticationLogFormService.resetForm(this.editForm, authenticationLog);

    this.countriesSharedCollection = this.countryService.addCountryToCollectionIfMissing<ICountry>(
      this.countriesSharedCollection,
      authenticationLog.country
    );
    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      authenticationLog.createdBy,
      authenticationLog.modifiedBy
    );
    this.userProfilesSharedCollection = this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
      this.userProfilesSharedCollection,
      authenticationLog.user
    );
  }

  protected loadRelationshipsOptions(): void {
    this.countryService
      .query()
      .pipe(map((res: HttpResponse<ICountry[]>) => res.body ?? []))
      .pipe(
        map((countries: ICountry[]) =>
          this.countryService.addCountryToCollectionIfMissing<ICountry>(countries, this.authenticationLog?.country)
        )
      )
      .subscribe((countries: ICountry[]) => (this.countriesSharedCollection = countries));

    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.authenticationLog?.createdBy, this.authenticationLog?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, this.authenticationLog?.user)
        )
      )
      .subscribe((userProfiles: IUserProfile[]) => (this.userProfilesSharedCollection = userProfiles));
  }
}
