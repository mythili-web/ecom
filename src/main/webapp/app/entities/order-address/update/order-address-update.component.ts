import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { OrderAddressFormService, OrderAddressFormGroup } from './order-address-form.service';
import { IOrderAddress } from '../order-address.model';
import { OrderAddressService } from '../service/order-address.service';
import { ICity } from 'app/entities/city/city.model';
import { CityService } from 'app/entities/city/service/city.service';
import { IState } from 'app/entities/state/state.model';
import { StateService } from 'app/entities/state/service/state.service';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';
import { IPincode } from 'app/entities/pincode/pincode.model';
import { PincodeService } from 'app/entities/pincode/service/pincode.service';
import { IOrder } from 'app/entities/order/order.model';
import { OrderService } from 'app/entities/order/service/order.service';
import { AddressType } from 'app/entities/enumerations/address-type.model';

@Component({
  selector: 'sys-order-address-update',
  templateUrl: './order-address-update.component.html',
})
export class OrderAddressUpdateComponent implements OnInit {
  isSaving = false;
  orderAddress: IOrderAddress | null = null;
  addressTypeValues = Object.keys(AddressType);

  citiesSharedCollection: ICity[] = [];
  statesSharedCollection: IState[] = [];
  countriesSharedCollection: ICountry[] = [];
  pincodesSharedCollection: IPincode[] = [];
  ordersSharedCollection: IOrder[] = [];

  editForm: OrderAddressFormGroup = this.orderAddressFormService.createOrderAddressFormGroup();

  constructor(
    protected orderAddressService: OrderAddressService,
    protected orderAddressFormService: OrderAddressFormService,
    protected cityService: CityService,
    protected stateService: StateService,
    protected countryService: CountryService,
    protected pincodeService: PincodeService,
    protected orderService: OrderService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareCity = (o1: ICity | null, o2: ICity | null): boolean => this.cityService.compareCity(o1, o2);

  compareState = (o1: IState | null, o2: IState | null): boolean => this.stateService.compareState(o1, o2);

  compareCountry = (o1: ICountry | null, o2: ICountry | null): boolean => this.countryService.compareCountry(o1, o2);

  comparePincode = (o1: IPincode | null, o2: IPincode | null): boolean => this.pincodeService.comparePincode(o1, o2);

  compareOrder = (o1: IOrder | null, o2: IOrder | null): boolean => this.orderService.compareOrder(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ orderAddress }) => {
      this.orderAddress = orderAddress;
      if (orderAddress) {
        this.updateForm(orderAddress);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const orderAddress = this.orderAddressFormService.getOrderAddress(this.editForm);
    if (orderAddress.id !== null) {
      this.subscribeToSaveResponse(this.orderAddressService.update(orderAddress));
    } else {
      this.subscribeToSaveResponse(this.orderAddressService.create(orderAddress));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IOrderAddress>>): void {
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

  protected updateForm(orderAddress: IOrderAddress): void {
    this.orderAddress = orderAddress;
    this.orderAddressFormService.resetForm(this.editForm, orderAddress);

    this.citiesSharedCollection = this.cityService.addCityToCollectionIfMissing<ICity>(this.citiesSharedCollection, orderAddress.city);
    this.statesSharedCollection = this.stateService.addStateToCollectionIfMissing<IState>(this.statesSharedCollection, orderAddress.state);
    this.countriesSharedCollection = this.countryService.addCountryToCollectionIfMissing<ICountry>(
      this.countriesSharedCollection,
      orderAddress.country
    );
    this.pincodesSharedCollection = this.pincodeService.addPincodeToCollectionIfMissing<IPincode>(
      this.pincodesSharedCollection,
      orderAddress.pincode
    );
    this.ordersSharedCollection = this.orderService.addOrderToCollectionIfMissing<IOrder>(this.ordersSharedCollection, orderAddress.order);
  }

  protected loadRelationshipsOptions(): void {
    this.cityService
      .query()
      .pipe(map((res: HttpResponse<ICity[]>) => res.body ?? []))
      .pipe(map((cities: ICity[]) => this.cityService.addCityToCollectionIfMissing<ICity>(cities, this.orderAddress?.city)))
      .subscribe((cities: ICity[]) => (this.citiesSharedCollection = cities));

    this.stateService
      .query()
      .pipe(map((res: HttpResponse<IState[]>) => res.body ?? []))
      .pipe(map((states: IState[]) => this.stateService.addStateToCollectionIfMissing<IState>(states, this.orderAddress?.state)))
      .subscribe((states: IState[]) => (this.statesSharedCollection = states));

    this.countryService
      .query()
      .pipe(map((res: HttpResponse<ICountry[]>) => res.body ?? []))
      .pipe(
        map((countries: ICountry[]) => this.countryService.addCountryToCollectionIfMissing<ICountry>(countries, this.orderAddress?.country))
      )
      .subscribe((countries: ICountry[]) => (this.countriesSharedCollection = countries));

    this.pincodeService
      .query()
      .pipe(map((res: HttpResponse<IPincode[]>) => res.body ?? []))
      .pipe(
        map((pincodes: IPincode[]) => this.pincodeService.addPincodeToCollectionIfMissing<IPincode>(pincodes, this.orderAddress?.pincode))
      )
      .subscribe((pincodes: IPincode[]) => (this.pincodesSharedCollection = pincodes));

    this.orderService
      .query()
      .pipe(map((res: HttpResponse<IOrder[]>) => res.body ?? []))
      .pipe(map((orders: IOrder[]) => this.orderService.addOrderToCollectionIfMissing<IOrder>(orders, this.orderAddress?.order)))
      .subscribe((orders: IOrder[]) => (this.ordersSharedCollection = orders));
  }
}
