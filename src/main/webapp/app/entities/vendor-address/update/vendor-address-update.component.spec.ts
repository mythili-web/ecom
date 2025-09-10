import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { VendorAddressFormService } from './vendor-address-form.service';
import { VendorAddressService } from '../service/vendor-address.service';
import { IVendorAddress } from '../vendor-address.model';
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

import { VendorAddressUpdateComponent } from './vendor-address-update.component';

describe('VendorAddress Management Update Component', () => {
  let comp: VendorAddressUpdateComponent;
  let fixture: ComponentFixture<VendorAddressUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let vendorAddressFormService: VendorAddressFormService;
  let vendorAddressService: VendorAddressService;
  let cityService: CityService;
  let stateService: StateService;
  let countryService: CountryService;
  let pincodeService: PincodeService;
  let vendorService: VendorService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [VendorAddressUpdateComponent],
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
      .overrideTemplate(VendorAddressUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(VendorAddressUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    vendorAddressFormService = TestBed.inject(VendorAddressFormService);
    vendorAddressService = TestBed.inject(VendorAddressService);
    cityService = TestBed.inject(CityService);
    stateService = TestBed.inject(StateService);
    countryService = TestBed.inject(CountryService);
    pincodeService = TestBed.inject(PincodeService);
    vendorService = TestBed.inject(VendorService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call City query and add missing value', () => {
      const vendorAddress: IVendorAddress = { id: 456 };
      const city: ICity = { id: 26838 };
      vendorAddress.city = city;

      const cityCollection: ICity[] = [{ id: 89207 }];
      jest.spyOn(cityService, 'query').mockReturnValue(of(new HttpResponse({ body: cityCollection })));
      const additionalCities = [city];
      const expectedCollection: ICity[] = [...additionalCities, ...cityCollection];
      jest.spyOn(cityService, 'addCityToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ vendorAddress });
      comp.ngOnInit();

      expect(cityService.query).toHaveBeenCalled();
      expect(cityService.addCityToCollectionIfMissing).toHaveBeenCalledWith(
        cityCollection,
        ...additionalCities.map(expect.objectContaining)
      );
      expect(comp.citiesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call State query and add missing value', () => {
      const vendorAddress: IVendorAddress = { id: 456 };
      const state: IState = { id: 66424 };
      vendorAddress.state = state;

      const stateCollection: IState[] = [{ id: 91788 }];
      jest.spyOn(stateService, 'query').mockReturnValue(of(new HttpResponse({ body: stateCollection })));
      const additionalStates = [state];
      const expectedCollection: IState[] = [...additionalStates, ...stateCollection];
      jest.spyOn(stateService, 'addStateToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ vendorAddress });
      comp.ngOnInit();

      expect(stateService.query).toHaveBeenCalled();
      expect(stateService.addStateToCollectionIfMissing).toHaveBeenCalledWith(
        stateCollection,
        ...additionalStates.map(expect.objectContaining)
      );
      expect(comp.statesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Country query and add missing value', () => {
      const vendorAddress: IVendorAddress = { id: 456 };
      const country: ICountry = { id: 24445 };
      vendorAddress.country = country;

      const countryCollection: ICountry[] = [{ id: 5875 }];
      jest.spyOn(countryService, 'query').mockReturnValue(of(new HttpResponse({ body: countryCollection })));
      const additionalCountries = [country];
      const expectedCollection: ICountry[] = [...additionalCountries, ...countryCollection];
      jest.spyOn(countryService, 'addCountryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ vendorAddress });
      comp.ngOnInit();

      expect(countryService.query).toHaveBeenCalled();
      expect(countryService.addCountryToCollectionIfMissing).toHaveBeenCalledWith(
        countryCollection,
        ...additionalCountries.map(expect.objectContaining)
      );
      expect(comp.countriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Pincode query and add missing value', () => {
      const vendorAddress: IVendorAddress = { id: 456 };
      const pincode: IPincode = { id: 85503 };
      vendorAddress.pincode = pincode;

      const pincodeCollection: IPincode[] = [{ id: 62888 }];
      jest.spyOn(pincodeService, 'query').mockReturnValue(of(new HttpResponse({ body: pincodeCollection })));
      const additionalPincodes = [pincode];
      const expectedCollection: IPincode[] = [...additionalPincodes, ...pincodeCollection];
      jest.spyOn(pincodeService, 'addPincodeToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ vendorAddress });
      comp.ngOnInit();

      expect(pincodeService.query).toHaveBeenCalled();
      expect(pincodeService.addPincodeToCollectionIfMissing).toHaveBeenCalledWith(
        pincodeCollection,
        ...additionalPincodes.map(expect.objectContaining)
      );
      expect(comp.pincodesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Vendor query and add missing value', () => {
      const vendorAddress: IVendorAddress = { id: 456 };
      const vendor: IVendor = { id: 24191 };
      vendorAddress.vendor = vendor;

      const vendorCollection: IVendor[] = [{ id: 65991 }];
      jest.spyOn(vendorService, 'query').mockReturnValue(of(new HttpResponse({ body: vendorCollection })));
      const additionalVendors = [vendor];
      const expectedCollection: IVendor[] = [...additionalVendors, ...vendorCollection];
      jest.spyOn(vendorService, 'addVendorToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ vendorAddress });
      comp.ngOnInit();

      expect(vendorService.query).toHaveBeenCalled();
      expect(vendorService.addVendorToCollectionIfMissing).toHaveBeenCalledWith(
        vendorCollection,
        ...additionalVendors.map(expect.objectContaining)
      );
      expect(comp.vendorsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const vendorAddress: IVendorAddress = { id: 456 };
      const city: ICity = { id: 98757 };
      vendorAddress.city = city;
      const state: IState = { id: 6848 };
      vendorAddress.state = state;
      const country: ICountry = { id: 71615 };
      vendorAddress.country = country;
      const pincode: IPincode = { id: 23588 };
      vendorAddress.pincode = pincode;
      const vendor: IVendor = { id: 24637 };
      vendorAddress.vendor = vendor;

      activatedRoute.data = of({ vendorAddress });
      comp.ngOnInit();

      expect(comp.citiesSharedCollection).toContain(city);
      expect(comp.statesSharedCollection).toContain(state);
      expect(comp.countriesSharedCollection).toContain(country);
      expect(comp.pincodesSharedCollection).toContain(pincode);
      expect(comp.vendorsSharedCollection).toContain(vendor);
      expect(comp.vendorAddress).toEqual(vendorAddress);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IVendorAddress>>();
      const vendorAddress = { id: 123 };
      jest.spyOn(vendorAddressFormService, 'getVendorAddress').mockReturnValue(vendorAddress);
      jest.spyOn(vendorAddressService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ vendorAddress });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: vendorAddress }));
      saveSubject.complete();

      // THEN
      expect(vendorAddressFormService.getVendorAddress).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(vendorAddressService.update).toHaveBeenCalledWith(expect.objectContaining(vendorAddress));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IVendorAddress>>();
      const vendorAddress = { id: 123 };
      jest.spyOn(vendorAddressFormService, 'getVendorAddress').mockReturnValue({ id: null });
      jest.spyOn(vendorAddressService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ vendorAddress: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: vendorAddress }));
      saveSubject.complete();

      // THEN
      expect(vendorAddressFormService.getVendorAddress).toHaveBeenCalled();
      expect(vendorAddressService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IVendorAddress>>();
      const vendorAddress = { id: 123 };
      jest.spyOn(vendorAddressService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ vendorAddress });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(vendorAddressService.update).toHaveBeenCalled();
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

    describe('compareVendor', () => {
      it('Should forward to vendorService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(vendorService, 'compareVendor');
        comp.compareVendor(entity, entity2);
        expect(vendorService.compareVendor).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
