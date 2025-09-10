import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { ProductMediaVariantFormService } from './product-media-variant-form.service';
import { ProductMediaVariantService } from '../service/product-media-variant.service';
import { IProductMediaVariant } from '../product-media-variant.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IProductMedia } from 'app/entities/product-media/product-media.model';
import { ProductMediaService } from 'app/entities/product-media/service/product-media.service';
import { IProductVariant } from 'app/entities/product-variant/product-variant.model';
import { ProductVariantService } from 'app/entities/product-variant/service/product-variant.service';

import { ProductMediaVariantUpdateComponent } from './product-media-variant-update.component';

describe('ProductMediaVariant Management Update Component', () => {
  let comp: ProductMediaVariantUpdateComponent;
  let fixture: ComponentFixture<ProductMediaVariantUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let productMediaVariantFormService: ProductMediaVariantFormService;
  let productMediaVariantService: ProductMediaVariantService;
  let userService: UserService;
  let productMediaService: ProductMediaService;
  let productVariantService: ProductVariantService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [ProductMediaVariantUpdateComponent],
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
      .overrideTemplate(ProductMediaVariantUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ProductMediaVariantUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    productMediaVariantFormService = TestBed.inject(ProductMediaVariantFormService);
    productMediaVariantService = TestBed.inject(ProductMediaVariantService);
    userService = TestBed.inject(UserService);
    productMediaService = TestBed.inject(ProductMediaService);
    productVariantService = TestBed.inject(ProductVariantService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const productMediaVariant: IProductMediaVariant = { id: 456 };
      const createdBy: IUser = { id: 83839 };
      productMediaVariant.createdBy = createdBy;
      const modifiedBy: IUser = { id: 22637 };
      productMediaVariant.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 27118 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productMediaVariant });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call ProductMedia query and add missing value', () => {
      const productMediaVariant: IProductMediaVariant = { id: 456 };
      const media: IProductMedia = { id: 16958 };
      productMediaVariant.media = media;

      const productMediaCollection: IProductMedia[] = [{ id: 66639 }];
      jest.spyOn(productMediaService, 'query').mockReturnValue(of(new HttpResponse({ body: productMediaCollection })));
      const additionalProductMedias = [media];
      const expectedCollection: IProductMedia[] = [...additionalProductMedias, ...productMediaCollection];
      jest.spyOn(productMediaService, 'addProductMediaToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productMediaVariant });
      comp.ngOnInit();

      expect(productMediaService.query).toHaveBeenCalled();
      expect(productMediaService.addProductMediaToCollectionIfMissing).toHaveBeenCalledWith(
        productMediaCollection,
        ...additionalProductMedias.map(expect.objectContaining)
      );
      expect(comp.productMediasSharedCollection).toEqual(expectedCollection);
    });

    it('Should call ProductVariant query and add missing value', () => {
      const productMediaVariant: IProductMediaVariant = { id: 456 };
      const variant: IProductVariant = { id: 22625 };
      productMediaVariant.variant = variant;

      const productVariantCollection: IProductVariant[] = [{ id: 10993 }];
      jest.spyOn(productVariantService, 'query').mockReturnValue(of(new HttpResponse({ body: productVariantCollection })));
      const additionalProductVariants = [variant];
      const expectedCollection: IProductVariant[] = [...additionalProductVariants, ...productVariantCollection];
      jest.spyOn(productVariantService, 'addProductVariantToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ productMediaVariant });
      comp.ngOnInit();

      expect(productVariantService.query).toHaveBeenCalled();
      expect(productVariantService.addProductVariantToCollectionIfMissing).toHaveBeenCalledWith(
        productVariantCollection,
        ...additionalProductVariants.map(expect.objectContaining)
      );
      expect(comp.productVariantsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const productMediaVariant: IProductMediaVariant = { id: 456 };
      const createdBy: IUser = { id: 8023 };
      productMediaVariant.createdBy = createdBy;
      const modifiedBy: IUser = { id: 79151 };
      productMediaVariant.modifiedBy = modifiedBy;
      const media: IProductMedia = { id: 85729 };
      productMediaVariant.media = media;
      const variant: IProductVariant = { id: 21646 };
      productMediaVariant.variant = variant;

      activatedRoute.data = of({ productMediaVariant });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.productMediasSharedCollection).toContain(media);
      expect(comp.productVariantsSharedCollection).toContain(variant);
      expect(comp.productMediaVariant).toEqual(productMediaVariant);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductMediaVariant>>();
      const productMediaVariant = { id: 123 };
      jest.spyOn(productMediaVariantFormService, 'getProductMediaVariant').mockReturnValue(productMediaVariant);
      jest.spyOn(productMediaVariantService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productMediaVariant });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: productMediaVariant }));
      saveSubject.complete();

      // THEN
      expect(productMediaVariantFormService.getProductMediaVariant).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(productMediaVariantService.update).toHaveBeenCalledWith(expect.objectContaining(productMediaVariant));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductMediaVariant>>();
      const productMediaVariant = { id: 123 };
      jest.spyOn(productMediaVariantFormService, 'getProductMediaVariant').mockReturnValue({ id: null });
      jest.spyOn(productMediaVariantService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productMediaVariant: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: productMediaVariant }));
      saveSubject.complete();

      // THEN
      expect(productMediaVariantFormService.getProductMediaVariant).toHaveBeenCalled();
      expect(productMediaVariantService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProductMediaVariant>>();
      const productMediaVariant = { id: 123 };
      jest.spyOn(productMediaVariantService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ productMediaVariant });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(productMediaVariantService.update).toHaveBeenCalled();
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

    describe('compareProductMedia', () => {
      it('Should forward to productMediaService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(productMediaService, 'compareProductMedia');
        comp.compareProductMedia(entity, entity2);
        expect(productMediaService.compareProductMedia).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareProductVariant', () => {
      it('Should forward to productVariantService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(productVariantService, 'compareProductVariant');
        comp.compareProductVariant(entity, entity2);
        expect(productVariantService.compareProductVariant).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
