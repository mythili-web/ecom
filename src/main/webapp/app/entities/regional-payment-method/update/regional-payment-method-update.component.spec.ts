import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { RegionalPaymentMethodFormService } from './regional-payment-method-form.service';
import { RegionalPaymentMethodService } from '../service/regional-payment-method.service';
import { IRegionalPaymentMethod } from '../regional-payment-method.model';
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

import { RegionalPaymentMethodUpdateComponent } from './regional-payment-method-update.component';

describe('RegionalPaymentMethod Management Update Component', () => {
  let comp: RegionalPaymentMethodUpdateComponent;
  let fixture: ComponentFixture<RegionalPaymentMethodUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let regionalPaymentMethodFormService: RegionalPaymentMethodFormService;
  let regionalPaymentMethodService: RegionalPaymentMethodService;
  let countryService: CountryService;
  let stateService: StateService;
  let cityService: CityService;
  let paymentMethodTypeService: PaymentMethodTypeService;
  let paymentGatewayService: PaymentGatewayService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [RegionalPaymentMethodUpdateComponent],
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
      .overrideTemplate(RegionalPaymentMethodUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(RegionalPaymentMethodUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    regionalPaymentMethodFormService = TestBed.inject(RegionalPaymentMethodFormService);
    regionalPaymentMethodService = TestBed.inject(RegionalPaymentMethodService);
    countryService = TestBed.inject(CountryService);
    stateService = TestBed.inject(StateService);
    cityService = TestBed.inject(CityService);
    paymentMethodTypeService = TestBed.inject(PaymentMethodTypeService);
    paymentGatewayService = TestBed.inject(PaymentGatewayService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call Country query and add missing value', () => {
      const regionalPaymentMethod: IRegionalPaymentMethod = { id: 456 };
      const country: ICountry = { id: 74125 };
      regionalPaymentMethod.country = country;

      const countryCollection: ICountry[] = [{ id: 3956 }];
      jest.spyOn(countryService, 'query').mockReturnValue(of(new HttpResponse({ body: countryCollection })));
      const additionalCountries = [country];
      const expectedCollection: ICountry[] = [...additionalCountries, ...countryCollection];
      jest.spyOn(countryService, 'addCountryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ regionalPaymentMethod });
      comp.ngOnInit();

      expect(countryService.query).toHaveBeenCalled();
      expect(countryService.addCountryToCollectionIfMissing).toHaveBeenCalledWith(
        countryCollection,
        ...additionalCountries.map(expect.objectContaining)
      );
      expect(comp.countriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call State query and add missing value', () => {
      const regionalPaymentMethod: IRegionalPaymentMethod = { id: 456 };
      const state: IState = { id: 14536 };
      regionalPaymentMethod.state = state;

      const stateCollection: IState[] = [{ id: 39540 }];
      jest.spyOn(stateService, 'query').mockReturnValue(of(new HttpResponse({ body: stateCollection })));
      const additionalStates = [state];
      const expectedCollection: IState[] = [...additionalStates, ...stateCollection];
      jest.spyOn(stateService, 'addStateToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ regionalPaymentMethod });
      comp.ngOnInit();

      expect(stateService.query).toHaveBeenCalled();
      expect(stateService.addStateToCollectionIfMissing).toHaveBeenCalledWith(
        stateCollection,
        ...additionalStates.map(expect.objectContaining)
      );
      expect(comp.statesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call City query and add missing value', () => {
      const regionalPaymentMethod: IRegionalPaymentMethod = { id: 456 };
      const city: ICity = { id: 22189 };
      regionalPaymentMethod.city = city;

      const cityCollection: ICity[] = [{ id: 26174 }];
      jest.spyOn(cityService, 'query').mockReturnValue(of(new HttpResponse({ body: cityCollection })));
      const additionalCities = [city];
      const expectedCollection: ICity[] = [...additionalCities, ...cityCollection];
      jest.spyOn(cityService, 'addCityToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ regionalPaymentMethod });
      comp.ngOnInit();

      expect(cityService.query).toHaveBeenCalled();
      expect(cityService.addCityToCollectionIfMissing).toHaveBeenCalledWith(
        cityCollection,
        ...additionalCities.map(expect.objectContaining)
      );
      expect(comp.citiesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call PaymentMethodType query and add missing value', () => {
      const regionalPaymentMethod: IRegionalPaymentMethod = { id: 456 };
      const paymentMethodType: IPaymentMethodType = { id: 91472 };
      regionalPaymentMethod.paymentMethodType = paymentMethodType;

      const paymentMethodTypeCollection: IPaymentMethodType[] = [{ id: 24259 }];
      jest.spyOn(paymentMethodTypeService, 'query').mockReturnValue(of(new HttpResponse({ body: paymentMethodTypeCollection })));
      const additionalPaymentMethodTypes = [paymentMethodType];
      const expectedCollection: IPaymentMethodType[] = [...additionalPaymentMethodTypes, ...paymentMethodTypeCollection];
      jest.spyOn(paymentMethodTypeService, 'addPaymentMethodTypeToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ regionalPaymentMethod });
      comp.ngOnInit();

      expect(paymentMethodTypeService.query).toHaveBeenCalled();
      expect(paymentMethodTypeService.addPaymentMethodTypeToCollectionIfMissing).toHaveBeenCalledWith(
        paymentMethodTypeCollection,
        ...additionalPaymentMethodTypes.map(expect.objectContaining)
      );
      expect(comp.paymentMethodTypesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call PaymentGateway query and add missing value', () => {
      const regionalPaymentMethod: IRegionalPaymentMethod = { id: 456 };
      const gateway: IPaymentGateway = { id: 94194 };
      regionalPaymentMethod.gateway = gateway;

      const paymentGatewayCollection: IPaymentGateway[] = [{ id: 50946 }];
      jest.spyOn(paymentGatewayService, 'query').mockReturnValue(of(new HttpResponse({ body: paymentGatewayCollection })));
      const additionalPaymentGateways = [gateway];
      const expectedCollection: IPaymentGateway[] = [...additionalPaymentGateways, ...paymentGatewayCollection];
      jest.spyOn(paymentGatewayService, 'addPaymentGatewayToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ regionalPaymentMethod });
      comp.ngOnInit();

      expect(paymentGatewayService.query).toHaveBeenCalled();
      expect(paymentGatewayService.addPaymentGatewayToCollectionIfMissing).toHaveBeenCalledWith(
        paymentGatewayCollection,
        ...additionalPaymentGateways.map(expect.objectContaining)
      );
      expect(comp.paymentGatewaysSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const regionalPaymentMethod: IRegionalPaymentMethod = { id: 456 };
      const country: ICountry = { id: 85807 };
      regionalPaymentMethod.country = country;
      const state: IState = { id: 98711 };
      regionalPaymentMethod.state = state;
      const city: ICity = { id: 74626 };
      regionalPaymentMethod.city = city;
      const paymentMethodType: IPaymentMethodType = { id: 6448 };
      regionalPaymentMethod.paymentMethodType = paymentMethodType;
      const gateway: IPaymentGateway = { id: 28547 };
      regionalPaymentMethod.gateway = gateway;

      activatedRoute.data = of({ regionalPaymentMethod });
      comp.ngOnInit();

      expect(comp.countriesSharedCollection).toContain(country);
      expect(comp.statesSharedCollection).toContain(state);
      expect(comp.citiesSharedCollection).toContain(city);
      expect(comp.paymentMethodTypesSharedCollection).toContain(paymentMethodType);
      expect(comp.paymentGatewaysSharedCollection).toContain(gateway);
      expect(comp.regionalPaymentMethod).toEqual(regionalPaymentMethod);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IRegionalPaymentMethod>>();
      const regionalPaymentMethod = { id: 123 };
      jest.spyOn(regionalPaymentMethodFormService, 'getRegionalPaymentMethod').mockReturnValue(regionalPaymentMethod);
      jest.spyOn(regionalPaymentMethodService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ regionalPaymentMethod });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: regionalPaymentMethod }));
      saveSubject.complete();

      // THEN
      expect(regionalPaymentMethodFormService.getRegionalPaymentMethod).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(regionalPaymentMethodService.update).toHaveBeenCalledWith(expect.objectContaining(regionalPaymentMethod));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IRegionalPaymentMethod>>();
      const regionalPaymentMethod = { id: 123 };
      jest.spyOn(regionalPaymentMethodFormService, 'getRegionalPaymentMethod').mockReturnValue({ id: null });
      jest.spyOn(regionalPaymentMethodService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ regionalPaymentMethod: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: regionalPaymentMethod }));
      saveSubject.complete();

      // THEN
      expect(regionalPaymentMethodFormService.getRegionalPaymentMethod).toHaveBeenCalled();
      expect(regionalPaymentMethodService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IRegionalPaymentMethod>>();
      const regionalPaymentMethod = { id: 123 };
      jest.spyOn(regionalPaymentMethodService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ regionalPaymentMethod });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(regionalPaymentMethodService.update).toHaveBeenCalled();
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

    describe('comparePaymentMethodType', () => {
      it('Should forward to paymentMethodTypeService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(paymentMethodTypeService, 'comparePaymentMethodType');
        comp.comparePaymentMethodType(entity, entity2);
        expect(paymentMethodTypeService.comparePaymentMethodType).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('comparePaymentGateway', () => {
      it('Should forward to paymentGatewayService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(paymentGatewayService, 'comparePaymentGateway');
        comp.comparePaymentGateway(entity, entity2);
        expect(paymentGatewayService.comparePaymentGateway).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
