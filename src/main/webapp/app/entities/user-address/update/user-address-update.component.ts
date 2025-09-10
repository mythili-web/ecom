import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { UserAddressFormService, UserAddressFormGroup } from './user-address-form.service';
import { IUserAddress } from '../user-address.model';
import { UserAddressService } from '../service/user-address.service';
import { ICity } from 'app/entities/city/city.model';
import { CityService } from 'app/entities/city/service/city.service';
import { IState } from 'app/entities/state/state.model';
import { StateService } from 'app/entities/state/service/state.service';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';
import { IPincode } from 'app/entities/pincode/pincode.model';
import { PincodeService } from 'app/entities/pincode/service/pincode.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { AddressType } from 'app/entities/enumerations/address-type.model';

@Component({
  selector: 'sys-user-address-update',
  templateUrl: './user-address-update.component.html',
})
export class UserAddressUpdateComponent implements OnInit {
  isSaving = false;
  userAddress: IUserAddress | null = null;
  addressTypeValues = Object.keys(AddressType);

  citiesSharedCollection: ICity[] = [];
  statesSharedCollection: IState[] = [];
  countriesSharedCollection: ICountry[] = [];
  pincodesSharedCollection: IPincode[] = [];
  usersSharedCollection: IUser[] = [];
  userProfilesSharedCollection: IUserProfile[] = [];

  editForm: UserAddressFormGroup = this.userAddressFormService.createUserAddressFormGroup();

  constructor(
    protected userAddressService: UserAddressService,
    protected userAddressFormService: UserAddressFormService,
    protected cityService: CityService,
    protected stateService: StateService,
    protected countryService: CountryService,
    protected pincodeService: PincodeService,
    protected userService: UserService,
    protected userProfileService: UserProfileService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareCity = (o1: ICity | null, o2: ICity | null): boolean => this.cityService.compareCity(o1, o2);

  compareState = (o1: IState | null, o2: IState | null): boolean => this.stateService.compareState(o1, o2);

  compareCountry = (o1: ICountry | null, o2: ICountry | null): boolean => this.countryService.compareCountry(o1, o2);

  comparePincode = (o1: IPincode | null, o2: IPincode | null): boolean => this.pincodeService.comparePincode(o1, o2);

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ userAddress }) => {
      this.userAddress = userAddress;
      if (userAddress) {
        this.updateForm(userAddress);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const userAddress = this.userAddressFormService.getUserAddress(this.editForm);
    if (userAddress.id !== null) {
      this.subscribeToSaveResponse(this.userAddressService.update(userAddress));
    } else {
      this.subscribeToSaveResponse(this.userAddressService.create(userAddress));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IUserAddress>>): void {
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

  protected updateForm(userAddress: IUserAddress): void {
    this.userAddress = userAddress;
    this.userAddressFormService.resetForm(this.editForm, userAddress);

    this.citiesSharedCollection = this.cityService.addCityToCollectionIfMissing<ICity>(this.citiesSharedCollection, userAddress.city);
    this.statesSharedCollection = this.stateService.addStateToCollectionIfMissing<IState>(this.statesSharedCollection, userAddress.state);
    this.countriesSharedCollection = this.countryService.addCountryToCollectionIfMissing<ICountry>(
      this.countriesSharedCollection,
      userAddress.country
    );
    this.pincodesSharedCollection = this.pincodeService.addPincodeToCollectionIfMissing<IPincode>(
      this.pincodesSharedCollection,
      userAddress.pincode
    );
    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      userAddress.createdBy,
      userAddress.modifiedBy
    );
    this.userProfilesSharedCollection = this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
      this.userProfilesSharedCollection,
      userAddress.user
    );
  }

  protected loadRelationshipsOptions(): void {
    this.cityService
      .query()
      .pipe(map((res: HttpResponse<ICity[]>) => res.body ?? []))
      .pipe(map((cities: ICity[]) => this.cityService.addCityToCollectionIfMissing<ICity>(cities, this.userAddress?.city)))
      .subscribe((cities: ICity[]) => (this.citiesSharedCollection = cities));

    this.stateService
      .query()
      .pipe(map((res: HttpResponse<IState[]>) => res.body ?? []))
      .pipe(map((states: IState[]) => this.stateService.addStateToCollectionIfMissing<IState>(states, this.userAddress?.state)))
      .subscribe((states: IState[]) => (this.statesSharedCollection = states));

    this.countryService
      .query()
      .pipe(map((res: HttpResponse<ICountry[]>) => res.body ?? []))
      .pipe(
        map((countries: ICountry[]) => this.countryService.addCountryToCollectionIfMissing<ICountry>(countries, this.userAddress?.country))
      )
      .subscribe((countries: ICountry[]) => (this.countriesSharedCollection = countries));

    this.pincodeService
      .query()
      .pipe(map((res: HttpResponse<IPincode[]>) => res.body ?? []))
      .pipe(
        map((pincodes: IPincode[]) => this.pincodeService.addPincodeToCollectionIfMissing<IPincode>(pincodes, this.userAddress?.pincode))
      )
      .subscribe((pincodes: IPincode[]) => (this.pincodesSharedCollection = pincodes));

    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.userAddress?.createdBy, this.userAddress?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, this.userAddress?.user)
        )
      )
      .subscribe((userProfiles: IUserProfile[]) => (this.userProfilesSharedCollection = userProfiles));
  }
}
