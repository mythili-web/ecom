import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { OrderAdjustmentHistoryFormService } from './order-adjustment-history-form.service';
import { OrderAdjustmentHistoryService } from '../service/order-adjustment-history.service';
import { IOrderAdjustmentHistory } from '../order-adjustment-history.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IOrderAdjustment } from 'app/entities/order-adjustment/order-adjustment.model';
import { OrderAdjustmentService } from 'app/entities/order-adjustment/service/order-adjustment.service';

import { OrderAdjustmentHistoryUpdateComponent } from './order-adjustment-history-update.component';

describe('OrderAdjustmentHistory Management Update Component', () => {
  let comp: OrderAdjustmentHistoryUpdateComponent;
  let fixture: ComponentFixture<OrderAdjustmentHistoryUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let orderAdjustmentHistoryFormService: OrderAdjustmentHistoryFormService;
  let orderAdjustmentHistoryService: OrderAdjustmentHistoryService;
  let userService: UserService;
  let orderAdjustmentService: OrderAdjustmentService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [OrderAdjustmentHistoryUpdateComponent],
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
      .overrideTemplate(OrderAdjustmentHistoryUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(OrderAdjustmentHistoryUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    orderAdjustmentHistoryFormService = TestBed.inject(OrderAdjustmentHistoryFormService);
    orderAdjustmentHistoryService = TestBed.inject(OrderAdjustmentHistoryService);
    userService = TestBed.inject(UserService);
    orderAdjustmentService = TestBed.inject(OrderAdjustmentService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const orderAdjustmentHistory: IOrderAdjustmentHistory = { id: 456 };
      const appliedBy: IUser = { id: 40845 };
      orderAdjustmentHistory.appliedBy = appliedBy;
      const reversedBy: IUser = { id: 52777 };
      orderAdjustmentHistory.reversedBy = reversedBy;
      const createdBy: IUser = { id: 38648 };
      orderAdjustmentHistory.createdBy = createdBy;
      const modifiedBy: IUser = { id: 71535 };
      orderAdjustmentHistory.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 57764 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [appliedBy, reversedBy, createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ orderAdjustmentHistory });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call OrderAdjustment query and add missing value', () => {
      const orderAdjustmentHistory: IOrderAdjustmentHistory = { id: 456 };
      const orderAdjustment: IOrderAdjustment = { id: 1013 };
      orderAdjustmentHistory.orderAdjustment = orderAdjustment;

      const orderAdjustmentCollection: IOrderAdjustment[] = [{ id: 16675 }];
      jest.spyOn(orderAdjustmentService, 'query').mockReturnValue(of(new HttpResponse({ body: orderAdjustmentCollection })));
      const additionalOrderAdjustments = [orderAdjustment];
      const expectedCollection: IOrderAdjustment[] = [...additionalOrderAdjustments, ...orderAdjustmentCollection];
      jest.spyOn(orderAdjustmentService, 'addOrderAdjustmentToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ orderAdjustmentHistory });
      comp.ngOnInit();

      expect(orderAdjustmentService.query).toHaveBeenCalled();
      expect(orderAdjustmentService.addOrderAdjustmentToCollectionIfMissing).toHaveBeenCalledWith(
        orderAdjustmentCollection,
        ...additionalOrderAdjustments.map(expect.objectContaining)
      );
      expect(comp.orderAdjustmentsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const orderAdjustmentHistory: IOrderAdjustmentHistory = { id: 456 };
      const appliedBy: IUser = { id: 66216 };
      orderAdjustmentHistory.appliedBy = appliedBy;
      const reversedBy: IUser = { id: 24802 };
      orderAdjustmentHistory.reversedBy = reversedBy;
      const createdBy: IUser = { id: 1791 };
      orderAdjustmentHistory.createdBy = createdBy;
      const modifiedBy: IUser = { id: 88026 };
      orderAdjustmentHistory.modifiedBy = modifiedBy;
      const orderAdjustment: IOrderAdjustment = { id: 55711 };
      orderAdjustmentHistory.orderAdjustment = orderAdjustment;

      activatedRoute.data = of({ orderAdjustmentHistory });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(appliedBy);
      expect(comp.usersSharedCollection).toContain(reversedBy);
      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.orderAdjustmentsSharedCollection).toContain(orderAdjustment);
      expect(comp.orderAdjustmentHistory).toEqual(orderAdjustmentHistory);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IOrderAdjustmentHistory>>();
      const orderAdjustmentHistory = { id: 123 };
      jest.spyOn(orderAdjustmentHistoryFormService, 'getOrderAdjustmentHistory').mockReturnValue(orderAdjustmentHistory);
      jest.spyOn(orderAdjustmentHistoryService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ orderAdjustmentHistory });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: orderAdjustmentHistory }));
      saveSubject.complete();

      // THEN
      expect(orderAdjustmentHistoryFormService.getOrderAdjustmentHistory).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(orderAdjustmentHistoryService.update).toHaveBeenCalledWith(expect.objectContaining(orderAdjustmentHistory));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IOrderAdjustmentHistory>>();
      const orderAdjustmentHistory = { id: 123 };
      jest.spyOn(orderAdjustmentHistoryFormService, 'getOrderAdjustmentHistory').mockReturnValue({ id: null });
      jest.spyOn(orderAdjustmentHistoryService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ orderAdjustmentHistory: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: orderAdjustmentHistory }));
      saveSubject.complete();

      // THEN
      expect(orderAdjustmentHistoryFormService.getOrderAdjustmentHistory).toHaveBeenCalled();
      expect(orderAdjustmentHistoryService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IOrderAdjustmentHistory>>();
      const orderAdjustmentHistory = { id: 123 };
      jest.spyOn(orderAdjustmentHistoryService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ orderAdjustmentHistory });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(orderAdjustmentHistoryService.update).toHaveBeenCalled();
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

    describe('compareOrderAdjustment', () => {
      it('Should forward to orderAdjustmentService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(orderAdjustmentService, 'compareOrderAdjustment');
        comp.compareOrderAdjustment(entity, entity2);
        expect(orderAdjustmentService.compareOrderAdjustment).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
