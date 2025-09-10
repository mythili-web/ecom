import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { CouponUsageFormService } from './coupon-usage-form.service';
import { CouponUsageService } from '../service/coupon-usage.service';
import { ICouponUsage } from '../coupon-usage.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { IOrder } from 'app/entities/order/order.model';
import { OrderService } from 'app/entities/order/service/order.service';
import { ICoupon } from 'app/entities/coupon/coupon.model';
import { CouponService } from 'app/entities/coupon/service/coupon.service';

import { CouponUsageUpdateComponent } from './coupon-usage-update.component';

describe('CouponUsage Management Update Component', () => {
  let comp: CouponUsageUpdateComponent;
  let fixture: ComponentFixture<CouponUsageUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let couponUsageFormService: CouponUsageFormService;
  let couponUsageService: CouponUsageService;
  let userProfileService: UserProfileService;
  let orderService: OrderService;
  let couponService: CouponService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [CouponUsageUpdateComponent],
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
      .overrideTemplate(CouponUsageUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(CouponUsageUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    couponUsageFormService = TestBed.inject(CouponUsageFormService);
    couponUsageService = TestBed.inject(CouponUsageService);
    userProfileService = TestBed.inject(UserProfileService);
    orderService = TestBed.inject(OrderService);
    couponService = TestBed.inject(CouponService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call UserProfile query and add missing value', () => {
      const couponUsage: ICouponUsage = { id: 456 };
      const user: IUserProfile = { id: 261 };
      couponUsage.user = user;

      const userProfileCollection: IUserProfile[] = [{ id: 79276 }];
      jest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [user];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      jest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ couponUsage });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(expect.objectContaining)
      );
      expect(comp.userProfilesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Order query and add missing value', () => {
      const couponUsage: ICouponUsage = { id: 456 };
      const order: IOrder = { id: 80619 };
      couponUsage.order = order;

      const orderCollection: IOrder[] = [{ id: 80880 }];
      jest.spyOn(orderService, 'query').mockReturnValue(of(new HttpResponse({ body: orderCollection })));
      const additionalOrders = [order];
      const expectedCollection: IOrder[] = [...additionalOrders, ...orderCollection];
      jest.spyOn(orderService, 'addOrderToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ couponUsage });
      comp.ngOnInit();

      expect(orderService.query).toHaveBeenCalled();
      expect(orderService.addOrderToCollectionIfMissing).toHaveBeenCalledWith(
        orderCollection,
        ...additionalOrders.map(expect.objectContaining)
      );
      expect(comp.ordersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Coupon query and add missing value', () => {
      const couponUsage: ICouponUsage = { id: 456 };
      const coupon: ICoupon = { id: 94075 };
      couponUsage.coupon = coupon;

      const couponCollection: ICoupon[] = [{ id: 41270 }];
      jest.spyOn(couponService, 'query').mockReturnValue(of(new HttpResponse({ body: couponCollection })));
      const additionalCoupons = [coupon];
      const expectedCollection: ICoupon[] = [...additionalCoupons, ...couponCollection];
      jest.spyOn(couponService, 'addCouponToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ couponUsage });
      comp.ngOnInit();

      expect(couponService.query).toHaveBeenCalled();
      expect(couponService.addCouponToCollectionIfMissing).toHaveBeenCalledWith(
        couponCollection,
        ...additionalCoupons.map(expect.objectContaining)
      );
      expect(comp.couponsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const couponUsage: ICouponUsage = { id: 456 };
      const user: IUserProfile = { id: 12310 };
      couponUsage.user = user;
      const order: IOrder = { id: 90237 };
      couponUsage.order = order;
      const coupon: ICoupon = { id: 74790 };
      couponUsage.coupon = coupon;

      activatedRoute.data = of({ couponUsage });
      comp.ngOnInit();

      expect(comp.userProfilesSharedCollection).toContain(user);
      expect(comp.ordersSharedCollection).toContain(order);
      expect(comp.couponsSharedCollection).toContain(coupon);
      expect(comp.couponUsage).toEqual(couponUsage);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICouponUsage>>();
      const couponUsage = { id: 123 };
      jest.spyOn(couponUsageFormService, 'getCouponUsage').mockReturnValue(couponUsage);
      jest.spyOn(couponUsageService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ couponUsage });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: couponUsage }));
      saveSubject.complete();

      // THEN
      expect(couponUsageFormService.getCouponUsage).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(couponUsageService.update).toHaveBeenCalledWith(expect.objectContaining(couponUsage));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICouponUsage>>();
      const couponUsage = { id: 123 };
      jest.spyOn(couponUsageFormService, 'getCouponUsage').mockReturnValue({ id: null });
      jest.spyOn(couponUsageService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ couponUsage: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: couponUsage }));
      saveSubject.complete();

      // THEN
      expect(couponUsageFormService.getCouponUsage).toHaveBeenCalled();
      expect(couponUsageService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICouponUsage>>();
      const couponUsage = { id: 123 };
      jest.spyOn(couponUsageService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ couponUsage });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(couponUsageService.update).toHaveBeenCalled();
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

    describe('compareOrder', () => {
      it('Should forward to orderService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(orderService, 'compareOrder');
        comp.compareOrder(entity, entity2);
        expect(orderService.compareOrder).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareCoupon', () => {
      it('Should forward to couponService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(couponService, 'compareCoupon');
        comp.compareCoupon(entity, entity2);
        expect(couponService.compareCoupon).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
