import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { ProductMediaFormService } from './product-media-form.service';
import { ProductMediaService } from '../service/product-media.service';
import { IProductMedia } from '../product-media.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IProduct } from 'app/entities/product/product.model';
import { ProductService } from 'app/entities/product/service/product.service';

import { ProductMediaUpdateComponent } from './product-media-update.component';

describe('ProductMedia Management Update Component', () => {
  let comp: ProductMediaUpdateComponent;
  let fixture: ComponentFixture<ProductMediaUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let productMediaFormService: ProductMediaFormService;
  let productMediaService: ProductMediaService;
  let userService: UserService;
  let productService: ProductService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [ProductMediaUpdateComponent],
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
      .overrideTemplate(ProductMediaUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ProductMediaUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    productMediaFormService = TestBed.inject(ProductMediaFormService);
    productMediaService = TestBed.inject(ProductMediaService);
    userService = TestBed.inject(UserService);
    productService = TestBed.inject(ProductService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const productMedia: IProductMedia = { id: 456 };
      const createdBy: IUser = { id: 59999 };
      productMedia.createdBy = createdBy;
      const modifiedBy: IUser = { id: 61009 };
      productMedia.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 88376 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productMedia });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Product query and add missing value', () => {
      const productMedia: IProductMedia = { id: 456 };
      const product: IProduct = { id: 40974 };
      productMedia.product = product;

      const productCollection: IProduct[] = [{ id: 33437 }];
      jest.spyOn(productService, 'query').mockReturnValue(of(new HttpResponse({ body: productCollection })));
      const additionalProducts = [product];
      const expectedCollection: IProduct[] = [...additionalProducts, ...productCollection];
      jest.spyOn(productService, 'addProductToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productMedia });
      comp.ngOnInit();

      expect(productService.query).toHaveBeenCalled();
      expect(productService.addProductToCollectionIfMissing).toHaveBeenCalledWith(
        productCollection,
        ...additionalProducts.map(expect.objectContaining)
      );
      expect(comp.productsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const productMedia: IProductMedia = { id: 456 };
      const createdBy: IUser = { id: 91668 };
      productMedia.createdBy = createdBy;
      const modifiedBy: IUser = { id: 48118 };
      productMedia.modifiedBy = modifiedBy;
      const product: IProduct = { id: 77027 };
      productMedia.product = product;

      activatedRoute.data = of({ productMedia });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.productsSharedCollection).toContain(product);
      expect(comp.productMedia).toEqual(productMedia);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductMedia>>();
      const productMedia = { id: 123 };
      jest.spyOn(productMediaFormService, 'getProductMedia').mockReturnValue(productMedia);
      jest.spyOn(productMediaService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productMedia });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: productMedia }));
      saveSubject.complete();

      // THEN
      expect(productMediaFormService.getProductMedia).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(productMediaService.update).toHaveBeenCalledWith(expect.objectContaining(productMedia));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductMedia>>();
      const productMedia = { id: 123 };
      jest.spyOn(productMediaFormService, 'getProductMedia').mockReturnValue({ id: null });
      jest.spyOn(productMediaService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productMedia: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: productMedia }));
      saveSubject.complete();

      // THEN
      expect(productMediaFormService.getProductMedia).toHaveBeenCalled();
      expect(productMediaService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductMedia>>();
      const productMedia = { id: 123 };
      jest.spyOn(productMediaService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productMedia });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(productMediaService.update).toHaveBeenCalled();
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
