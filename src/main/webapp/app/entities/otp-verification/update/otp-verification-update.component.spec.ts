import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { OtpVerificationFormService } from './otp-verification-form.service';
import { OtpVerificationService } from '../service/otp-verification.service';
import { IOtpVerification } from '../otp-verification.model';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';

import { OtpVerificationUpdateComponent } from './otp-verification-update.component';

describe('OtpVerification Management Update Component', () => {
  let comp: OtpVerificationUpdateComponent;
  let fixture: ComponentFixture<OtpVerificationUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let otpVerificationFormService: OtpVerificationFormService;
  let otpVerificationService: OtpVerificationService;
  let countryService: CountryService;
  let userService: UserService;
  let userProfileService: UserProfileService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [OtpVerificationUpdateComponent],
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
      .overrideTemplate(OtpVerificationUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(OtpVerificationUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    otpVerificationFormService = TestBed.inject(OtpVerificationFormService);
    otpVerificationService = TestBed.inject(OtpVerificationService);
    countryService = TestBed.inject(CountryService);
    userService = TestBed.inject(UserService);
    userProfileService = TestBed.inject(UserProfileService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call Country query and add missing value', () => {
      const otpVerification: IOtpVerification = { id: 456 };
      const country: ICountry = { id: 22520 };
      otpVerification.country = country;

      const countryCollection: ICountry[] = [{ id: 46747 }];
      jest.spyOn(countryService, 'query').mockReturnValue(of(new HttpResponse({ body: countryCollection })));
      const additionalCountries = [country];
      const expectedCollection: ICountry[] = [...additionalCountries, ...countryCollection];
      jest.spyOn(countryService, 'addCountryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ otpVerification });
      comp.ngOnInit();

      expect(countryService.query).toHaveBeenCalled();
      expect(countryService.addCountryToCollectionIfMissing).toHaveBeenCalledWith(
        countryCollection,
        ...additionalCountries.map(expect.objectContaining)
      );
      expect(comp.countriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call User query and add missing value', () => {
      const otpVerification: IOtpVerification = { id: 456 };
      const createdBy: IUser = { id: 79931 };
      otpVerification.createdBy = createdBy;
      const modifiedBy: IUser = { id: 37980 };
      otpVerification.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 93472 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ otpVerification });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call UserProfile query and add missing value', () => {
      const otpVerification: IOtpVerification = { id: 456 };
      const user: IUserProfile = { id: 54755 };
      otpVerification.user = user;

      const userProfileCollection: IUserProfile[] = [{ id: 65443 }];
      jest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [user];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      jest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ otpVerification });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(expect.objectContaining)
      );
      expect(comp.userProfilesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const otpVerification: IOtpVerification = { id: 456 };
      const country: ICountry = { id: 27993 };
      otpVerification.country = country;
      const createdBy: IUser = { id: 85195 };
      otpVerification.createdBy = createdBy;
      const modifiedBy: IUser = { id: 36840 };
      otpVerification.modifiedBy = modifiedBy;
      const user: IUserProfile = { id: 23430 };
      otpVerification.user = user;

      activatedRoute.data = of({ otpVerification });
      comp.ngOnInit();

      expect(comp.countriesSharedCollection).toContain(country);
      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.userProfilesSharedCollection).toContain(user);
      expect(comp.otpVerification).toEqual(otpVerification);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IOtpVerification>>();
      const otpVerification = { id: 123 };
      jest.spyOn(otpVerificationFormService, 'getOtpVerification').mockReturnValue(otpVerification);
      jest.spyOn(otpVerificationService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ otpVerification });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: otpVerification }));
      saveSubject.complete();

      // THEN
      expect(otpVerificationFormService.getOtpVerification).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(otpVerificationService.update).toHaveBeenCalledWith(expect.objectContaining(otpVerification));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IOtpVerification>>();
      const otpVerification = { id: 123 };
      jest.spyOn(otpVerificationFormService, 'getOtpVerification').mockReturnValue({ id: null });
      jest.spyOn(otpVerificationService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ otpVerification: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: otpVerification }));
      saveSubject.complete();

      // THEN
      expect(otpVerificationFormService.getOtpVerification).toHaveBeenCalled();
      expect(otpVerificationService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IOtpVerification>>();
      const otpVerification = { id: 123 };
      jest.spyOn(otpVerificationService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ otpVerification });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(otpVerificationService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareCountry', () => {
      it('Should forward to countryService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(countryService, 'compareCountry');
        comp.compareCountry(entity, entity2);
        expect(countryService.compareCountry).toHaveBeenCalledWith(entity, entity2);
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
