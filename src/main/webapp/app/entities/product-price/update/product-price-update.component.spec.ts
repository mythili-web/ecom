import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { ProductPriceFormService } from './product-price-form.service';
import { ProductPriceService } from '../service/product-price.service';
import { IProductPrice } from '../product-price.model';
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

import { ProductPriceUpdateComponent } from './product-price-update.component';

describe('ProductPrice Management Update Component', () => {
  let comp: ProductPriceUpdateComponent;
  let fixture: ComponentFixture<ProductPriceUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let productPriceFormService: ProductPriceFormService;
  let productPriceService: ProductPriceService;
  let productVariantService: ProductVariantService;
  let userService: UserService;
  let productService: ProductService;
  let countryService: CountryService;
  let stateService: StateService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [ProductPriceUpdateComponent],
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
      .overrideTemplate(ProductPriceUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ProductPriceUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    productPriceFormService = TestBed.inject(ProductPriceFormService);
    productPriceService = TestBed.inject(ProductPriceService);
    productVariantService = TestBed.inject(ProductVariantService);
    userService = TestBed.inject(UserService);
    productService = TestBed.inject(ProductService);
    countryService = TestBed.inject(CountryService);
    stateService = TestBed.inject(StateService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call ProductVariant query and add missing value', () => {
      const productPrice: IProductPrice = { id: 456 };
      const variant: IProductVariant = { id: 85559 };
      productPrice.variant = variant;

      const productVariantCollection: IProductVariant[] = [{ id: 85035 }];
      jest.spyOn(productVariantService, 'query').mockReturnValue(of(new HttpResponse({ body: productVariantCollection })));
      const additionalProductVariants = [variant];
      const expectedCollection: IProductVariant[] = [...additionalProductVariants, ...productVariantCollection];
      jest.spyOn(productVariantService, 'addProductVariantToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productPrice });
      comp.ngOnInit();

      expect(productVariantService.query).toHaveBeenCalled();
      expect(productVariantService.addProductVariantToCollectionIfMissing).toHaveBeenCalledWith(
        productVariantCollection,
        ...additionalProductVariants.map(expect.objectContaining)
      );
      expect(comp.productVariantsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call User query and add missing value', () => {
      const productPrice: IProductPrice = { id: 456 };
      const createdBy: IUser = { id: 22998 };
      productPrice.createdBy = createdBy;
      const modifiedBy: IUser = { id: 58655 };
      productPrice.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 37834 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productPrice });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Product query and add missing value', () => {
      const productPrice: IProductPrice = { id: 456 };
      const product: IProduct = { id: 52348 };
      productPrice.product = product;

      const productCollection: IProduct[] = [{ id: 74246 }];
      jest.spyOn(productService, 'query').mockReturnValue(of(new HttpResponse({ body: productCollection })));
      const additionalProducts = [product];
      const expectedCollection: IProduct[] = [...additionalProducts, ...productCollection];
      jest.spyOn(productService, 'addProductToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productPrice });
      comp.ngOnInit();

      expect(productService.query).toHaveBeenCalled();
      expect(productService.addProductToCollectionIfMissing).toHaveBeenCalledWith(
        productCollection,
        ...additionalProducts.map(expect.objectContaining)
      );
      expect(comp.productsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Country query and add missing value', () => {
      const productPrice: IProductPrice = { id: 456 };
      const country: ICountry = { id: 49157 };
      productPrice.country = country;

      const countryCollection: ICountry[] = [{ id: 12645 }];
      jest.spyOn(countryService, 'query').mockReturnValue(of(new HttpResponse({ body: countryCollection })));
      const additionalCountries = [country];
      const expectedCollection: ICountry[] = [...additionalCountries, ...countryCollection];
      jest.spyOn(countryService, 'addCountryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productPrice });
      comp.ngOnInit();

      expect(countryService.query).toHaveBeenCalled();
      expect(countryService.addCountryToCollectionIfMissing).toHaveBeenCalledWith(
        countryCollection,
        ...additionalCountries.map(expect.objectContaining)
      );
      expect(comp.countriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call State query and add missing value', () => {
      const productPrice: IProductPrice = { id: 456 };
      const state: IState = { id: 17783 };
      productPrice.state = state;

      const stateCollection: IState[] = [{ id: 75621 }];
      jest.spyOn(stateService, 'query').mockReturnValue(of(new HttpResponse({ body: stateCollection })));
      const additionalStates = [state];
      const expectedCollection: IState[] = [...additionalStates, ...stateCollection];
      jest.spyOn(stateService, 'addStateToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productPrice });
      comp.ngOnInit();

      expect(stateService.query).toHaveBeenCalled();
      expect(stateService.addStateToCollectionIfMissing).toHaveBeenCalledWith(
        stateCollection,
        ...additionalStates.map(expect.objectContaining)
      );
      expect(comp.statesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const productPrice: IProductPrice = { id: 456 };
      const variant: IProductVariant = { id: 55559 };
      productPrice.variant = variant;
      const createdBy: IUser = { id: 21667 };
      productPrice.createdBy = createdBy;
      const modifiedBy: IUser = { id: 34921 };
      productPrice.modifiedBy = modifiedBy;
      const product: IProduct = { id: 90013 };
      productPrice.product = product;
      const country: ICountry = { id: 66561 };
      productPrice.country = country;
      const state: IState = { id: 43066 };
      productPrice.state = state;

      activatedRoute.data = of({ productPrice });
      comp.ngOnInit();

      expect(comp.productVariantsSharedCollection).toContain(variant);
      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.productsSharedCollection).toContain(product);
      expect(comp.countriesSharedCollection).toContain(country);
      expect(comp.statesSharedCollection).toContain(state);
      expect(comp.productPrice).toEqual(productPrice);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductPrice>>();
      const productPrice = { id: 123 };
      jest.spyOn(productPriceFormService, 'getProductPrice').mockReturnValue(productPrice);
      jest.spyOn(productPriceService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productPrice });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: productPrice }));
      saveSubject.complete();

      // THEN
      expect(productPriceFormService.getProductPrice).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(productPriceService.update).toHaveBeenCalledWith(expect.objectContaining(productPrice));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductPrice>>();
      const productPrice = { id: 123 };
      jest.spyOn(productPriceFormService, 'getProductPrice').mockReturnValue({ id: null });
      jest.spyOn(productPriceService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productPrice: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: productPrice }));
      saveSubject.complete();

      // THEN
      expect(productPriceFormService.getProductPrice).toHaveBeenCalled();
      expect(productPriceService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductPrice>>();
      const productPrice = { id: 123 };
      jest.spyOn(productPriceService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productPrice });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(productPriceService.update).toHaveBeenCalled();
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
  });
});
