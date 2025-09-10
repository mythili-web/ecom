import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { ShippingRateFormService } from './shipping-rate-form.service';
import { ShippingRateService } from '../service/shipping-rate.service';
import { IShippingRate } from '../shipping-rate.model';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';
import { IState } from 'app/entities/state/state.model';
import { StateService } from 'app/entities/state/service/state.service';
import { ICity } from 'app/entities/city/city.model';
import { CityService } from 'app/entities/city/service/city.service';
import { IShippingMethod } from 'app/entities/shipping-method/shipping-method.model';
import { ShippingMethodService } from 'app/entities/shipping-method/service/shipping-method.service';

import { ShippingRateUpdateComponent } from './shipping-rate-update.component';

describe('ShippingRate Management Update Component', () => {
  let comp: ShippingRateUpdateComponent;
  let fixture: ComponentFixture<ShippingRateUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let shippingRateFormService: ShippingRateFormService;
  let shippingRateService: ShippingRateService;
  let countryService: CountryService;
  let stateService: StateService;
  let cityService: CityService;
  let shippingMethodService: ShippingMethodService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [ShippingRateUpdateComponent],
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
      .overrideTemplate(ShippingRateUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ShippingRateUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    shippingRateFormService = TestBed.inject(ShippingRateFormService);
    shippingRateService = TestBed.inject(ShippingRateService);
    countryService = TestBed.inject(CountryService);
    stateService = TestBed.inject(StateService);
    cityService = TestBed.inject(CityService);
    shippingMethodService = TestBed.inject(ShippingMethodService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call Country query and add missing value', () => {
      const shippingRate: IShippingRate = { id: 456 };
      const country: ICountry = { id: 49081 };
      shippingRate.country = country;

      const countryCollection: ICountry[] = [{ id: 92554 }];
      jest.spyOn(countryService, 'query').mockReturnValue(of(new HttpResponse({ body: countryCollection })));
      const additionalCountries = [country];
      const expectedCollection: ICountry[] = [...additionalCountries, ...countryCollection];
      jest.spyOn(countryService, 'addCountryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ shippingRate });
      comp.ngOnInit();

      expect(countryService.query).toHaveBeenCalled();
      expect(countryService.addCountryToCollectionIfMissing).toHaveBeenCalledWith(
        countryCollection,
        ...additionalCountries.map(expect.objectContaining)
      );
      expect(comp.countriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call State query and add missing value', () => {
      const shippingRate: IShippingRate = { id: 456 };
      const state: IState = { id: 33335 };
      shippingRate.state = state;

      const stateCollection: IState[] = [{ id: 24419 }];
      jest.spyOn(stateService, 'query').mockReturnValue(of(new HttpResponse({ body: stateCollection })));
      const additionalStates = [state];
      const expectedCollection: IState[] = [...additionalStates, ...stateCollection];
      jest.spyOn(stateService, 'addStateToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ shippingRate });
      comp.ngOnInit();

      expect(stateService.query).toHaveBeenCalled();
      expect(stateService.addStateToCollectionIfMissing).toHaveBeenCalledWith(
        stateCollection,
        ...additionalStates.map(expect.objectContaining)
      );
      expect(comp.statesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call City query and add missing value', () => {
      const shippingRate: IShippingRate = { id: 456 };
      const city: ICity = { id: 20741 };
      shippingRate.city = city;

      const cityCollection: ICity[] = [{ id: 93495 }];
      jest.spyOn(cityService, 'query').mockReturnValue(of(new HttpResponse({ body: cityCollection })));
      const additionalCities = [city];
      const expectedCollection: ICity[] = [...additionalCities, ...cityCollection];
      jest.spyOn(cityService, 'addCityToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ shippingRate });
      comp.ngOnInit();

      expect(cityService.query).toHaveBeenCalled();
      expect(cityService.addCityToCollectionIfMissing).toHaveBeenCalledWith(
        cityCollection,
        ...additionalCities.map(expect.objectContaining)
      );
      expect(comp.citiesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call ShippingMethod query and add missing value', () => {
      const shippingRate: IShippingRate = { id: 456 };
      const shippingMethod: IShippingMethod = { id: 87343 };
      shippingRate.shippingMethod = shippingMethod;

      const shippingMethodCollection: IShippingMethod[] = [{ id: 7705 }];
      jest.spyOn(shippingMethodService, 'query').mockReturnValue(of(new HttpResponse({ body: shippingMethodCollection })));
      const additionalShippingMethods = [shippingMethod];
      const expectedCollection: IShippingMethod[] = [...additionalShippingMethods, ...shippingMethodCollection];
      jest.spyOn(shippingMethodService, 'addShippingMethodToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ shippingRate });
      comp.ngOnInit();

      expect(shippingMethodService.query).toHaveBeenCalled();
      expect(shippingMethodService.addShippingMethodToCollectionIfMissing).toHaveBeenCalledWith(
        shippingMethodCollection,
        ...additionalShippingMethods.map(expect.objectContaining)
      );
      expect(comp.shippingMethodsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const shippingRate: IShippingRate = { id: 456 };
      const country: ICountry = { id: 83848 };
      shippingRate.country = country;
      const state: IState = { id: 51388 };
      shippingRate.state = state;
      const city: ICity = { id: 91793 };
      shippingRate.city = city;
      const shippingMethod: IShippingMethod = { id: 85942 };
      shippingRate.shippingMethod = shippingMethod;

      activatedRoute.data = of({ shippingRate });
      comp.ngOnInit();

      expect(comp.countriesSharedCollection).toContain(country);
      expect(comp.statesSharedCollection).toContain(state);
      expect(comp.citiesSharedCollection).toContain(city);
      expect(comp.shippingMethodsSharedCollection).toContain(shippingMethod);
      expect(comp.shippingRate).toEqual(shippingRate);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IShippingRate>>();
      const shippingRate = { id: 123 };
      jest.spyOn(shippingRateFormService, 'getShippingRate').mockReturnValue(shippingRate);
      jest.spyOn(shippingRateService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ shippingRate });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: shippingRate }));
      saveSubject.complete();

      // THEN
      expect(shippingRateFormService.getShippingRate).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(shippingRateService.update).toHaveBeenCalledWith(expect.objectContaining(shippingRate));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IShippingRate>>();
      const shippingRate = { id: 123 };
      jest.spyOn(shippingRateFormService, 'getShippingRate').mockReturnValue({ id: null });
      jest.spyOn(shippingRateService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ shippingRate: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: shippingRate }));
      saveSubject.complete();

      // THEN
      expect(shippingRateFormService.getShippingRate).toHaveBeenCalled();
      expect(shippingRateService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IShippingRate>>();
      const shippingRate = { id: 123 };
      jest.spyOn(shippingRateService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ shippingRate });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(shippingRateService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareCountry', () => {
      it('Should forward to countryService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(countryService, 'compareCountry');
        comp.compareCountry(entity, entity2);
        expect(countryService.compareCountry).toHaveBeenCalledWith(entity, entity2);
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

    describe('compareCity', () => {
      it('Should forward to cityService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(cityService, 'compareCity');
        comp.compareCity(entity, entity2);
        expect(cityService.compareCity).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareShippingMethod', () => {
      it('Should forward to shippingMethodService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(shippingMethodService, 'compareShippingMethod');
        comp.compareShippingMethod(entity, entity2);
        expect(shippingMethodService.compareShippingMethod).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
