import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { ShipmentTrackingFormService } from './shipment-tracking-form.service';
import { ShipmentTrackingService } from '../service/shipment-tracking.service';
import { IShipmentTracking } from '../shipment-tracking.model';
import { ICity } from 'app/entities/city/city.model';
import { CityService } from 'app/entities/city/service/city.service';
import { IState } from 'app/entities/state/state.model';
import { StateService } from 'app/entities/state/service/state.service';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';
import { IShipment } from 'app/entities/shipment/shipment.model';
import { ShipmentService } from 'app/entities/shipment/service/shipment.service';

import { ShipmentTrackingUpdateComponent } from './shipment-tracking-update.component';

describe('ShipmentTracking Management Update Component', () => {
  let comp: ShipmentTrackingUpdateComponent;
  let fixture: ComponentFixture<ShipmentTrackingUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let shipmentTrackingFormService: ShipmentTrackingFormService;
  let shipmentTrackingService: ShipmentTrackingService;
  let cityService: CityService;
  let stateService: StateService;
  let countryService: CountryService;
  let shipmentService: ShipmentService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [ShipmentTrackingUpdateComponent],
      providers: [
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(ShipmentTrackingUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ShipmentTrackingUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    shipmentTrackingFormService = TestBed.inject(ShipmentTrackingFormService);
    shipmentTrackingService = TestBed.inject(ShipmentTrackingService);
    cityService = TestBed.inject(CityService);
    stateService = TestBed.inject(StateService);
    countryService = TestBed.inject(CountryService);
    shipmentService = TestBed.inject(ShipmentService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call City query and add missing value', () => {
      const shipmentTracking: IShipmentTracking = { id: 456 };
      const city: ICity = { id: 55367 };
      shipmentTracking.city = city;

      const cityCollection: ICity[] = [{ id: 22071 }];
      jest.spyOn(cityService, 'query').mockReturnValue(of(new HttpResponse({ body: cityCollection })));
      const additionalCities = [city];
      const expectedCollection: ICity[] = [...additionalCities, ...cityCollection];
      jest.spyOn(cityService, 'addCityToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ shipmentTracking });
      comp.ngOnInit();

      expect(cityService.query).toHaveBeenCalled();
      expect(cityService.addCityToCollectionIfMissing).toHaveBeenCalledWith(
        cityCollection,
        ...additionalCities.map(expect.objectContaining)
      );
      expect(comp.citiesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call State query and add missing value', () => {
      const shipmentTracking: IShipmentTracking = { id: 456 };
      const state: IState = { id: 7852 };
      shipmentTracking.state = state;

      const stateCollection: IState[] = [{ id: 37360 }];
      jest.spyOn(stateService, 'query').mockReturnValue(of(new HttpResponse({ body: stateCollection })));
      const additionalStates = [state];
      const expectedCollection: IState[] = [...additionalStates, ...stateCollection];
      jest.spyOn(stateService, 'addStateToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ shipmentTracking });
      comp.ngOnInit();

      expect(stateService.query).toHaveBeenCalled();
      expect(stateService.addStateToCollectionIfMissing).toHaveBeenCalledWith(
        stateCollection,
        ...additionalStates.map(expect.objectContaining)
      );
      expect(comp.statesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Country query and add missing value', () => {
      const shipmentTracking: IShipmentTracking = { id: 456 };
      const country: ICountry = { id: 64366 };
      shipmentTracking.country = country;

      const countryCollection: ICountry[] = [{ id: 29386 }];
      jest.spyOn(countryService, 'query').mockReturnValue(of(new HttpResponse({ body: countryCollection })));
      const additionalCountries = [country];
      const expectedCollection: ICountry[] = [...additionalCountries, ...countryCollection];
      jest.spyOn(countryService, 'addCountryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ shipmentTracking });
      comp.ngOnInit();

      expect(countryService.query).toHaveBeenCalled();
      expect(countryService.addCountryToCollectionIfMissing).toHaveBeenCalledWith(
        countryCollection,
        ...additionalCountries.map(expect.objectContaining)
      );
      expect(comp.countriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Shipment query and add missing value', () => {
      const shipmentTracking: IShipmentTracking = { id: 456 };
      const shipment: IShipment = { id: 55087 };
      shipmentTracking.shipment = shipment;

      const shipmentCollection: IShipment[] = [{ id: 70559 }];
      jest.spyOn(shipmentService, 'query').mockReturnValue(of(new HttpResponse({ body: shipmentCollection })));
      const additionalShipments = [shipment];
      const expectedCollection: IShipment[] = [...additionalShipments, ...shipmentCollection];
      jest.spyOn(shipmentService, 'addShipmentToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ shipmentTracking });
      comp.ngOnInit();

      expect(shipmentService.query).toHaveBeenCalled();
      expect(shipmentService.addShipmentToCollectionIfMissing).toHaveBeenCalledWith(
        shipmentCollection,
        ...additionalShipments.map(expect.objectContaining)
      );
      expect(comp.shipmentsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const shipmentTracking: IShipmentTracking = { id: 456 };
      const city: ICity = { id: 27292 };
      shipmentTracking.city = city;
      const state: IState = { id: 31156 };
      shipmentTracking.state = state;
      const country: ICountry = { id: 65065 };
      shipmentTracking.country = country;
      const shipment: IShipment = { id: 11496 };
      shipmentTracking.shipment = shipment;

      activatedRoute.data = of({ shipmentTracking });
      comp.ngOnInit();

      expect(comp.citiesSharedCollection).toContain(city);
      expect(comp.statesSharedCollection).toContain(state);
      expect(comp.countriesSharedCollection).toContain(country);
      expect(comp.shipmentsSharedCollection).toContain(shipment);
      expect(comp.shipmentTracking).toEqual(shipmentTracking);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IShipmentTracking>>();
      const shipmentTracking = { id: 123 };
      jest.spyOn(shipmentTrackingFormService, 'getShipmentTracking').mockReturnValue(shipmentTracking);
      jest.spyOn(shipmentTrackingService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ shipmentTracking });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: shipmentTracking }));
      saveSubject.complete();

      // THEN
      expect(shipmentTrackingFormService.getShipmentTracking).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(shipmentTrackingService.update).toHaveBeenCalledWith(expect.objectContaining(shipmentTracking));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IShipmentTracking>>();
      const shipmentTracking = { id: 123 };
      jest.spyOn(shipmentTrackingFormService, 'getShipmentTracking').mockReturnValue({ id: null });
      jest.spyOn(shipmentTrackingService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ shipmentTracking: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: shipmentTracking }));
      saveSubject.complete();

      // THEN
      expect(shipmentTrackingFormService.getShipmentTracking).toHaveBeenCalled();
      expect(shipmentTrackingService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IShipmentTracking>>();
      const shipmentTracking = { id: 123 };
      jest.spyOn(shipmentTrackingService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ shipmentTracking });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(shipmentTrackingService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareCity', () => {
      it('Should forward to cityService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(cityService, 'compareCity');
        comp.compareCity(entity, entity2);
        expect(cityService.compareCity).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareState', () => {
      it('Should forward to stateService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(stateService, 'compareState');
        comp.compareState(entity, entity2);
        expect(stateService.compareState).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareCountry', () => {
      it('Should forward to countryService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(countryService, 'compareCountry');
        comp.compareCountry(entity, entity2);
        expect(countryService.compareCountry).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareShipment', () => {
      it('Should forward to shipmentService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(shipmentService, 'compareShipment');
        comp.compareShipment(entity, entity2);
        expect(shipmentService.compareShipment).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
