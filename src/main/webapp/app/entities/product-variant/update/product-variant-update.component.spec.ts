import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { ProductVariantFormService } from './product-variant-form.service';
import { ProductVariantService } from '../service/product-variant.service';
import { IProductVariant } from '../product-variant.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IProduct } from 'app/entities/product/product.model';
import { ProductService } from 'app/entities/product/service/product.service';

import { ProductVariantUpdateComponent } from './product-variant-update.component';

describe('ProductVariant Management Update Component', () => {
  let comp: ProductVariantUpdateComponent;
  let fixture: ComponentFixture<ProductVariantUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let productVariantFormService: ProductVariantFormService;
  let productVariantService: ProductVariantService;
  let userService: UserService;
  let productService: ProductService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [ProductVariantUpdateComponent],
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
      .overrideTemplate(ProductVariantUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ProductVariantUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    productVariantFormService = TestBed.inject(ProductVariantFormService);
    productVariantService = TestBed.inject(ProductVariantService);
    userService = TestBed.inject(UserService);
    productService = TestBed.inject(ProductService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const productVariant: IProductVariant = { id: 456 };
      const createdBy: IUser = { id: 72111 };
      productVariant.createdBy = createdBy;
      const modifiedBy: IUser = { id: 17148 };
      productVariant.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 16570 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productVariant });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Product query and add missing value', () => {
      const productVariant: IProductVariant = { id: 456 };
      const product: IProduct = { id: 66871 };
      productVariant.product = product;

      const productCollection: IProduct[] = [{ id: 59328 }];
      jest.spyOn(productService, 'query').mockReturnValue(of(new HttpResponse({ body: productCollection })));
      const additionalProducts = [product];
      const expectedCollection: IProduct[] = [...additionalProducts, ...productCollection];
      jest.spyOn(productService, 'addProductToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productVariant });
      comp.ngOnInit();

      expect(productService.query).toHaveBeenCalled();
      expect(productService.addProductToCollectionIfMissing).toHaveBeenCalledWith(
        productCollection,
        ...additionalProducts.map(expect.objectContaining)
      );
      expect(comp.productsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const productVariant: IProductVariant = { id: 456 };
      const createdBy: IUser = { id: 27575 };
      productVariant.createdBy = createdBy;
      const modifiedBy: IUser = { id: 66699 };
      productVariant.modifiedBy = modifiedBy;
      const product: IProduct = { id: 23867 };
      productVariant.product = product;

      activatedRoute.data = of({ productVariant });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.productsSharedCollection).toContain(product);
      expect(comp.productVariant).toEqual(productVariant);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductVariant>>();
      const productVariant = { id: 123 };
      jest.spyOn(productVariantFormService, 'getProductVariant').mockReturnValue(productVariant);
      jest.spyOn(productVariantService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productVariant });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: productVariant }));
      saveSubject.complete();

      // THEN
      expect(productVariantFormService.getProductVariant).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(productVariantService.update).toHaveBeenCalledWith(expect.objectContaining(productVariant));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductVariant>>();
      const productVariant = { id: 123 };
      jest.spyOn(productVariantFormService, 'getProductVariant').mockReturnValue({ id: null });
      jest.spyOn(productVariantService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productVariant: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: productVariant }));
      saveSubject.complete();

      // THEN
      expect(productVariantFormService.getProductVariant).toHaveBeenCalled();
      expect(productVariantService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductVariant>>();
      const productVariant = { id: 123 };
      jest.spyOn(productVariantService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productVariant });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(productVariantService.update).toHaveBeenCalled();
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
