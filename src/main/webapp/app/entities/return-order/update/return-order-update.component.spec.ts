import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { ReturnOrderFormService } from './return-order-form.service';
import { ReturnOrderService } from '../service/return-order.service';
import { IReturnOrder } from '../return-order.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IOrder } from 'app/entities/order/order.model';
import { OrderService } from 'app/entities/order/service/order.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';

import { ReturnOrderUpdateComponent } from './return-order-update.component';

describe('ReturnOrder Management Update Component', () => {
  let comp: ReturnOrderUpdateComponent;
  let fixture: ComponentFixture<ReturnOrderUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let returnOrderFormService: ReturnOrderFormService;
  let returnOrderService: ReturnOrderService;
  let userService: UserService;
  let orderService: OrderService;
  let userProfileService: UserProfileService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [ReturnOrderUpdateComponent],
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
      .overrideTemplate(ReturnOrderUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ReturnOrderUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    returnOrderFormService = TestBed.inject(ReturnOrderFormService);
    returnOrderService = TestBed.inject(ReturnOrderService);
    userService = TestBed.inject(UserService);
    orderService = TestBed.inject(OrderService);
    userProfileService = TestBed.inject(UserProfileService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const returnOrder: IReturnOrder = { id: 456 };
      const createdBy: IUser = { id: 65060 };
      returnOrder.createdBy = createdBy;
      const modifiedBy: IUser = { id: 51316 };
      returnOrder.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 9354 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ returnOrder });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Order query and add missing value', () => {
      const returnOrder: IReturnOrder = { id: 456 };
      const order: IOrder = { id: 5070 };
      returnOrder.order = order;

      const orderCollection: IOrder[] = [{ id: 95857 }];
      jest.spyOn(orderService, 'query').mockReturnValue(of(new HttpResponse({ body: orderCollection })));
      const additionalOrders = [order];
      const expectedCollection: IOrder[] = [...additionalOrders, ...orderCollection];
      jest.spyOn(orderService, 'addOrderToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ returnOrder });
      comp.ngOnInit();

      expect(orderService.query).toHaveBeenCalled();
      expect(orderService.addOrderToCollectionIfMissing).toHaveBeenCalledWith(
        orderCollection,
        ...additionalOrders.map(expect.objectContaining)
      );
      expect(comp.ordersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call UserProfile query and add missing value', () => {
      const returnOrder: IReturnOrder = { id: 456 };
      const processedByUser: IUserProfile = { id: 92190 };
      returnOrder.processedByUser = processedByUser;

      const userProfileCollection: IUserProfile[] = [{ id: 66132 }];
      jest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [processedByUser];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      jest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ returnOrder });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(expect.objectContaining)
      );
      expect(comp.userProfilesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const returnOrder: IReturnOrder = { id: 456 };
      const createdBy: IUser = { id: 17220 };
      returnOrder.createdBy = createdBy;
      const modifiedBy: IUser = { id: 20590 };
      returnOrder.modifiedBy = modifiedBy;
      const order: IOrder = { id: 86093 };
      returnOrder.order = order;
      const processedByUser: IUserProfile = { id: 89364 };
      returnOrder.processedByUser = processedByUser;

      activatedRoute.data = of({ returnOrder });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.ordersSharedCollection).toContain(order);
      expect(comp.userProfilesSharedCollection).toContain(processedByUser);
      expect(comp.returnOrder).toEqual(returnOrder);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IReturnOrder>>();
      const returnOrder = { id: 123 };
      jest.spyOn(returnOrderFormService, 'getReturnOrder').mockReturnValue(returnOrder);
      jest.spyOn(returnOrderService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ returnOrder });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: returnOrder }));
      saveSubject.complete();

      // THEN
      expect(returnOrderFormService.getReturnOrder).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(returnOrderService.update).toHaveBeenCalledWith(expect.objectContaining(returnOrder));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IReturnOrder>>();
      const returnOrder = { id: 123 };
      jest.spyOn(returnOrderFormService, 'getReturnOrder').mockReturnValue({ id: null });
      jest.spyOn(returnOrderService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ returnOrder: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: returnOrder }));
      saveSubject.complete();

      // THEN
      expect(returnOrderFormService.getReturnOrder).toHaveBeenCalled();
      expect(returnOrderService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IReturnOrder>>();
      const returnOrder = { id: 123 };
      jest.spyOn(returnOrderService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ returnOrder });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(returnOrderService.update).toHaveBeenCalled();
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

    describe('compareUserProfile', () => {
      it('Should forward to userProfileService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(userProfileService, 'compareUserProfile');
        comp.compareUserProfile(entity, entity2);
        expect(userProfileService.compareUserProfile).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
