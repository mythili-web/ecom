import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { RegionalPaymentMethodFormService, RegionalPaymentMethodFormGroup } from './regional-payment-method-form.service';
import { IRegionalPaymentMethod } from '../regional-payment-method.model';
import { RegionalPaymentMethodService } from '../service/regional-payment-method.service';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';
import { IState } from 'app/entities/state/state.model';
import { StateService } from 'app/entities/state/service/state.service';
import { ICity } from 'app/entities/city/city.model';
import { CityService } from 'app/entities/city/service/city.service';
import { IPaymentMethodType } from 'app/entities/payment-method-type/payment-method-type.model';
import { PaymentMethodTypeService } from 'app/entities/payment-method-type/service/payment-method-type.service';
import { IPaymentGateway } from 'app/entities/payment-gateway/payment-gateway.model';
import { PaymentGatewayService } from 'app/entities/payment-gateway/service/payment-gateway.service';

@Component({
  selector: 'sys-regional-payment-method-update',
  templateUrl: './regional-payment-method-update.component.html',
})
export class RegionalPaymentMethodUpdateComponent implements OnInit {
  isSaving = false;
  regionalPaymentMethod: IRegionalPaymentMethod | null = null;

  countriesSharedCollection: ICountry[] = [];
  statesSharedCollection: IState[] = [];
  citiesSharedCollection: ICity[] = [];
  paymentMethodTypesSharedCollection: IPaymentMethodType[] = [];
  paymentGatewaysSharedCollection: IPaymentGateway[] = [];

  editForm: RegionalPaymentMethodFormGroup = this.regionalPaymentMethodFormService.createRegionalPaymentMethodFormGroup();

  constructor(
    protected regionalPaymentMethodService: RegionalPaymentMethodService,
    protected regionalPaymentMethodFormService: RegionalPaymentMethodFormService,
    protected countryService: CountryService,
    protected stateService: StateService,
    protected cityService: CityService,
    protected paymentMethodTypeService: PaymentMethodTypeService,
    protected paymentGatewayService: PaymentGatewayService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareCountry = (o1: ICountry | null, o2: ICountry | null): boolean => this.countryService.compareCountry(o1, o2);

  compareState = (o1: IState | null, o2: IState | null): boolean => this.stateService.compareState(o1, o2);

  compareCity = (o1: ICity | null, o2: ICity | null): boolean => this.cityService.compareCity(o1, o2);

  comparePaymentMethodType = (o1: IPaymentMethodType | null, o2: IPaymentMethodType | null): boolean =>
    this.paymentMethodTypeService.comparePaymentMethodType(o1, o2);

  comparePaymentGateway = (o1: IPaymentGateway | null, o2: IPaymentGateway | null): boolean =>
    this.paymentGatewayService.comparePaymentGateway(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ regionalPaymentMethod }) => {
      this.regionalPaymentMethod = regionalPaymentMethod;
      if (regionalPaymentMethod) {
        this.updateForm(regionalPaymentMethod);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const regionalPaymentMethod = this.regionalPaymentMethodFormService.getRegionalPaymentMethod(this.editForm);
    if (regionalPaymentMethod.id !== null) {
      this.subscribeToSaveResponse(this.regionalPaymentMethodService.update(regionalPaymentMethod));
    } else {
      this.subscribeToSaveResponse(this.regionalPaymentMethodService.create(regionalPaymentMethod));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IRegionalPaymentMethod>>): void {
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

  protected updateForm(regionalPaymentMethod: IRegionalPaymentMethod): void {
    this.regionalPaymentMethod = regionalPaymentMethod;
    this.regionalPaymentMethodFormService.resetForm(this.editForm, regionalPaymentMethod);

    this.countriesSharedCollection = this.countryService.addCountryToCollectionIfMissing<ICountry>(
      this.countriesSharedCollection,
      regionalPaymentMethod.country
    );
    this.statesSharedCollection = this.stateService.addStateToCollectionIfMissing<IState>(
      this.statesSharedCollection,
      regionalPaymentMethod.state
    );
    this.citiesSharedCollection = this.cityService.addCityToCollectionIfMissing<ICity>(
      this.citiesSharedCollection,
      regionalPaymentMethod.city
    );
    this.paymentMethodTypesSharedCollection = this.paymentMethodTypeService.addPaymentMethodTypeToCollectionIfMissing<IPaymentMethodType>(
      this.paymentMethodTypesSharedCollection,
      regionalPaymentMethod.paymentMethodType
    );
    this.paymentGatewaysSharedCollection = this.paymentGatewayService.addPaymentGatewayToCollectionIfMissing<IPaymentGateway>(
      this.paymentGatewaysSharedCollection,
      regionalPaymentMethod.gateway
    );
  }

  protected loadRelationshipsOptions(): void {
    this.countryService
      .query()
      .pipe(map((res: HttpResponse<ICountry[]>) => res.body ?? []))
      .pipe(
        map((countries: ICountry[]) =>
          this.countryService.addCountryToCollectionIfMissing<ICountry>(countries, this.regionalPaymentMethod?.country)
        )
      )
      .subscribe((countries: ICountry[]) => (this.countriesSharedCollection = countries));

    this.stateService
      .query()
      .pipe(map((res: HttpResponse<IState[]>) => res.body ?? []))
      .pipe(map((states: IState[]) => this.stateService.addStateToCollectionIfMissing<IState>(states, this.regionalPaymentMethod?.state)))
      .subscribe((states: IState[]) => (this.statesSharedCollection = states));

    this.cityService
      .query()
      .pipe(map((res: HttpResponse<ICity[]>) => res.body ?? []))
      .pipe(map((cities: ICity[]) => this.cityService.addCityToCollectionIfMissing<ICity>(cities, this.regionalPaymentMethod?.city)))
      .subscribe((cities: ICity[]) => (this.citiesSharedCollection = cities));

    this.paymentMethodTypeService
      .query()
      .pipe(map((res: HttpResponse<IPaymentMethodType[]>) => res.body ?? []))
      .pipe(
        map((paymentMethodTypes: IPaymentMethodType[]) =>
          this.paymentMethodTypeService.addPaymentMethodTypeToCollectionIfMissing<IPaymentMethodType>(
            paymentMethodTypes,
            this.regionalPaymentMethod?.paymentMethodType
          )
        )
      )
      .subscribe((paymentMethodTypes: IPaymentMethodType[]) => (this.paymentMethodTypesSharedCollection = paymentMethodTypes));

    this.paymentGatewayService
      .query()
      .pipe(map((res: HttpResponse<IPaymentGateway[]>) => res.body ?? []))
      .pipe(
        map((paymentGateways: IPaymentGateway[]) =>
          this.paymentGatewayService.addPaymentGatewayToCollectionIfMissing<IPaymentGateway>(
            paymentGateways,
            this.regionalPaymentMethod?.gateway
          )
        )
      )
      .subscribe((paymentGateways: IPaymentGateway[]) => (this.paymentGatewaysSharedCollection = paymentGateways));
  }
}
