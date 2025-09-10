import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { OrderAdjustmentFormService } from './order-adjustment-form.service';
import { OrderAdjustmentService } from '../service/order-adjustment.service';
import { IOrderAdjustment } from '../order-adjustment.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IOrder } from 'app/entities/order/order.model';
import { OrderService } from 'app/entities/order/service/order.service';

import { OrderAdjustmentUpdateComponent } from './order-adjustment-update.component';

describe('OrderAdjustment Management Update Component', () => {
  let comp: OrderAdjustmentUpdateComponent;
  let fixture: ComponentFixture<OrderAdjustmentUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let orderAdjustmentFormService: OrderAdjustmentFormService;
  let orderAdjustmentService: OrderAdjustmentService;
  let userService: UserService;
  let orderService: OrderService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [OrderAdjustmentUpdateComponent],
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
      .overrideTemplate(OrderAdjustmentUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(OrderAdjustmentUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    orderAdjustmentFormService = TestBed.inject(OrderAdjustmentFormService);
    orderAdjustmentService = TestBed.inject(OrderAdjustmentService);
    userService = TestBed.inject(UserService);
    orderService = TestBed.inject(OrderService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const orderAdjustment: IOrderAdjustment = { id: 456 };
      const createdBy: IUser = { id: 57645 };
      orderAdjustment.createdBy = createdBy;
      const approvedBy: IUser = { id: 26106 };
      orderAdjustment.approvedBy = approvedBy;

      const userCollection: IUser[] = [{ id: 80097 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, approvedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ orderAdjustment });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Order query and add missing value', () => {
      const orderAdjustment: IOrderAdjustment = { id: 456 };
      const order: IOrder = { id: 84340 };
      orderAdjustment.order = order;

      const orderCollection: IOrder[] = [{ id: 788 }];
      jest.spyOn(orderService, 'query').mockReturnValue(of(new HttpResponse({ body: orderCollection })));
      const additionalOrders = [order];
      const expectedCollection: IOrder[] = [...additionalOrders, ...orderCollection];
      jest.spyOn(orderService, 'addOrderToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ orderAdjustment });
      comp.ngOnInit();

      expect(orderService.query).toHaveBeenCalled();
      expect(orderService.addOrderToCollectionIfMissing).toHaveBeenCalledWith(
        orderCollection,
        ...additionalOrders.map(expect.objectContaining)
      );
      expect(comp.ordersSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const orderAdjustment: IOrderAdjustment = { id: 456 };
      const createdBy: IUser = { id: 49742 };
      orderAdjustment.createdBy = createdBy;
      const approvedBy: IUser = { id: 77189 };
      orderAdjustment.approvedBy = approvedBy;
      const order: IOrder = { id: 8980 };
      orderAdjustment.order = order;

      activatedRoute.data = of({ orderAdjustment });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(approvedBy);
      expect(comp.ordersSharedCollection).toContain(order);
      expect(comp.orderAdjustment).toEqual(orderAdjustment);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IOrderAdjustment>>();
      const orderAdjustment = { id: 123 };
      jest.spyOn(orderAdjustmentFormService, 'getOrderAdjustment').mockReturnValue(orderAdjustment);
      jest.spyOn(orderAdjustmentService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ orderAdjustment });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: orderAdjustment }));
      saveSubject.complete();

      // THEN
      expect(orderAdjustmentFormService.getOrderAdjustment).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(orderAdjustmentService.update).toHaveBeenCalledWith(expect.objectContaining(orderAdjustment));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IOrderAdjustment>>();
      const orderAdjustment = { id: 123 };
      jest.spyOn(orderAdjustmentFormService, 'getOrderAdjustment').mockReturnValue({ id: null });
      jest.spyOn(orderAdjustmentService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ orderAdjustment: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: orderAdjustment }));
      saveSubject.complete();

      // THEN
      expect(orderAdjustmentFormService.getOrderAdjustment).toHaveBeenCalled();
      expect(orderAdjustmentService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IOrderAdjustment>>();
      const orderAdjustment = { id: 123 };
      jest.spyOn(orderAdjustmentService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ orderAdjustment });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(orderAdjustmentService.update).toHaveBeenCalled();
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

    describe('compareOrder', () => {
      it('Should forward to orderService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(orderService, 'compareOrder');
        comp.compareOrder(entity, entity2);
        expect(orderService.compareOrder).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
