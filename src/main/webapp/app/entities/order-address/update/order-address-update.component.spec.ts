import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { OrderAddressFormService } from './order-address-form.service';
import { OrderAddressService } from '../service/order-address.service';
import { IOrderAddress } from '../order-address.model';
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

import { OrderAddressUpdateComponent } from './order-address-update.component';

describe('OrderAddress Management Update Component', () => {
  let comp: OrderAddressUpdateComponent;
  let fixture: ComponentFixture<OrderAddressUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let orderAddressFormService: OrderAddressFormService;
  let orderAddressService: OrderAddressService;
  let cityService: CityService;
  let stateService: StateService;
  let countryService: CountryService;
  let pincodeService: PincodeService;
  let orderService: OrderService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [OrderAddressUpdateComponent],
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
      .overrideTemplate(OrderAddressUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(OrderAddressUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    orderAddressFormService = TestBed.inject(OrderAddressFormService);
    orderAddressService = TestBed.inject(OrderAddressService);
    cityService = TestBed.inject(CityService);
    stateService = TestBed.inject(StateService);
    countryService = TestBed.inject(CountryService);
    pincodeService = TestBed.inject(PincodeService);
    orderService = TestBed.inject(OrderService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call City query and add missing value', () => {
      const orderAddress: IOrderAddress = { id: 456 };
      const city: ICity = { id: 7206 };
      orderAddress.city = city;

      const cityCollection: ICity[] = [{ id: 85319 }];
      jest.spyOn(cityService, 'query').mockReturnValue(of(new HttpResponse({ body: cityCollection })));
      const additionalCities = [city];
      const expectedCollection: ICity[] = [...additionalCities, ...cityCollection];
      jest.spyOn(cityService, 'addCityToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ orderAddress });
      comp.ngOnInit();

      expect(cityService.query).toHaveBeenCalled();
      expect(cityService.addCityToCollectionIfMissing).toHaveBeenCalledWith(
        cityCollection,
        ...additionalCities.map(expect.objectContaining)
      );
      expect(comp.citiesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call State query and add missing value', () => {
      const orderAddress: IOrderAddress = { id: 456 };
      const state: IState = { id: 88124 };
      orderAddress.state = state;

      const stateCollection: IState[] = [{ id: 19561 }];
      jest.spyOn(stateService, 'query').mockReturnValue(of(new HttpResponse({ body: stateCollection })));
      const additionalStates = [state];
      const expectedCollection: IState[] = [...additionalStates, ...stateCollection];
      jest.spyOn(stateService, 'addStateToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ orderAddress });
      comp.ngOnInit();

      expect(stateService.query).toHaveBeenCalled();
      expect(stateService.addStateToCollectionIfMissing).toHaveBeenCalledWith(
        stateCollection,
        ...additionalStates.map(expect.objectContaining)
      );
      expect(comp.statesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Country query and add missing value', () => {
      const orderAddress: IOrderAddress = { id: 456 };
      const country: ICountry = { id: 24405 };
      orderAddress.country = country;

      const countryCollection: ICountry[] = [{ id: 58253 }];
      jest.spyOn(countryService, 'query').mockReturnValue(of(new HttpResponse({ body: countryCollection })));
      const additionalCountries = [country];
      const expectedCollection: ICountry[] = [...additionalCountries, ...countryCollection];
      jest.spyOn(countryService, 'addCountryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ orderAddress });
      comp.ngOnInit();

      expect(countryService.query).toHaveBeenCalled();
      expect(countryService.addCountryToCollectionIfMissing).toHaveBeenCalledWith(
        countryCollection,
        ...additionalCountries.map(expect.objectContaining)
      );
      expect(comp.countriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Pincode query and add missing value', () => {
      const orderAddress: IOrderAddress = { id: 456 };
      const pincode: IPincode = { id: 14640 };
      orderAddress.pincode = pincode;

      const pincodeCollection: IPincode[] = [{ id: 92042 }];
      jest.spyOn(pincodeService, 'query').mockReturnValue(of(new HttpResponse({ body: pincodeCollection })));
      const additionalPincodes = [pincode];
      const expectedCollection: IPincode[] = [...additionalPincodes, ...pincodeCollection];
      jest.spyOn(pincodeService, 'addPincodeToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ orderAddress });
      comp.ngOnInit();

      expect(pincodeService.query).toHaveBeenCalled();
      expect(pincodeService.addPincodeToCollectionIfMissing).toHaveBeenCalledWith(
        pincodeCollection,
        ...additionalPincodes.map(expect.objectContaining)
      );
      expect(comp.pincodesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Order query and add missing value', () => {
      const orderAddress: IOrderAddress = { id: 456 };
      const order: IOrder = { id: 89571 };
      orderAddress.order = order;

      const orderCollection: IOrder[] = [{ id: 27538 }];
      jest.spyOn(orderService, 'query').mockReturnValue(of(new HttpResponse({ body: orderCollection })));
      const additionalOrders = [order];
      const expectedCollection: IOrder[] = [...additionalOrders, ...orderCollection];
      jest.spyOn(orderService, 'addOrderToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ orderAddress });
      comp.ngOnInit();

      expect(orderService.query).toHaveBeenCalled();
      expect(orderService.addOrderToCollectionIfMissing).toHaveBeenCalledWith(
        orderCollection,
        ...additionalOrders.map(expect.objectContaining)
      );
      expect(comp.ordersSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const orderAddress: IOrderAddress = { id: 456 };
      const city: ICity = { id: 22012 };
      orderAddress.city = city;
      const state: IState = { id: 46904 };
      orderAddress.state = state;
      const country: ICountry = { id: 91260 };
      orderAddress.country = country;
      const pincode: IPincode = { id: 60923 };
      orderAddress.pincode = pincode;
      const order: IOrder = { id: 11590 };
      orderAddress.order = order;

      activatedRoute.data = of({ orderAddress });
      comp.ngOnInit();

      expect(comp.citiesSharedCollection).toContain(city);
      expect(comp.statesSharedCollection).toContain(state);
      expect(comp.countriesSharedCollection).toContain(country);
      expect(comp.pincodesSharedCollection).toContain(pincode);
      expect(comp.ordersSharedCollection).toContain(order);
      expect(comp.orderAddress).toEqual(orderAddress);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IOrderAddress>>();
      const orderAddress = { id: 123 };
      jest.spyOn(orderAddressFormService, 'getOrderAddress').mockReturnValue(orderAddress);
      jest.spyOn(orderAddressService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ orderAddress });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: orderAddress }));
      saveSubject.complete();

      // THEN
      expect(orderAddressFormService.getOrderAddress).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(orderAddressService.update).toHaveBeenCalledWith(expect.objectContaining(orderAddress));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IOrderAddress>>();
      const orderAddress = { id: 123 };
      jest.spyOn(orderAddressFormService, 'getOrderAddress').mockReturnValue({ id: null });
      jest.spyOn(orderAddressService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ orderAddress: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: orderAddress }));
      saveSubject.complete();

      // THEN
      expect(orderAddressFormService.getOrderAddress).toHaveBeenCalled();
      expect(orderAddressService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IOrderAddress>>();
      const orderAddress = { id: 123 };
      jest.spyOn(orderAddressService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ orderAddress });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(orderAddressService.update).toHaveBeenCalled();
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

    describe('comparePincode', () => {
      it('Should forward to pincodeService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(pincodeService, 'comparePincode');
        comp.comparePincode(entity, entity2);
        expect(pincodeService.comparePincode).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareOrder', () => {
      it('Should forward to orderService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(orderService, 'compareOrder');
        comp.compareOrder(entity, entity2);
        expect(orderService.compareOrder).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
