import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { PaymentCategoryFormService } from './payment-category-form.service';
import { PaymentCategoryService } from '../service/payment-category.service';
import { IPaymentCategory } from '../payment-category.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';

import { PaymentCategoryUpdateComponent } from './payment-category-update.component';

describe('PaymentCategory Management Update Component', () => {
  let comp: PaymentCategoryUpdateComponent;
  let fixture: ComponentFixture<PaymentCategoryUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let paymentCategoryFormService: PaymentCategoryFormService;
  let paymentCategoryService: PaymentCategoryService;
  let userService: UserService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [PaymentCategoryUpdateComponent],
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
      .overrideTemplate(PaymentCategoryUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(PaymentCategoryUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    paymentCategoryFormService = TestBed.inject(PaymentCategoryFormService);
    paymentCategoryService = TestBed.inject(PaymentCategoryService);
    userService = TestBed.inject(UserService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call PaymentCategory query and add missing value', () => {
      const paymentCategory: IPaymentCategory = { id: 456 };
      const parent: IPaymentCategory = { id: 89611 };
      paymentCategory.parent = parent;

      const paymentCategoryCollection: IPaymentCategory[] = [{ id: 95532 }];
      jest.spyOn(paymentCategoryService, 'query').mockReturnValue(of(new HttpResponse({ body: paymentCategoryCollection })));
      const additionalPaymentCategories = [parent];
      const expectedCollection: IPaymentCategory[] = [...additionalPaymentCategories, ...paymentCategoryCollection];
      jest.spyOn(paymentCategoryService, 'addPaymentCategoryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ paymentCategory });
      comp.ngOnInit();

      expect(paymentCategoryService.query).toHaveBeenCalled();
      expect(paymentCategoryService.addPaymentCategoryToCollectionIfMissing).toHaveBeenCalledWith(
        paymentCategoryCollection,
        ...additionalPaymentCategories.map(expect.objectContaining)
      );
      expect(comp.paymentCategoriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call User query and add missing value', () => {
      const paymentCategory: IPaymentCategory = { id: 456 };
      const createdBy: IUser = { id: 76856 };
      paymentCategory.createdBy = createdBy;
      const modifiedBy: IUser = { id: 83875 };
      paymentCategory.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 38543 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ paymentCategory });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const paymentCategory: IPaymentCategory = { id: 456 };
      const parent: IPaymentCategory = { id: 35755 };
      paymentCategory.parent = parent;
      const createdBy: IUser = { id: 99424 };
      paymentCategory.createdBy = createdBy;
      const modifiedBy: IUser = { id: 79423 };
      paymentCategory.modifiedBy = modifiedBy;

      activatedRoute.data = of({ paymentCategory });
      comp.ngOnInit();

      expect(comp.paymentCategoriesSharedCollection).toContain(parent);
      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.paymentCategory).toEqual(paymentCategory);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IPaymentCategory>>();
      const paymentCategory = { id: 123 };
      jest.spyOn(paymentCategoryFormService, 'getPaymentCategory').mockReturnValue(paymentCategory);
      jest.spyOn(paymentCategoryService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ paymentCategory });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: paymentCategory }));
      saveSubject.complete();

      // THEN
      expect(paymentCategoryFormService.getPaymentCategory).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(paymentCategoryService.update).toHaveBeenCalledWith(expect.objectContaining(paymentCategory));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IPaymentCategory>>();
      const paymentCategory = { id: 123 };
      jest.spyOn(paymentCategoryFormService, 'getPaymentCategory').mockReturnValue({ id: null });
      jest.spyOn(paymentCategoryService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ paymentCategory: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: paymentCategory }));
      saveSubject.complete();

      // THEN
      expect(paymentCategoryFormService.getPaymentCategory).toHaveBeenCalled();
      expect(paymentCategoryService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IPaymentCategory>>();
      const paymentCategory = { id: 123 };
      jest.spyOn(paymentCategoryService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ paymentCategory });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(paymentCategoryService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('comparePaymentCategory', () => {
      it('Should forward to paymentCategoryService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(paymentCategoryService, 'comparePaymentCategory');
        comp.comparePaymentCategory(entity, entity2);
        expect(paymentCategoryService.comparePaymentCategory).toHaveBeenCalledWith(entity, entity2);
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
  });
});
