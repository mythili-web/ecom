import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { PaymentMethodTypeFormService } from './payment-method-type-form.service';
import { PaymentMethodTypeService } from '../service/payment-method-type.service';
import { IPaymentMethodType } from '../payment-method-type.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IPaymentCategory } from 'app/entities/payment-category/payment-category.model';
import { PaymentCategoryService } from 'app/entities/payment-category/service/payment-category.service';
import { ISecurityLevel } from 'app/entities/security-level/security-level.model';
import { SecurityLevelService } from 'app/entities/security-level/service/security-level.service';

import { PaymentMethodTypeUpdateComponent } from './payment-method-type-update.component';

describe('PaymentMethodType Management Update Component', () => {
  let comp: PaymentMethodTypeUpdateComponent;
  let fixture: ComponentFixture<PaymentMethodTypeUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let paymentMethodTypeFormService: PaymentMethodTypeFormService;
  let paymentMethodTypeService: PaymentMethodTypeService;
  let userService: UserService;
  let paymentCategoryService: PaymentCategoryService;
  let securityLevelService: SecurityLevelService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [PaymentMethodTypeUpdateComponent],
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
      .overrideTemplate(PaymentMethodTypeUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(PaymentMethodTypeUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    paymentMethodTypeFormService = TestBed.inject(PaymentMethodTypeFormService);
    paymentMethodTypeService = TestBed.inject(PaymentMethodTypeService);
    userService = TestBed.inject(UserService);
    paymentCategoryService = TestBed.inject(PaymentCategoryService);
    securityLevelService = TestBed.inject(SecurityLevelService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const paymentMethodType: IPaymentMethodType = { id: 456 };
      const createdBy: IUser = { id: 98257 };
      paymentMethodType.createdBy = createdBy;
      const modifiedBy: IUser = { id: 93041 };
      paymentMethodType.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 68115 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ paymentMethodType });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call PaymentCategory query and add missing value', () => {
      const paymentMethodType: IPaymentMethodType = { id: 456 };
      const category: IPaymentCategory = { id: 83134 };
      paymentMethodType.category = category;

      const paymentCategoryCollection: IPaymentCategory[] = [{ id: 7457 }];
      jest.spyOn(paymentCategoryService, 'query').mockReturnValue(of(new HttpResponse({ body: paymentCategoryCollection })));
      const additionalPaymentCategories = [category];
      const expectedCollection: IPaymentCategory[] = [...additionalPaymentCategories, ...paymentCategoryCollection];
      jest.spyOn(paymentCategoryService, 'addPaymentCategoryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ paymentMethodType });
      comp.ngOnInit();

      expect(paymentCategoryService.query).toHaveBeenCalled();
      expect(paymentCategoryService.addPaymentCategoryToCollectionIfMissing).toHaveBeenCalledWith(
        paymentCategoryCollection,
        ...additionalPaymentCategories.map(expect.objectContaining)
      );
      expect(comp.paymentCategoriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call SecurityLevel query and add missing value', () => {
      const paymentMethodType: IPaymentMethodType = { id: 456 };
      const securityLevel: ISecurityLevel = { id: 42378 };
      paymentMethodType.securityLevel = securityLevel;

      const securityLevelCollection: ISecurityLevel[] = [{ id: 84679 }];
      jest.spyOn(securityLevelService, 'query').mockReturnValue(of(new HttpResponse({ body: securityLevelCollection })));
      const additionalSecurityLevels = [securityLevel];
      const expectedCollection: ISecurityLevel[] = [...additionalSecurityLevels, ...securityLevelCollection];
      jest.spyOn(securityLevelService, 'addSecurityLevelToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ paymentMethodType });
      comp.ngOnInit();

      expect(securityLevelService.query).toHaveBeenCalled();
      expect(securityLevelService.addSecurityLevelToCollectionIfMissing).toHaveBeenCalledWith(
        securityLevelCollection,
        ...additionalSecurityLevels.map(expect.objectContaining)
      );
      expect(comp.securityLevelsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const paymentMethodType: IPaymentMethodType = { id: 456 };
      const createdBy: IUser = { id: 70242 };
      paymentMethodType.createdBy = createdBy;
      const modifiedBy: IUser = { id: 42720 };
      paymentMethodType.modifiedBy = modifiedBy;
      const category: IPaymentCategory = { id: 85061 };
      paymentMethodType.category = category;
      const securityLevel: ISecurityLevel = { id: 80254 };
      paymentMethodType.securityLevel = securityLevel;

      activatedRoute.data = of({ paymentMethodType });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.paymentCategoriesSharedCollection).toContain(category);
      expect(comp.securityLevelsSharedCollection).toContain(securityLevel);
      expect(comp.paymentMethodType).toEqual(paymentMethodType);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IPaymentMethodType>>();
      const paymentMethodType = { id: 123 };
      jest.spyOn(paymentMethodTypeFormService, 'getPaymentMethodType').mockReturnValue(paymentMethodType);
      jest.spyOn(paymentMethodTypeService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ paymentMethodType });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: paymentMethodType }));
      saveSubject.complete();

      // THEN
      expect(paymentMethodTypeFormService.getPaymentMethodType).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(paymentMethodTypeService.update).toHaveBeenCalledWith(expect.objectContaining(paymentMethodType));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IPaymentMethodType>>();
      const paymentMethodType = { id: 123 };
      jest.spyOn(paymentMethodTypeFormService, 'getPaymentMethodType').mockReturnValue({ id: null });
      jest.spyOn(paymentMethodTypeService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ paymentMethodType: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: paymentMethodType }));
      saveSubject.complete();

      // THEN
      expect(paymentMethodTypeFormService.getPaymentMethodType).toHaveBeenCalled();
      expect(paymentMethodTypeService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IPaymentMethodType>>();
      const paymentMethodType = { id: 123 };
      jest.spyOn(paymentMethodTypeService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ paymentMethodType });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(paymentMethodTypeService.update).toHaveBeenCalled();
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

    describe('comparePaymentCategory', () => {
      it('Should forward to paymentCategoryService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(paymentCategoryService, 'comparePaymentCategory');
        comp.comparePaymentCategory(entity, entity2);
        expect(paymentCategoryService.comparePaymentCategory).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareSecurityLevel', () => {
      it('Should forward to securityLevelService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(securityLevelService, 'compareSecurityLevel');
        comp.compareSecurityLevel(entity, entity2);
        expect(securityLevelService.compareSecurityLevel).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
