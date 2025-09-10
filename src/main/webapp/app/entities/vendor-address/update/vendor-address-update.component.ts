import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { VendorAddressFormService, VendorAddressFormGroup } from './vendor-address-form.service';
import { IVendorAddress } from '../vendor-address.model';
import { VendorAddressService } from '../service/vendor-address.service';
import { ICity } from 'app/entities/city/city.model';
import { CityService } from 'app/entities/city/service/city.service';
import { IState } from 'app/entities/state/state.model';
import { StateService } from 'app/entities/state/service/state.service';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';
import { IPincode } from 'app/entities/pincode/pincode.model';
import { PincodeService } from 'app/entities/pincode/service/pincode.service';
import { IVendor } from 'app/entities/vendor/vendor.model';
import { VendorService } from 'app/entities/vendor/service/vendor.service';
import { AddressType } from 'app/entities/enumerations/address-type.model';

@Component({
  selector: 'sys-vendor-address-update',
  templateUrl: './vendor-address-update.component.html',
})
export class VendorAddressUpdateComponent implements OnInit {
  isSaving = false;
  vendorAddress: IVendorAddress | null = null;
  addressTypeValues = Object.keys(AddressType);

  citiesSharedCollection: ICity[] = [];
  statesSharedCollection: IState[] = [];
  countriesSharedCollection: ICountry[] = [];
  pincodesSharedCollection: IPincode[] = [];
  vendorsSharedCollection: IVendor[] = [];

  editForm: VendorAddressFormGroup = this.vendorAddressFormService.createVendorAddressFormGroup();

  constructor(
    protected vendorAddressService: VendorAddressService,
    protected vendorAddressFormService: VendorAddressFormService,
    protected cityService: CityService,
    protected stateService: StateService,
    protected countryService: CountryService,
    protected pincodeService: PincodeService,
    protected vendorService: VendorService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareCity = (o1: ICity | null, o2: ICity | null): boolean => this.cityService.compareCity(o1, o2);

  compareState = (o1: IState | null, o2: IState | null): boolean => this.stateService.compareState(o1, o2);

  compareCountry = (o1: ICountry | null, o2: ICountry | null): boolean => this.countryService.compareCountry(o1, o2);

  comparePincode = (o1: IPincode | null, o2: IPincode | null): boolean => this.pincodeService.comparePincode(o1, o2);

  compareVendor = (o1: IVendor | null, o2: IVendor | null): boolean => this.vendorService.compareVendor(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ vendorAddress }) => {
      this.vendorAddress = vendorAddress;
      if (vendorAddress) {
        this.updateForm(vendorAddress);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const vendorAddress = this.vendorAddressFormService.getVendorAddress(this.editForm);
    if (vendorAddress.id !== null) {
      this.subscribeToSaveResponse(this.vendorAddressService.update(vendorAddress));
    } else {
      this.subscribeToSaveResponse(this.vendorAddressService.create(vendorAddress));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IVendorAddress>>): void {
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

  protected updateForm(vendorAddress: IVendorAddress): void {
    this.vendorAddress = vendorAddress;
    this.vendorAddressFormService.resetForm(this.editForm, vendorAddress);

    this.citiesSharedCollection = this.cityService.addCityToCollectionIfMissing<ICity>(this.citiesSharedCollection, vendorAddress.city);
    this.statesSharedCollection = this.stateService.addStateToCollectionIfMissing<IState>(this.statesSharedCollection, vendorAddress.state);
    this.countriesSharedCollection = this.countryService.addCountryToCollectionIfMissing<ICountry>(
      this.countriesSharedCollection,
      vendorAddress.country
    );
    this.pincodesSharedCollection = this.pincodeService.addPincodeToCollectionIfMissing<IPincode>(
      this.pincodesSharedCollection,
      vendorAddress.pincode
    );
    this.vendorsSharedCollection = this.vendorService.addVendorToCollectionIfMissing<IVendor>(
      this.vendorsSharedCollection,
      vendorAddress.vendor
    );
  }

  protected loadRelationshipsOptions(): void {
    this.cityService
      .query()
      .pipe(map((res: HttpResponse<ICity[]>) => res.body ?? []))
      .pipe(map((cities: ICity[]) => this.cityService.addCityToCollectionIfMissing<ICity>(cities, this.vendorAddress?.city)))
      .subscribe((cities: ICity[]) => (this.citiesSharedCollection = cities));

    this.stateService
      .query()
      .pipe(map((res: HttpResponse<IState[]>) => res.body ?? []))
      .pipe(map((states: IState[]) => this.stateService.addStateToCollectionIfMissing<IState>(states, this.vendorAddress?.state)))
      .subscribe((states: IState[]) => (this.statesSharedCollection = states));

    this.countryService
      .query()
      .pipe(map((res: HttpResponse<ICountry[]>) => res.body ?? []))
      .pipe(
        map((countries: ICountry[]) =>
          this.countryService.addCountryToCollectionIfMissing<ICountry>(countries, this.vendorAddress?.country)
        )
      )
      .subscribe((countries: ICountry[]) => (this.countriesSharedCollection = countries));

    this.pincodeService
      .query()
      .pipe(map((res: HttpResponse<IPincode[]>) => res.body ?? []))
      .pipe(
        map((pincodes: IPincode[]) => this.pincodeService.addPincodeToCollectionIfMissing<IPincode>(pincodes, this.vendorAddress?.pincode))
      )
      .subscribe((pincodes: IPincode[]) => (this.pincodesSharedCollection = pincodes));

    this.vendorService
      .query()
      .pipe(map((res: HttpResponse<IVendor[]>) => res.body ?? []))
      .pipe(map((vendors: IVendor[]) => this.vendorService.addVendorToCollectionIfMissing<IVendor>(vendors, this.vendorAddress?.vendor)))
      .subscribe((vendors: IVendor[]) => (this.vendorsSharedCollection = vendors));
  }
}
