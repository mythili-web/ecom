import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { AuthenticationLogFormService } from './authentication-log-form.service';
import { AuthenticationLogService } from '../service/authentication-log.service';
import { IAuthenticationLog } from '../authentication-log.model';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';

import { AuthenticationLogUpdateComponent } from './authentication-log-update.component';

describe('AuthenticationLog Management Update Component', () => {
  let comp: AuthenticationLogUpdateComponent;
  let fixture: ComponentFixture<AuthenticationLogUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let authenticationLogFormService: AuthenticationLogFormService;
  let authenticationLogService: AuthenticationLogService;
  let countryService: CountryService;
  let userService: UserService;
  let userProfileService: UserProfileService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [AuthenticationLogUpdateComponent],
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
      .overrideTemplate(AuthenticationLogUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(AuthenticationLogUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    authenticationLogFormService = TestBed.inject(AuthenticationLogFormService);
    authenticationLogService = TestBed.inject(AuthenticationLogService);
    countryService = TestBed.inject(CountryService);
    userService = TestBed.inject(UserService);
    userProfileService = TestBed.inject(UserProfileService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call Country query and add missing value', () => {
      const authenticationLog: IAuthenticationLog = { id: 456 };
      const country: ICountry = { id: 90980 };
      authenticationLog.country = country;

      const countryCollection: ICountry[] = [{ id: 78741 }];
      jest.spyOn(countryService, 'query').mockReturnValue(of(new HttpResponse({ body: countryCollection })));
      const additionalCountries = [country];
      const expectedCollection: ICountry[] = [...additionalCountries, ...countryCollection];
      jest.spyOn(countryService, 'addCountryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ authenticationLog });
      comp.ngOnInit();

      expect(countryService.query).toHaveBeenCalled();
      expect(countryService.addCountryToCollectionIfMissing).toHaveBeenCalledWith(
        countryCollection,
        ...additionalCountries.map(expect.objectContaining)
      );
      expect(comp.countriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call User query and add missing value', () => {
      const authenticationLog: IAuthenticationLog = { id: 456 };
      const createdBy: IUser = { id: 92908 };
      authenticationLog.createdBy = createdBy;
      const modifiedBy: IUser = { id: 96413 };
      authenticationLog.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 16139 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ authenticationLog });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call UserProfile query and add missing value', () => {
      const authenticationLog: IAuthenticationLog = { id: 456 };
      const user: IUserProfile = { id: 14894 };
      authenticationLog.user = user;

      const userProfileCollection: IUserProfile[] = [{ id: 69987 }];
      jest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [user];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      jest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ authenticationLog });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(expect.objectContaining)
      );
      expect(comp.userProfilesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const authenticationLog: IAuthenticationLog = { id: 456 };
      const country: ICountry = { id: 3995 };
      authenticationLog.country = country;
      const createdBy: IUser = { id: 4371 };
      authenticationLog.createdBy = createdBy;
      const modifiedBy: IUser = { id: 52070 };
      authenticationLog.modifiedBy = modifiedBy;
      const user: IUserProfile = { id: 40015 };
      authenticationLog.user = user;

      activatedRoute.data = of({ authenticationLog });
      comp.ngOnInit();

      expect(comp.countriesSharedCollection).toContain(country);
      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.userProfilesSharedCollection).toContain(user);
      expect(comp.authenticationLog).toEqual(authenticationLog);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAuthenticationLog>>();
      const authenticationLog = { id: 123 };
      jest.spyOn(authenticationLogFormService, 'getAuthenticationLog').mockReturnValue(authenticationLog);
      jest.spyOn(authenticationLogService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ authenticationLog });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: authenticationLog }));
      saveSubject.complete();

      // THEN
      expect(authenticationLogFormService.getAuthenticationLog).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(authenticationLogService.update).toHaveBeenCalledWith(expect.objectContaining(authenticationLog));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAuthenticationLog>>();
      const authenticationLog = { id: 123 };
      jest.spyOn(authenticationLogFormService, 'getAuthenticationLog').mockReturnValue({ id: null });
      jest.spyOn(authenticationLogService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ authenticationLog: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: authenticationLog }));
      saveSubject.complete();

      // THEN
      expect(authenticationLogFormService.getAuthenticationLog).toHaveBeenCalled();
      expect(authenticationLogService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAuthenticationLog>>();
      const authenticationLog = { id: 123 };
      jest.spyOn(authenticationLogService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ authenticationLog });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(authenticationLogService.update).toHaveBeenCalled();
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
