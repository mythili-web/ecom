import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { GiftCardTransactionFormService } from './gift-card-transaction-form.service';
import { GiftCardTransactionService } from '../service/gift-card-transaction.service';
import { IGiftCardTransaction } from '../gift-card-transaction.model';
import { IOrder } from 'app/entities/order/order.model';
import { OrderService } from 'app/entities/order/service/order.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IGiftCard } from 'app/entities/gift-card/gift-card.model';
import { GiftCardService } from 'app/entities/gift-card/service/gift-card.service';

import { GiftCardTransactionUpdateComponent } from './gift-card-transaction-update.component';

describe('GiftCardTransaction Management Update Component', () => {
  let comp: GiftCardTransactionUpdateComponent;
  let fixture: ComponentFixture<GiftCardTransactionUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let giftCardTransactionFormService: GiftCardTransactionFormService;
  let giftCardTransactionService: GiftCardTransactionService;
  let orderService: OrderService;
  let userProfileService: UserProfileService;
  let userService: UserService;
  let giftCardService: GiftCardService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [GiftCardTransactionUpdateComponent],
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
      .overrideTemplate(GiftCardTransactionUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(GiftCardTransactionUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    giftCardTransactionFormService = TestBed.inject(GiftCardTransactionFormService);
    giftCardTransactionService = TestBed.inject(GiftCardTransactionService);
    orderService = TestBed.inject(OrderService);
    userProfileService = TestBed.inject(UserProfileService);
    userService = TestBed.inject(UserService);
    giftCardService = TestBed.inject(GiftCardService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call Order query and add missing value', () => {
      const giftCardTransaction: IGiftCardTransaction = { id: 456 };
      const order: IOrder = { id: 9746 };
      giftCardTransaction.order = order;

      const orderCollection: IOrder[] = [{ id: 67762 }];
      jest.spyOn(orderService, 'query').mockReturnValue(of(new HttpResponse({ body: orderCollection })));
      const additionalOrders = [order];
      const expectedCollection: IOrder[] = [...additionalOrders, ...orderCollection];
      jest.spyOn(orderService, 'addOrderToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ giftCardTransaction });
      comp.ngOnInit();

      expect(orderService.query).toHaveBeenCalled();
      expect(orderService.addOrderToCollectionIfMissing).toHaveBeenCalledWith(
        orderCollection,
        ...additionalOrders.map(expect.objectContaining)
      );
      expect(comp.ordersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call UserProfile query and add missing value', () => {
      const giftCardTransaction: IGiftCardTransaction = { id: 456 };
      const user: IUserProfile = { id: 85627 };
      giftCardTransaction.user = user;

      const userProfileCollection: IUserProfile[] = [{ id: 51002 }];
      jest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [user];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      jest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ giftCardTransaction });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(expect.objectContaining)
      );
      expect(comp.userProfilesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call User query and add missing value', () => {
      const giftCardTransaction: IGiftCardTransaction = { id: 456 };
      const reversedBy: IUser = { id: 59906 };
      giftCardTransaction.reversedBy = reversedBy;

      const userCollection: IUser[] = [{ id: 10780 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [reversedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ giftCardTransaction });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call GiftCard query and add missing value', () => {
      const giftCardTransaction: IGiftCardTransaction = { id: 456 };
      const giftCard: IGiftCard = { id: 69944 };
      giftCardTransaction.giftCard = giftCard;

      const giftCardCollection: IGiftCard[] = [{ id: 79045 }];
      jest.spyOn(giftCardService, 'query').mockReturnValue(of(new HttpResponse({ body: giftCardCollection })));
      const additionalGiftCards = [giftCard];
      const expectedCollection: IGiftCard[] = [...additionalGiftCards, ...giftCardCollection];
      jest.spyOn(giftCardService, 'addGiftCardToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ giftCardTransaction });
      comp.ngOnInit();

      expect(giftCardService.query).toHaveBeenCalled();
      expect(giftCardService.addGiftCardToCollectionIfMissing).toHaveBeenCalledWith(
        giftCardCollection,
        ...additionalGiftCards.map(expect.objectContaining)
      );
      expect(comp.giftCardsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const giftCardTransaction: IGiftCardTransaction = { id: 456 };
      const order: IOrder = { id: 61538 };
      giftCardTransaction.order = order;
      const user: IUserProfile = { id: 88966 };
      giftCardTransaction.user = user;
      const reversedBy: IUser = { id: 9447 };
      giftCardTransaction.reversedBy = reversedBy;
      const giftCard: IGiftCard = { id: 65894 };
      giftCardTransaction.giftCard = giftCard;

      activatedRoute.data = of({ giftCardTransaction });
      comp.ngOnInit();

      expect(comp.ordersSharedCollection).toContain(order);
      expect(comp.userProfilesSharedCollection).toContain(user);
      expect(comp.usersSharedCollection).toContain(reversedBy);
      expect(comp.giftCardsSharedCollection).toContain(giftCard);
      expect(comp.giftCardTransaction).toEqual(giftCardTransaction);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IGiftCardTransaction>>();
      const giftCardTransaction = { id: 123 };
      jest.spyOn(giftCardTransactionFormService, 'getGiftCardTransaction').mockReturnValue(giftCardTransaction);
      jest.spyOn(giftCardTransactionService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ giftCardTransaction });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: giftCardTransaction }));
      saveSubject.complete();

      // THEN
      expect(giftCardTransactionFormService.getGiftCardTransaction).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(giftCardTransactionService.update).toHaveBeenCalledWith(expect.objectContaining(giftCardTransaction));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IGiftCardTransaction>>();
      const giftCardTransaction = { id: 123 };
      jest.spyOn(giftCardTransactionFormService, 'getGiftCardTransaction').mockReturnValue({ id: null });
      jest.spyOn(giftCardTransactionService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ giftCardTransaction: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: giftCardTransaction }));
      saveSubject.complete();

      // THEN
      expect(giftCardTransactionFormService.getGiftCardTransaction).toHaveBeenCalled();
      expect(giftCardTransactionService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IGiftCardTransaction>>();
      const giftCardTransaction = { id: 123 };
      jest.spyOn(giftCardTransactionService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ giftCardTransaction });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(giftCardTransactionService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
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

    describe('compareUser', () => {
      it('Should forward to userService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(userService, 'compareUser');
        comp.compareUser(entity, entity2);
        expect(userService.compareUser).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareGiftCard', () => {
      it('Should forward to giftCardService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(giftCardService, 'compareGiftCard');
        comp.compareGiftCard(entity, entity2);
        expect(giftCardService.compareGiftCard).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
