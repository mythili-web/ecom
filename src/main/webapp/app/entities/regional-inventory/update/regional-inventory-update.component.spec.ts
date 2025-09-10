import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { RegionalInventoryFormService } from './regional-inventory-form.service';
import { RegionalInventoryService } from '../service/regional-inventory.service';
import { IRegionalInventory } from '../regional-inventory.model';
import { IProductVariant } from 'app/entities/product-variant/product-variant.model';
import { ProductVariantService } from 'app/entities/product-variant/service/product-variant.service';
import { IProduct } from 'app/entities/product/product.model';
import { ProductService } from 'app/entities/product/service/product.service';
import { IState } from 'app/entities/state/state.model';
import { StateService } from 'app/entities/state/service/state.service';
import { ICity } from 'app/entities/city/city.model';
import { CityService } from 'app/entities/city/service/city.service';

import { RegionalInventoryUpdateComponent } from './regional-inventory-update.component';

describe('RegionalInventory Management Update Component', () => {
  let comp: RegionalInventoryUpdateComponent;
  let fixture: ComponentFixture<RegionalInventoryUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let regionalInventoryFormService: RegionalInventoryFormService;
  let regionalInventoryService: RegionalInventoryService;
  let productVariantService: ProductVariantService;
  let productService: ProductService;
  let stateService: StateService;
  let cityService: CityService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [RegionalInventoryUpdateComponent],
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
      .overrideTemplate(RegionalInventoryUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(RegionalInventoryUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    regionalInventoryFormService = TestBed.inject(RegionalInventoryFormService);
    regionalInventoryService = TestBed.inject(RegionalInventoryService);
    productVariantService = TestBed.inject(ProductVariantService);
    productService = TestBed.inject(ProductService);
    stateService = TestBed.inject(StateService);
    cityService = TestBed.inject(CityService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call ProductVariant query and add missing value', () => {
      const regionalInventory: IRegionalInventory = { id: 456 };
      const variant: IProductVariant = { id: 95699 };
      regionalInventory.variant = variant;

      const productVariantCollection: IProductVariant[] = [{ id: 99422 }];
      jest.spyOn(productVariantService, 'query').mockReturnValue(of(new HttpResponse({ body: productVariantCollection })));
      const additionalProductVariants = [variant];
      const expectedCollection: IProductVariant[] = [...additionalProductVariants, ...productVariantCollection];
      jest.spyOn(productVariantService, 'addProductVariantToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ regionalInventory });
      comp.ngOnInit();

      expect(productVariantService.query).toHaveBeenCalled();
      expect(productVariantService.addProductVariantToCollectionIfMissing).toHaveBeenCalledWith(
        productVariantCollection,
        ...additionalProductVariants.map(expect.objectContaining)
      );
      expect(comp.productVariantsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Product query and add missing value', () => {
      const regionalInventory: IRegionalInventory = { id: 456 };
      const product: IProduct = { id: 64595 };
      regionalInventory.product = product;

      const productCollection: IProduct[] = [{ id: 51340 }];
      jest.spyOn(productService, 'query').mockReturnValue(of(new HttpResponse({ body: productCollection })));
      const additionalProducts = [product];
      const expectedCollection: IProduct[] = [...additionalProducts, ...productCollection];
      jest.spyOn(productService, 'addProductToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ regionalInventory });
      comp.ngOnInit();

      expect(productService.query).toHaveBeenCalled();
      expect(productService.addProductToCollectionIfMissing).toHaveBeenCalledWith(
        productCollection,
        ...additionalProducts.map(expect.objectContaining)
      );
      expect(comp.productsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call State query and add missing value', () => {
      const regionalInventory: IRegionalInventory = { id: 456 };
      const state: IState = { id: 64066 };
      regionalInventory.state = state;

      const stateCollection: IState[] = [{ id: 396 }];
      jest.spyOn(stateService, 'query').mockReturnValue(of(new HttpResponse({ body: stateCollection })));
      const additionalStates = [state];
      const expectedCollection: IState[] = [...additionalStates, ...stateCollection];
      jest.spyOn(stateService, 'addStateToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ regionalInventory });
      comp.ngOnInit();

      expect(stateService.query).toHaveBeenCalled();
      expect(stateService.addStateToCollectionIfMissing).toHaveBeenCalledWith(
        stateCollection,
        ...additionalStates.map(expect.objectContaining)
      );
      expect(comp.statesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call City query and add missing value', () => {
      const regionalInventory: IRegionalInventory = { id: 456 };
      const city: ICity = { id: 39101 };
      regionalInventory.city = city;

      const cityCollection: ICity[] = [{ id: 63986 }];
      jest.spyOn(cityService, 'query').mockReturnValue(of(new HttpResponse({ body: cityCollection })));
      const additionalCities = [city];
      const expectedCollection: ICity[] = [...additionalCities, ...cityCollection];
      jest.spyOn(cityService, 'addCityToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ regionalInventory });
      comp.ngOnInit();

      expect(cityService.query).toHaveBeenCalled();
      expect(cityService.addCityToCollectionIfMissing).toHaveBeenCalledWith(
        cityCollection,
        ...additionalCities.map(expect.objectContaining)
      );
      expect(comp.citiesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const regionalInventory: IRegionalInventory = { id: 456 };
      const variant: IProductVariant = { id: 51519 };
      regionalInventory.variant = variant;
      const product: IProduct = { id: 46279 };
      regionalInventory.product = product;
      const state: IState = { id: 14867 };
      regionalInventory.state = state;
      const city: ICity = { id: 79383 };
      regionalInventory.city = city;

      activatedRoute.data = of({ regionalInventory });
      comp.ngOnInit();

      expect(comp.productVariantsSharedCollection).toContain(variant);
      expect(comp.productsSharedCollection).toContain(product);
      expect(comp.statesSharedCollection).toContain(state);
      expect(comp.citiesSharedCollection).toContain(city);
      expect(comp.regionalInventory).toEqual(regionalInventory);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IRegionalInventory>>();
      const regionalInventory = { id: 123 };
      jest.spyOn(regionalInventoryFormService, 'getRegionalInventory').mockReturnValue(regionalInventory);
      jest.spyOn(regionalInventoryService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ regionalInventory });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: regionalInventory }));
      saveSubject.complete();

      // THEN
      expect(regionalInventoryFormService.getRegionalInventory).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(regionalInventoryService.update).toHaveBeenCalledWith(expect.objectContaining(regionalInventory));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IRegionalInventory>>();
      const regionalInventory = { id: 123 };
      jest.spyOn(regionalInventoryFormService, 'getRegionalInventory').mockReturnValue({ id: null });
      jest.spyOn(regionalInventoryService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ regionalInventory: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: regionalInventory }));
      saveSubject.complete();

      // THEN
      expect(regionalInventoryFormService.getRegionalInventory).toHaveBeenCalled();
      expect(regionalInventoryService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IRegionalInventory>>();
      const regionalInventory = { id: 123 };
      jest.spyOn(regionalInventoryService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ regionalInventory });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(regionalInventoryService.update).toHaveBeenCalled();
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

    describe('compareProduct', () => {
      it('Should forward to productService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(productService, 'compareProduct');
        comp.compareProduct(entity, entity2);
        expect(productService.compareProduct).toHaveBeenCalledWith(entity, entity2);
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
