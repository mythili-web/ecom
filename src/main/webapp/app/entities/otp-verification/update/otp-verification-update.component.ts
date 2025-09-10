import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { OtpVerificationFormService, OtpVerificationFormGroup } from './otp-verification-form.service';
import { IOtpVerification } from '../otp-verification.model';
import { OtpVerificationService } from '../service/otp-verification.service';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { OtpType } from 'app/entities/enumerations/otp-type.model';
import { OtpPurpose } from 'app/entities/enumerations/otp-purpose.model';

@Component({
  selector: 'sys-otp-verification-update',
  templateUrl: './otp-verification-update.component.html',
})
export class OtpVerificationUpdateComponent implements OnInit {
  isSaving = false;
  otpVerification: IOtpVerification | null = null;
  otpTypeValues = Object.keys(OtpType);
  otpPurposeValues = Object.keys(OtpPurpose);

  countriesSharedCollection: ICountry[] = [];
  usersSharedCollection: IUser[] = [];
  userProfilesSharedCollection: IUserProfile[] = [];

  editForm: OtpVerificationFormGroup = this.otpVerificationFormService.createOtpVerificationFormGroup();

  constructor(
    protected otpVerificationService: OtpVerificationService,
    protected otpVerificationFormService: OtpVerificationFormService,
    protected countryService: CountryService,
    protected userService: UserService,
    protected userProfileService: UserProfileService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareCountry = (o1: ICountry | null, o2: ICountry | null): boolean => this.countryService.compareCountry(o1, o2);

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ otpVerification }) => {
      this.otpVerification = otpVerification;
      if (otpVerification) {
        this.updateForm(otpVerification);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const otpVerification = this.otpVerificationFormService.getOtpVerification(this.editForm);
    if (otpVerification.id !== null) {
      this.subscribeToSaveResponse(this.otpVerificationService.update(otpVerification));
    } else {
      this.subscribeToSaveResponse(this.otpVerificationService.create(otpVerification));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IOtpVerification>>): void {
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

  protected updateForm(otpVerification: IOtpVerification): void {
    this.otpVerification = otpVerification;
    this.otpVerificationFormService.resetForm(this.editForm, otpVerification);

    this.countriesSharedCollection = this.countryService.addCountryToCollectionIfMissing<ICountry>(
      this.countriesSharedCollection,
      otpVerification.country
    );
    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      otpVerification.createdBy,
      otpVerification.modifiedBy
    );
    this.userProfilesSharedCollection = this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
      this.userProfilesSharedCollection,
      otpVerification.user
    );
  }

  protected loadRelationshipsOptions(): void {
    this.countryService
      .query()
      .pipe(map((res: HttpResponse<ICountry[]>) => res.body ?? []))
      .pipe(
        map((countries: ICountry[]) =>
          this.countryService.addCountryToCollectionIfMissing<ICountry>(countries, this.otpVerification?.country)
        )
      )
      .subscribe((countries: ICountry[]) => (this.countriesSharedCollection = countries));

    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.otpVerification?.createdBy, this.otpVerification?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, this.otpVerification?.user)
        )
      )
      .subscribe((userProfiles: IUserProfile[]) => (this.userProfilesSharedCollection = userProfiles));
  }
}
