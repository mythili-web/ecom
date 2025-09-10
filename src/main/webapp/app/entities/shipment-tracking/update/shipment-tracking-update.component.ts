import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { ShipmentTrackingFormService, ShipmentTrackingFormGroup } from './shipment-tracking-form.service';
import { IShipmentTracking } from '../shipment-tracking.model';
import { ShipmentTrackingService } from '../service/shipment-tracking.service';
import { ICity } from 'app/entities/city/city.model';
import { CityService } from 'app/entities/city/service/city.service';
import { IState } from 'app/entities/state/state.model';
import { StateService } from 'app/entities/state/service/state.service';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';
import { IShipment } from 'app/entities/shipment/shipment.model';
import { ShipmentService } from 'app/entities/shipment/service/shipment.service';
import { ShipmentStatus } from 'app/entities/enumerations/shipment-status.model';

@Component({
  selector: 'sys-shipment-tracking-update',
  templateUrl: './shipment-tracking-update.component.html',
})
export class ShipmentTrackingUpdateComponent implements OnInit {
  isSaving = false;
  shipmentTracking: IShipmentTracking | null = null;
  shipmentStatusValues = Object.keys(ShipmentStatus);

  citiesSharedCollection: ICity[] = [];
  statesSharedCollection: IState[] = [];
  countriesSharedCollection: ICountry[] = [];
  shipmentsSharedCollection: IShipment[] = [];

  editForm: ShipmentTrackingFormGroup = this.shipmentTrackingFormService.createShipmentTrackingFormGroup();

  constructor(
    protected shipmentTrackingService: ShipmentTrackingService,
    protected shipmentTrackingFormService: ShipmentTrackingFormService,
    protected cityService: CityService,
    protected stateService: StateService,
    protected countryService: CountryService,
    protected shipmentService: ShipmentService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareCity = (o1: ICity | null, o2: ICity | null): boolean => this.cityService.compareCity(o1, o2);

  compareState = (o1: IState | null, o2: IState | null): boolean => this.stateService.compareState(o1, o2);

  compareCountry = (o1: ICountry | null, o2: ICountry | null): boolean => this.countryService.compareCountry(o1, o2);

  compareShipment = (o1: IShipment | null, o2: IShipment | null): boolean => this.shipmentService.compareShipment(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ shipmentTracking }) => {
      this.shipmentTracking = shipmentTracking;
      if (shipmentTracking) {
        this.updateForm(shipmentTracking);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const shipmentTracking = this.shipmentTrackingFormService.getShipmentTracking(this.editForm);
    if (shipmentTracking.id !== null) {
      this.subscribeToSaveResponse(this.shipmentTrackingService.update(shipmentTracking));
    } else {
      this.subscribeToSaveResponse(this.shipmentTrackingService.create(shipmentTracking));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IShipmentTracking>>): void {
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

  protected updateForm(shipmentTracking: IShipmentTracking): void {
    this.shipmentTracking = shipmentTracking;
    this.shipmentTrackingFormService.resetForm(this.editForm, shipmentTracking);

    this.citiesSharedCollection = this.cityService.addCityToCollectionIfMissing<ICity>(this.citiesSharedCollection, shipmentTracking.city);
    this.statesSharedCollection = this.stateService.addStateToCollectionIfMissing<IState>(
      this.statesSharedCollection,
      shipmentTracking.state
    );
    this.countriesSharedCollection = this.countryService.addCountryToCollectionIfMissing<ICountry>(
      this.countriesSharedCollection,
      shipmentTracking.country
    );
    this.shipmentsSharedCollection = this.shipmentService.addShipmentToCollectionIfMissing<IShipment>(
      this.shipmentsSharedCollection,
      shipmentTracking.shipment
    );
  }

  protected loadRelationshipsOptions(): void {
    this.cityService
      .query()
      .pipe(map((res: HttpResponse<ICity[]>) => res.body ?? []))
      .pipe(map((cities: ICity[]) => this.cityService.addCityToCollectionIfMissing<ICity>(cities, this.shipmentTracking?.city)))
      .subscribe((cities: ICity[]) => (this.citiesSharedCollection = cities));

    this.stateService
      .query()
      .pipe(map((res: HttpResponse<IState[]>) => res.body ?? []))
      .pipe(map((states: IState[]) => this.stateService.addStateToCollectionIfMissing<IState>(states, this.shipmentTracking?.state)))
      .subscribe((states: IState[]) => (this.statesSharedCollection = states));

    this.countryService
      .query()
      .pipe(map((res: HttpResponse<ICountry[]>) => res.body ?? []))
      .pipe(
        map((countries: ICountry[]) =>
          this.countryService.addCountryToCollectionIfMissing<ICountry>(countries, this.shipmentTracking?.country)
        )
      )
      .subscribe((countries: ICountry[]) => (this.countriesSharedCollection = countries));

    this.shipmentService
      .query()
      .pipe(map((res: HttpResponse<IShipment[]>) => res.body ?? []))
      .pipe(
        map((shipments: IShipment[]) =>
          this.shipmentService.addShipmentToCollectionIfMissing<IShipment>(shipments, this.shipmentTracking?.shipment)
        )
      )
      .subscribe((shipments: IShipment[]) => (this.shipmentsSharedCollection = shipments));
  }
}
