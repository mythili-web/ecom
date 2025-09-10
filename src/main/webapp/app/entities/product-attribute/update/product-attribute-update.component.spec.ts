import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { ProductAttributeFormService } from './product-attribute-form.service';
import { ProductAttributeService } from '../service/product-attribute.service';
import { IProductAttribute } from '../product-attribute.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IProduct } from 'app/entities/product/product.model';
import { ProductService } from 'app/entities/product/service/product.service';

import { ProductAttributeUpdateComponent } from './product-attribute-update.component';

describe('ProductAttribute Management Update Component', () => {
  let comp: ProductAttributeUpdateComponent;
  let fixture: ComponentFixture<ProductAttributeUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let productAttributeFormService: ProductAttributeFormService;
  let productAttributeService: ProductAttributeService;
  let userService: UserService;
  let productService: ProductService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [ProductAttributeUpdateComponent],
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
      .overrideTemplate(ProductAttributeUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ProductAttributeUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    productAttributeFormService = TestBed.inject(ProductAttributeFormService);
    productAttributeService = TestBed.inject(ProductAttributeService);
    userService = TestBed.inject(UserService);
    productService = TestBed.inject(ProductService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const productAttribute: IProductAttribute = { id: 456 };
      const createdBy: IUser = { id: 30429 };
      productAttribute.createdBy = createdBy;
      const modifiedBy: IUser = { id: 97129 };
      productAttribute.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 20462 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productAttribute });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Product query and add missing value', () => {
      const productAttribute: IProductAttribute = { id: 456 };
      const product: IProduct = { id: 85813 };
      productAttribute.product = product;

      const productCollection: IProduct[] = [{ id: 33903 }];
      jest.spyOn(productService, 'query').mockReturnValue(of(new HttpResponse({ body: productCollection })));
      const additionalProducts = [product];
      const expectedCollection: IProduct[] = [...additionalProducts, ...productCollection];
      jest.spyOn(productService, 'addProductToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productAttribute });
      comp.ngOnInit();

      expect(productService.query).toHaveBeenCalled();
      expect(productService.addProductToCollectionIfMissing).toHaveBeenCalledWith(
        productCollection,
        ...additionalProducts.map(expect.objectContaining)
      );
      expect(comp.productsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const productAttribute: IProductAttribute = { id: 456 };
      const createdBy: IUser = { id: 35188 };
      productAttribute.createdBy = createdBy;
      const modifiedBy: IUser = { id: 70786 };
      productAttribute.modifiedBy = modifiedBy;
      const product: IProduct = { id: 51853 };
      productAttribute.product = product;

      activatedRoute.data = of({ productAttribute });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.productsSharedCollection).toContain(product);
      expect(comp.productAttribute).toEqual(productAttribute);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductAttribute>>();
      const productAttribute = { id: 123 };
      jest.spyOn(productAttributeFormService, 'getProductAttribute').mockReturnValue(productAttribute);
      jest.spyOn(productAttributeService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productAttribute });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: productAttribute }));
      saveSubject.complete();

      // THEN
      expect(productAttributeFormService.getProductAttribute).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(productAttributeService.update).toHaveBeenCalledWith(expect.objectContaining(productAttribute));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductAttribute>>();
      const productAttribute = { id: 123 };
      jest.spyOn(productAttributeFormService, 'getProductAttribute').mockReturnValue({ id: null });
      jest.spyOn(productAttributeService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productAttribute: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: productAttribute }));
      saveSubject.complete();

      // THEN
      expect(productAttributeFormService.getProductAttribute).toHaveBeenCalled();
      expect(productAttributeService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductAttribute>>();
      const productAttribute = { id: 123 };
      jest.spyOn(productAttributeService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productAttribute });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(productAttributeService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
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
  });
});
