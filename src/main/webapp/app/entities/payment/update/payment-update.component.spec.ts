import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { PaymentFormService } from './payment-form.service';
import { PaymentService } from '../service/payment.service';
import { IPayment } from '../payment.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IOrder } from 'app/entities/order/order.model';
import { OrderService } from 'app/entities/order/service/order.service';
import { IPaymentGateway } from 'app/entities/payment-gateway/payment-gateway.model';
import { PaymentGatewayService } from 'app/entities/payment-gateway/service/payment-gateway.service';
import { IPaymentMethodType } from 'app/entities/payment-method-type/payment-method-type.model';
import { PaymentMethodTypeService } from 'app/entities/payment-method-type/service/payment-method-type.service';

import { PaymentUpdateComponent } from './payment-update.component';

describe('Payment Management Update Component', () => {
  let comp: PaymentUpdateComponent;
  let fixture: ComponentFixture<PaymentUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let paymentFormService: PaymentFormService;
  let paymentService: PaymentService;
  let userService: UserService;
  let orderService: OrderService;
  let paymentGatewayService: PaymentGatewayService;
  let paymentMethodTypeService: PaymentMethodTypeService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [PaymentUpdateComponent],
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
      .overrideTemplate(PaymentUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(PaymentUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    paymentFormService = TestBed.inject(PaymentFormService);
    paymentService = TestBed.inject(PaymentService);
    userService = TestBed.inject(UserService);
    orderService = TestBed.inject(OrderService);
    paymentGatewayService = TestBed.inject(PaymentGatewayService);
    paymentMethodTypeService = TestBed.inject(PaymentMethodTypeService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const payment: IPayment = { id: 456 };
      const createdBy: IUser = { id: 95509 };
      payment.createdBy = createdBy;
      const modifiedBy: IUser = { id: 94532 };
      payment.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 22414 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ payment });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Order query and add missing value', () => {
      const payment: IPayment = { id: 456 };
      const order: IOrder = { id: 74682 };
      payment.order = order;

      const orderCollection: IOrder[] = [{ id: 37678 }];
      jest.spyOn(orderService, 'query').mockReturnValue(of(new HttpResponse({ body: orderCollection })));
      const additionalOrders = [order];
      const expectedCollection: IOrder[] = [...additionalOrders, ...orderCollection];
      jest.spyOn(orderService, 'addOrderToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ payment });
      comp.ngOnInit();

      expect(orderService.query).toHaveBeenCalled();
      expect(orderService.addOrderToCollectionIfMissing).toHaveBeenCalledWith(
        orderCollection,
        ...additionalOrders.map(expect.objectContaining)
      );
      expect(comp.ordersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call PaymentGateway query and add missing value', () => {
      const payment: IPayment = { id: 456 };
      const gateway: IPaymentGateway = { id: 52930 };
      payment.gateway = gateway;

      const paymentGatewayCollection: IPaymentGateway[] = [{ id: 74175 }];
      jest.spyOn(paymentGatewayService, 'query').mockReturnValue(of(new HttpResponse({ body: paymentGatewayCollection })));
      const additionalPaymentGateways = [gateway];
      const expectedCollection: IPaymentGateway[] = [...additionalPaymentGateways, ...paymentGatewayCollection];
      jest.spyOn(paymentGatewayService, 'addPaymentGatewayToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ payment });
      comp.ngOnInit();

      expect(paymentGatewayService.query).toHaveBeenCalled();
      expect(paymentGatewayService.addPaymentGatewayToCollectionIfMissing).toHaveBeenCalledWith(
        paymentGatewayCollection,
        ...additionalPaymentGateways.map(expect.objectContaining)
      );
      expect(comp.paymentGatewaysSharedCollection).toEqual(expectedCollection);
    });

    it('Should call PaymentMethodType query and add missing value', () => {
      const payment: IPayment = { id: 456 };
      const paymentMethodType: IPaymentMethodType = { id: 61133 };
      payment.paymentMethodType = paymentMethodType;

      const paymentMethodTypeCollection: IPaymentMethodType[] = [{ id: 68131 }];
      jest.spyOn(paymentMethodTypeService, 'query').mockReturnValue(of(new HttpResponse({ body: paymentMethodTypeCollection })));
      const additionalPaymentMethodTypes = [paymentMethodType];
      const expectedCollection: IPaymentMethodType[] = [...additionalPaymentMethodTypes, ...paymentMethodTypeCollection];
      jest.spyOn(paymentMethodTypeService, 'addPaymentMethodTypeToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ payment });
      comp.ngOnInit();

      expect(paymentMethodTypeService.query).toHaveBeenCalled();
      expect(paymentMethodTypeService.addPaymentMethodTypeToCollectionIfMissing).toHaveBeenCalledWith(
        paymentMethodTypeCollection,
        ...additionalPaymentMethodTypes.map(expect.objectContaining)
      );
      expect(comp.paymentMethodTypesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const payment: IPayment = { id: 456 };
      const createdBy: IUser = { id: 22230 };
      payment.createdBy = createdBy;
      const modifiedBy: IUser = { id: 59005 };
      payment.modifiedBy = modifiedBy;
      const order: IOrder = { id: 87973 };
      payment.order = order;
      const gateway: IPaymentGateway = { id: 83345 };
      payment.gateway = gateway;
      const paymentMethodType: IPaymentMethodType = { id: 2646 };
      payment.paymentMethodType = paymentMethodType;

      activatedRoute.data = of({ payment });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.ordersSharedCollection).toContain(order);
      expect(comp.paymentGatewaysSharedCollection).toContain(gateway);
      expect(comp.paymentMethodTypesSharedCollection).toContain(paymentMethodType);
      expect(comp.payment).toEqual(payment);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IPayment>>();
      const payment = { id: 123 };
      jest.spyOn(paymentFormService, 'getPayment').mockReturnValue(payment);
      jest.spyOn(paymentService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ payment });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: payment }));
      saveSubject.complete();

      // THEN
      expect(paymentFormService.getPayment).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(paymentService.update).toHaveBeenCalledWith(expect.objectContaining(payment));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IPayment>>();
      const payment = { id: 123 };
      jest.spyOn(paymentFormService, 'getPayment').mockReturnValue({ id: null });
      jest.spyOn(paymentService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ payment: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: payment }));
      saveSubject.complete();

      // THEN
      expect(paymentFormService.getPayment).toHaveBeenCalled();
      expect(paymentService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IPayment>>();
      const payment = { id: 123 };
      jest.spyOn(paymentService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ payment });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(paymentService.update).toHaveBeenCalled();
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

    describe('comparePaymentGateway', () => {
      it('Should forward to paymentGatewayService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(paymentGatewayService, 'comparePaymentGateway');
        comp.comparePaymentGateway(entity, entity2);
        expect(paymentGatewayService.comparePaymentGateway).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('comparePaymentMethodType', () => {
      it('Should forward to paymentMethodTypeService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(paymentMethodTypeService, 'comparePaymentMethodType');
        comp.comparePaymentMethodType(entity, entity2);
        expect(paymentMethodTypeService.comparePaymentMethodType).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
