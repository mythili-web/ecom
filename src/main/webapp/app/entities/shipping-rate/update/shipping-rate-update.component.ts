import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { ShippingRateFormService, ShippingRateFormGroup } from './shipping-rate-form.service';
import { IShippingRate } from '../shipping-rate.model';
import { ShippingRateService } from '../service/shipping-rate.service';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';
import { IState } from 'app/entities/state/state.model';
import { StateService } from 'app/entities/state/service/state.service';
import { ICity } from 'app/entities/city/city.model';
import { CityService } from 'app/entities/city/service/city.service';
import { IShippingMethod } from 'app/entities/shipping-method/shipping-method.model';
import { ShippingMethodService } from 'app/entities/shipping-method/service/shipping-method.service';

@Component({
  selector: 'sys-shipping-rate-update',
  templateUrl: './shipping-rate-update.component.html',
})
export class ShippingRateUpdateComponent implements OnInit {
  isSaving = false;
  shippingRate: IShippingRate | null = null;

  countriesSharedCollection: ICountry[] = [];
  statesSharedCollection: IState[] = [];
  citiesSharedCollection: ICity[] = [];
  shippingMethodsSharedCollection: IShippingMethod[] = [];

  editForm: ShippingRateFormGroup = this.shippingRateFormService.createShippingRateFormGroup();

  constructor(
    protected shippingRateService: ShippingRateService,
    protected shippingRateFormService: ShippingRateFormService,
    protected countryService: CountryService,
    protected stateService: StateService,
    protected cityService: CityService,
    protected shippingMethodService: ShippingMethodService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareCountry = (o1: ICountry | null, o2: ICountry | null): boolean => this.countryService.compareCountry(o1, o2);

  compareState = (o1: IState | null, o2: IState | null): boolean => this.stateService.compareState(o1, o2);

  compareCity = (o1: ICity | null, o2: ICity | null): boolean => this.cityService.compareCity(o1, o2);

  compareShippingMethod = (o1: IShippingMethod | null, o2: IShippingMethod | null): boolean =>
    this.shippingMethodService.compareShippingMethod(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ shippingRate }) => {
      this.shippingRate = shippingRate;
      if (shippingRate) {
        this.updateForm(shippingRate);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const shippingRate = this.shippingRateFormService.getShippingRate(this.editForm);
    if (shippingRate.id !== null) {
      this.subscribeToSaveResponse(this.shippingRateService.update(shippingRate));
    } else {
      this.subscribeToSaveResponse(this.shippingRateService.create(shippingRate));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IShippingRate>>): void {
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

  protected updateForm(shippingRate: IShippingRate): void {
    this.shippingRate = shippingRate;
    this.shippingRateFormService.resetForm(this.editForm, shippingRate);

    this.countriesSharedCollection = this.countryService.addCountryToCollectionIfMissing<ICountry>(
      this.countriesSharedCollection,
      shippingRate.country
    );
    this.statesSharedCollection = this.stateService.addStateToCollectionIfMissing<IState>(this.statesSharedCollection, shippingRate.state);
    this.citiesSharedCollection = this.cityService.addCityToCollectionIfMissing<ICity>(this.citiesSharedCollection, shippingRate.city);
    this.shippingMethodsSharedCollection = this.shippingMethodService.addShippingMethodToCollectionIfMissing<IShippingMethod>(
      this.shippingMethodsSharedCollection,
      shippingRate.shippingMethod
    );
  }

  protected loadRelationshipsOptions(): void {
    this.countryService
      .query()
      .pipe(map((res: HttpResponse<ICountry[]>) => res.body ?? []))
      .pipe(
        map((countries: ICountry[]) => this.countryService.addCountryToCollectionIfMissing<ICountry>(countries, this.shippingRate?.country))
      )
      .subscribe((countries: ICountry[]) => (this.countriesSharedCollection = countries));

    this.stateService
      .query()
      .pipe(map((res: HttpResponse<IState[]>) => res.body ?? []))
      .pipe(map((states: IState[]) => this.stateService.addStateToCollectionIfMissing<IState>(states, this.shippingRate?.state)))
      .subscribe((states: IState[]) => (this.statesSharedCollection = states));

    this.cityService
      .query()
      .pipe(map((res: HttpResponse<ICity[]>) => res.body ?? []))
      .pipe(map((cities: ICity[]) => this.cityService.addCityToCollectionIfMissing<ICity>(cities, this.shippingRate?.city)))
      .subscribe((cities: ICity[]) => (this.citiesSharedCollection = cities));

    this.shippingMethodService
      .query()
      .pipe(map((res: HttpResponse<IShippingMethod[]>) => res.body ?? []))
      .pipe(
        map((shippingMethods: IShippingMethod[]) =>
          this.shippingMethodService.addShippingMethodToCollectionIfMissing<IShippingMethod>(
            shippingMethods,
            this.shippingRate?.shippingMethod
          )
        )
      )
      .subscribe((shippingMethods: IShippingMethod[]) => (this.shippingMethodsSharedCollection = shippingMethods));
  }
}
