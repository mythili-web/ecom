import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { GiftCardFormService } from './gift-card-form.service';
import { GiftCardService } from '../service/gift-card.service';
import { IGiftCard } from '../gift-card.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';

import { GiftCardUpdateComponent } from './gift-card-update.component';

describe('GiftCard Management Update Component', () => {
  let comp: GiftCardUpdateComponent;
  let fixture: ComponentFixture<GiftCardUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let giftCardFormService: GiftCardFormService;
  let giftCardService: GiftCardService;
  let userProfileService: UserProfileService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [GiftCardUpdateComponent],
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
      .overrideTemplate(GiftCardUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(GiftCardUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    giftCardFormService = TestBed.inject(GiftCardFormService);
    giftCardService = TestBed.inject(GiftCardService);
    userProfileService = TestBed.inject(UserProfileService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call UserProfile query and add missing value', () => {
      const giftCard: IGiftCard = { id: 456 };
      const purchaser: IUserProfile = { id: 71317 };
      giftCard.purchaser = purchaser;

      const userProfileCollection: IUserProfile[] = [{ id: 41541 }];
      jest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [purchaser];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      jest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ giftCard });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(expect.objectContaining)
      );
      expect(comp.userProfilesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const giftCard: IGiftCard = { id: 456 };
      const purchaser: IUserProfile = { id: 82393 };
      giftCard.purchaser = purchaser;

      activatedRoute.data = of({ giftCard });
      comp.ngOnInit();

      expect(comp.userProfilesSharedCollection).toContain(purchaser);
      expect(comp.giftCard).toEqual(giftCard);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IGiftCard>>();
      const giftCard = { id: 123 };
      jest.spyOn(giftCardFormService, 'getGiftCard').mockReturnValue(giftCard);
      jest.spyOn(giftCardService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ giftCard });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: giftCard }));
      saveSubject.complete();

      // THEN
      expect(giftCardFormService.getGiftCard).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(giftCardService.update).toHaveBeenCalledWith(expect.objectContaining(giftCard));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IGiftCard>>();
      const giftCard = { id: 123 };
      jest.spyOn(giftCardFormService, 'getGiftCard').mockReturnValue({ id: null });
      jest.spyOn(giftCardService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ giftCard: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: giftCard }));
      saveSubject.complete();

      // THEN
      expect(giftCardFormService.getGiftCard).toHaveBeenCalled();
      expect(giftCardService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IGiftCard>>();
      const giftCard = { id: 123 };
      jest.spyOn(giftCardService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ giftCard });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(giftCardService.update).toHaveBeenCalled();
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
  });
});
