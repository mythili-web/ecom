import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { DeliveryAttemptFormService } from './delivery-attempt-form.service';
import { DeliveryAttemptService } from '../service/delivery-attempt.service';
import { IDeliveryAttempt } from '../delivery-attempt.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { IPincode } from 'app/entities/pincode/pincode.model';
import { PincodeService } from 'app/entities/pincode/service/pincode.service';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IOrder } from 'app/entities/order/order.model';
import { OrderService } from 'app/entities/order/service/order.service';
import { IShipment } from 'app/entities/shipment/shipment.model';
import { ShipmentService } from 'app/entities/shipment/service/shipment.service';

import { DeliveryAttemptUpdateComponent } from './delivery-attempt-update.component';

describe('DeliveryAttempt Management Update Component', () => {
  let comp: DeliveryAttemptUpdateComponent;
  let fixture: ComponentFixture<DeliveryAttemptUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let deliveryAttemptFormService: DeliveryAttemptFormService;
  let deliveryAttemptService: DeliveryAttemptService;
  let userProfileService: UserProfileService;
  let pincodeService: PincodeService;
  let userService: UserService;
  let orderService: OrderService;
  let shipmentService: ShipmentService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [DeliveryAttemptUpdateComponent],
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
      .overrideTemplate(DeliveryAttemptUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(DeliveryAttemptUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    deliveryAttemptFormService = TestBed.inject(DeliveryAttemptFormService);
    deliveryAttemptService = TestBed.inject(DeliveryAttemptService);
    userProfileService = TestBed.inject(UserProfileService);
    pincodeService = TestBed.inject(PincodeService);
    userService = TestBed.inject(UserService);
    orderService = TestBed.inject(OrderService);
    shipmentService = TestBed.inject(ShipmentService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call UserProfile query and add missing value', () => {
      const deliveryAttempt: IDeliveryAttempt = { id: 456 };
      const deliveryAgent: IUserProfile = { id: 91498 };
      deliveryAttempt.deliveryAgent = deliveryAgent;

      const userProfileCollection: IUserProfile[] = [{ id: 23450 }];
      jest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [deliveryAgent];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      jest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ deliveryAttempt });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(expect.objectContaining)
      );
      expect(comp.userProfilesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Pincode query and add missing value', () => {
      const deliveryAttempt: IDeliveryAttempt = { id: 456 };
      const pincode: IPincode = { id: 86975 };
      deliveryAttempt.pincode = pincode;

      const pincodeCollection: IPincode[] = [{ id: 47346 }];
      jest.spyOn(pincodeService, 'query').mockReturnValue(of(new HttpResponse({ body: pincodeCollection })));
      const additionalPincodes = [pincode];
      const expectedCollection: IPincode[] = [...additionalPincodes, ...pincodeCollection];
      jest.spyOn(pincodeService, 'addPincodeToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ deliveryAttempt });
      comp.ngOnInit();

      expect(pincodeService.query).toHaveBeenCalled();
      expect(pincodeService.addPincodeToCollectionIfMissing).toHaveBeenCalledWith(
        pincodeCollection,
        ...additionalPincodes.map(expect.objectContaining)
      );
      expect(comp.pincodesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call User query and add missing value', () => {
      const deliveryAttempt: IDeliveryAttempt = { id: 456 };
      const createdBy: IUser = { id: 28847 };
      deliveryAttempt.createdBy = createdBy;
      const modifiedBy: IUser = { id: 82901 };
      deliveryAttempt.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 7673 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ deliveryAttempt });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Order query and add missing value', () => {
      const deliveryAttempt: IDeliveryAttempt = { id: 456 };
      const order: IOrder = { id: 46866 };
      deliveryAttempt.order = order;

      const orderCollection: IOrder[] = [{ id: 82506 }];
      jest.spyOn(orderService, 'query').mockReturnValue(of(new HttpResponse({ body: orderCollection })));
      const additionalOrders = [order];
      const expectedCollection: IOrder[] = [...additionalOrders, ...orderCollection];
      jest.spyOn(orderService, 'addOrderToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ deliveryAttempt });
      comp.ngOnInit();

      expect(orderService.query).toHaveBeenCalled();
      expect(orderService.addOrderToCollectionIfMissing).toHaveBeenCalledWith(
        orderCollection,
        ...additionalOrders.map(expect.objectContaining)
      );
      expect(comp.ordersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Shipment query and add missing value', () => {
      const deliveryAttempt: IDeliveryAttempt = { id: 456 };
      const shipment: IShipment = { id: 46408 };
      deliveryAttempt.shipment = shipment;

      const shipmentCollection: IShipment[] = [{ id: 52826 }];
      jest.spyOn(shipmentService, 'query').mockReturnValue(of(new HttpResponse({ body: shipmentCollection })));
      const additionalShipments = [shipment];
      const expectedCollection: IShipment[] = [...additionalShipments, ...shipmentCollection];
      jest.spyOn(shipmentService, 'addShipmentToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ deliveryAttempt });
      comp.ngOnInit();

      expect(shipmentService.query).toHaveBeenCalled();
      expect(shipmentService.addShipmentToCollectionIfMissing).toHaveBeenCalledWith(
        shipmentCollection,
        ...additionalShipments.map(expect.objectContaining)
      );
      expect(comp.shipmentsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const deliveryAttempt: IDeliveryAttempt = { id: 456 };
      const deliveryAgent: IUserProfile = { id: 86948 };
      deliveryAttempt.deliveryAgent = deliveryAgent;
      const pincode: IPincode = { id: 61140 };
      deliveryAttempt.pincode = pincode;
      const createdBy: IUser = { id: 23543 };
      deliveryAttempt.createdBy = createdBy;
      const modifiedBy: IUser = { id: 19615 };
      deliveryAttempt.modifiedBy = modifiedBy;
      const order: IOrder = { id: 21270 };
      deliveryAttempt.order = order;
      const shipment: IShipment = { id: 90908 };
      deliveryAttempt.shipment = shipment;

      activatedRoute.data = of({ deliveryAttempt });
      comp.ngOnInit();

      expect(comp.userProfilesSharedCollection).toContain(deliveryAgent);
      expect(comp.pincodesSharedCollection).toContain(pincode);
      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.ordersSharedCollection).toContain(order);
      expect(comp.shipmentsSharedCollection).toContain(shipment);
      expect(comp.deliveryAttempt).toEqual(deliveryAttempt);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IDeliveryAttempt>>();
      const deliveryAttempt = { id: 123 };
      jest.spyOn(deliveryAttemptFormService, 'getDeliveryAttempt').mockReturnValue(deliveryAttempt);
      jest.spyOn(deliveryAttemptService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ deliveryAttempt });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: deliveryAttempt }));
      saveSubject.complete();

      // THEN
      expect(deliveryAttemptFormService.getDeliveryAttempt).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(deliveryAttemptService.update).toHaveBeenCalledWith(expect.objectContaining(deliveryAttempt));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IDeliveryAttempt>>();
      const deliveryAttempt = { id: 123 };
      jest.spyOn(deliveryAttemptFormService, 'getDeliveryAttempt').mockReturnValue({ id: null });
      jest.spyOn(deliveryAttemptService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ deliveryAttempt: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: deliveryAttempt }));
      saveSubject.complete();

      // THEN
      expect(deliveryAttemptFormService.getDeliveryAttempt).toHaveBeenCalled();
      expect(deliveryAttemptService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IDeliveryAttempt>>();
      const deliveryAttempt = { id: 123 };
      jest.spyOn(deliveryAttemptService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ deliveryAttempt });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(deliveryAttemptService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareUserProfile', () => {
      it('Should forward to userProfileService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(userProfileService, 'compareUserProfile');
        comp.compareUserProfile(entity, entity2);
        expect(userProfileService.compareUserProfile).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('comparePincode', () => {
      it('Should forward to pincodeService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(pincodeService, 'comparePincode');
        comp.comparePincode(entity, entity2);
        expect(pincodeService.comparePincode).toHaveBeenCalledWith(entity, entity2);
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

    describe('compareOrder', () => {
      it('Should forward to orderService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(orderService, 'compareOrder');
        comp.compareOrder(entity, entity2);
        expect(orderService.compareOrder).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareShipment', () => {
      it('Should forward to shipmentService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(shipmentService, 'compareShipment');
        comp.compareShipment(entity, entity2);
        expect(shipmentService.compareShipment).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
