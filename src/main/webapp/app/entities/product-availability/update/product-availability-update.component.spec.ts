import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { ProductAvailabilityFormService } from './product-availability-form.service';
import { ProductAvailabilityService } from '../service/product-availability.service';
import { IProductAvailability } from '../product-availability.model';
import { IProductVariant } from 'app/entities/product-variant/product-variant.model';
import { ProductVariantService } from 'app/entities/product-variant/service/product-variant.service';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IProduct } from 'app/entities/product/product.model';
import { ProductService } from 'app/entities/product/service/product.service';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';
import { IState } from 'app/entities/state/state.model';
import { StateService } from 'app/entities/state/service/state.service';
import { ICity } from 'app/entities/city/city.model';
import { CityService } from 'app/entities/city/service/city.service';

import { ProductAvailabilityUpdateComponent } from './product-availability-update.component';

describe('ProductAvailability Management Update Component', () => {
  let comp: ProductAvailabilityUpdateComponent;
  let fixture: ComponentFixture<ProductAvailabilityUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let productAvailabilityFormService: ProductAvailabilityFormService;
  let productAvailabilityService: ProductAvailabilityService;
  let productVariantService: ProductVariantService;
  let userService: UserService;
  let productService: ProductService;
  let countryService: CountryService;
  let stateService: StateService;
  let cityService: CityService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [ProductAvailabilityUpdateComponent],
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
      .overrideTemplate(ProductAvailabilityUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ProductAvailabilityUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    productAvailabilityFormService = TestBed.inject(ProductAvailabilityFormService);
    productAvailabilityService = TestBed.inject(ProductAvailabilityService);
    productVariantService = TestBed.inject(ProductVariantService);
    userService = TestBed.inject(UserService);
    productService = TestBed.inject(ProductService);
    countryService = TestBed.inject(CountryService);
    stateService = TestBed.inject(StateService);
    cityService = TestBed.inject(CityService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call ProductVariant query and add missing value', () => {
      const productAvailability: IProductAvailability = { id: 456 };
      const variant: IProductVariant = { id: 54905 };
      productAvailability.variant = variant;

      const productVariantCollection: IProductVariant[] = [{ id: 29957 }];
      jest.spyOn(productVariantService, 'query').mockReturnValue(of(new HttpResponse({ body: productVariantCollection })));
      const additionalProductVariants = [variant];
      const expectedCollection: IProductVariant[] = [...additionalProductVariants, ...productVariantCollection];
      jest.spyOn(productVariantService, 'addProductVariantToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productAvailability });
      comp.ngOnInit();

      expect(productVariantService.query).toHaveBeenCalled();
      expect(productVariantService.addProductVariantToCollectionIfMissing).toHaveBeenCalledWith(
        productVariantCollection,
        ...additionalProductVariants.map(expect.objectContaining)
      );
      expect(comp.productVariantsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call User query and add missing value', () => {
      const productAvailability: IProductAvailability = { id: 456 };
      const createdBy: IUser = { id: 88178 };
      productAvailability.createdBy = createdBy;
      const modifiedBy: IUser = { id: 43196 };
      productAvailability.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 80473 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productAvailability });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Product query and add missing value', () => {
      const productAvailability: IProductAvailability = { id: 456 };
      const product: IProduct = { id: 57310 };
      productAvailability.product = product;

      const productCollection: IProduct[] = [{ id: 32581 }];
      jest.spyOn(productService, 'query').mockReturnValue(of(new HttpResponse({ body: productCollection })));
      const additionalProducts = [product];
      const expectedCollection: IProduct[] = [...additionalProducts, ...productCollection];
      jest.spyOn(productService, 'addProductToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productAvailability });
      comp.ngOnInit();

      expect(productService.query).toHaveBeenCalled();
      expect(productService.addProductToCollectionIfMissing).toHaveBeenCalledWith(
        productCollection,
        ...additionalProducts.map(expect.objectContaining)
      );
      expect(comp.productsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Country query and add missing value', () => {
      const productAvailability: IProductAvailability = { id: 456 };
      const country: ICountry = { id: 78739 };
      productAvailability.country = country;

      const countryCollection: ICountry[] = [{ id: 77792 }];
      jest.spyOn(countryService, 'query').mockReturnValue(of(new HttpResponse({ body: countryCollection })));
      const additionalCountries = [country];
      const expectedCollection: ICountry[] = [...additionalCountries, ...countryCollection];
      jest.spyOn(countryService, 'addCountryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productAvailability });
      comp.ngOnInit();

      expect(countryService.query).toHaveBeenCalled();
      expect(countryService.addCountryToCollectionIfMissing).toHaveBeenCalledWith(
        countryCollection,
        ...additionalCountries.map(expect.objectContaining)
      );
      expect(comp.countriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call State query and add missing value', () => {
      const productAvailability: IProductAvailability = { id: 456 };
      const state: IState = { id: 57418 };
      productAvailability.state = state;

      const stateCollection: IState[] = [{ id: 94456 }];
      jest.spyOn(stateService, 'query').mockReturnValue(of(new HttpResponse({ body: stateCollection })));
      const additionalStates = [state];
      const expectedCollection: IState[] = [...additionalStates, ...stateCollection];
      jest.spyOn(stateService, 'addStateToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productAvailability });
      comp.ngOnInit();

      expect(stateService.query).toHaveBeenCalled();
      expect(stateService.addStateToCollectionIfMissing).toHaveBeenCalledWith(
        stateCollection,
        ...additionalStates.map(expect.objectContaining)
      );
      expect(comp.statesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call City query and add missing value', () => {
      const productAvailability: IProductAvailability = { id: 456 };
      const city: ICity = { id: 55671 };
      productAvailability.city = city;

      const cityCollection: ICity[] = [{ id: 24625 }];
      jest.spyOn(cityService, 'query').mockReturnValue(of(new HttpResponse({ body: cityCollection })));
      const additionalCities = [city];
      const expectedCollection: ICity[] = [...additionalCities, ...cityCollection];
      jest.spyOn(cityService, 'addCityToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productAvailability });
      comp.ngOnInit();

      expect(cityService.query).toHaveBeenCalled();
      expect(cityService.addCityToCollectionIfMissing).toHaveBeenCalledWith(
        cityCollection,
        ...additionalCities.map(expect.objectContaining)
      );
      expect(comp.citiesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const productAvailability: IProductAvailability = { id: 456 };
      const variant: IProductVariant = { id: 31480 };
      productAvailability.variant = variant;
      const createdBy: IUser = { id: 44349 };
      productAvailability.createdBy = createdBy;
      const modifiedBy: IUser = { id: 18996 };
      productAvailability.modifiedBy = modifiedBy;
      const product: IProduct = { id: 24868 };
      productAvailability.product = product;
      const country: ICountry = { id: 83482 };
      productAvailability.country = country;
      const state: IState = { id: 69955 };
      productAvailability.state = state;
      const city: ICity = { id: 75433 };
      productAvailability.city = city;

      activatedRoute.data = of({ productAvailability });
      comp.ngOnInit();

      expect(comp.productVariantsSharedCollection).toContain(variant);
      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.productsSharedCollection).toContain(product);
      expect(comp.countriesSharedCollection).toContain(country);
      expect(comp.statesSharedCollection).toContain(state);
      expect(comp.citiesSharedCollection).toContain(city);
      expect(comp.productAvailability).toEqual(productAvailability);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductAvailability>>();
      const productAvailability = { id: 123 };
      jest.spyOn(productAvailabilityFormService, 'getProductAvailability').mockReturnValue(productAvailability);
      jest.spyOn(productAvailabilityService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productAvailability });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: productAvailability }));
      saveSubject.complete();

      // THEN
      expect(productAvailabilityFormService.getProductAvailability).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(productAvailabilityService.update).toHaveBeenCalledWith(expect.objectContaining(productAvailability));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductAvailability>>();
      const productAvailability = { id: 123 };
      jest.spyOn(productAvailabilityFormService, 'getProductAvailability').mockReturnValue({ id: null });
      jest.spyOn(productAvailabilityService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productAvailability: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: productAvailability }));
      saveSubject.complete();

      // THEN
      expect(productAvailabilityFormService.getProductAvailability).toHaveBeenCalled();
      expect(productAvailabilityService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductAvailability>>();
      const productAvailability = { id: 123 };
      jest.spyOn(productAvailabilityService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productAvailability });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(productAvailabilityService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareProductVariant', () => {
      it('Should forward to productVariantService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(productVariantService, 'compareProductVariant');
        comp.compareProductVariant(entity, entity2);
        expect(productVariantService.compareProductVariant).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareUser', () => {
      it('Should forward to userService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(userService, 'compareUser');
        comp.compareUser(entity, entity2);
        expect(userService.compareUser).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareProduct', () => {
      it('Should forward to productService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(productService, 'compareProduct');
        comp.compareProduct(entity, entity2);
        expect(productService.compareProduct).toHaveBeenCalledWith(entity, entity2);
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
  });
});
