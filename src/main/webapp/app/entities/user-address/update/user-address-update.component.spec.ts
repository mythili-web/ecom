import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { UserAddressFormService } from './user-address-form.service';
import { UserAddressService } from '../service/user-address.service';
import { IUserAddress } from '../user-address.model';
import { ICity } from 'app/entities/city/city.model';
import { CityService } from 'app/entities/city/service/city.service';
import { IState } from 'app/entities/state/state.model';
import { StateService } from 'app/entities/state/service/state.service';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';
import { IPincode } from 'app/entities/pincode/pincode.model';
import { PincodeService } from 'app/entities/pincode/service/pincode.service';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';

import { UserAddressUpdateComponent } from './user-address-update.component';

describe('UserAddress Management Update Component', () => {
  let comp: UserAddressUpdateComponent;
  let fixture: ComponentFixture<UserAddressUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let userAddressFormService: UserAddressFormService;
  let userAddressService: UserAddressService;
  let cityService: CityService;
  let stateService: StateService;
  let countryService: CountryService;
  let pincodeService: PincodeService;
  let userService: UserService;
  let userProfileService: UserProfileService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [UserAddressUpdateComponent],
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
      .overrideTemplate(UserAddressUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(UserAddressUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    userAddressFormService = TestBed.inject(UserAddressFormService);
    userAddressService = TestBed.inject(UserAddressService);
    cityService = TestBed.inject(CityService);
    stateService = TestBed.inject(StateService);
    countryService = TestBed.inject(CountryService);
    pincodeService = TestBed.inject(PincodeService);
    userService = TestBed.inject(UserService);
    userProfileService = TestBed.inject(UserProfileService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call City query and add missing value', () => {
      const userAddress: IUserAddress = { id: 456 };
      const city: ICity = { id: 32536 };
      userAddress.city = city;

      const cityCollection: ICity[] = [{ id: 67374 }];
      jest.spyOn(cityService, 'query').mockReturnValue(of(new HttpResponse({ body: cityCollection })));
      const additionalCities = [city];
      const expectedCollection: ICity[] = [...additionalCities, ...cityCollection];
      jest.spyOn(cityService, 'addCityToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ userAddress });
      comp.ngOnInit();

      expect(cityService.query).toHaveBeenCalled();
      expect(cityService.addCityToCollectionIfMissing).toHaveBeenCalledWith(
        cityCollection,
        ...additionalCities.map(expect.objectContaining)
      );
      expect(comp.citiesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call State query and add missing value', () => {
      const userAddress: IUserAddress = { id: 456 };
      const state: IState = { id: 13803 };
      userAddress.state = state;

      const stateCollection: IState[] = [{ id: 68708 }];
      jest.spyOn(stateService, 'query').mockReturnValue(of(new HttpResponse({ body: stateCollection })));
      const additionalStates = [state];
      const expectedCollection: IState[] = [...additionalStates, ...stateCollection];
      jest.spyOn(stateService, 'addStateToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ userAddress });
      comp.ngOnInit();

      expect(stateService.query).toHaveBeenCalled();
      expect(stateService.addStateToCollectionIfMissing).toHaveBeenCalledWith(
        stateCollection,
        ...additionalStates.map(expect.objectContaining)
      );
      expect(comp.statesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Country query and add missing value', () => {
      const userAddress: IUserAddress = { id: 456 };
      const country: ICountry = { id: 74965 };
      userAddress.country = country;

      const countryCollection: ICountry[] = [{ id: 1291 }];
      jest.spyOn(countryService, 'query').mockReturnValue(of(new HttpResponse({ body: countryCollection })));
      const additionalCountries = [country];
      const expectedCollection: ICountry[] = [...additionalCountries, ...countryCollection];
      jest.spyOn(countryService, 'addCountryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ userAddress });
      comp.ngOnInit();

      expect(countryService.query).toHaveBeenCalled();
      expect(countryService.addCountryToCollectionIfMissing).toHaveBeenCalledWith(
        countryCollection,
        ...additionalCountries.map(expect.objectContaining)
      );
      expect(comp.countriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Pincode query and add missing value', () => {
      const userAddress: IUserAddress = { id: 456 };
      const pincode: IPincode = { id: 93971 };
      userAddress.pincode = pincode;

      const pincodeCollection: IPincode[] = [{ id: 31274 }];
      jest.spyOn(pincodeService, 'query').mockReturnValue(of(new HttpResponse({ body: pincodeCollection })));
      const additionalPincodes = [pincode];
      const expectedCollection: IPincode[] = [...additionalPincodes, ...pincodeCollection];
      jest.spyOn(pincodeService, 'addPincodeToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ userAddress });
      comp.ngOnInit();

      expect(pincodeService.query).toHaveBeenCalled();
      expect(pincodeService.addPincodeToCollectionIfMissing).toHaveBeenCalledWith(
        pincodeCollection,
        ...additionalPincodes.map(expect.objectContaining)
      );
      expect(comp.pincodesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call User query and add missing value', () => {
      const userAddress: IUserAddress = { id: 456 };
      const createdBy: IUser = { id: 21203 };
      userAddress.createdBy = createdBy;
      const modifiedBy: IUser = { id: 28532 };
      userAddress.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 78251 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ userAddress });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call UserProfile query and add missing value', () => {
      const userAddress: IUserAddress = { id: 456 };
      const user: IUserProfile = { id: 86606 };
      userAddress.user = user;

      const userProfileCollection: IUserProfile[] = [{ id: 82755 }];
      jest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [user];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      jest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ userAddress });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(expect.objectContaining)
      );
      expect(comp.userProfilesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const userAddress: IUserAddress = { id: 456 };
      const city: ICity = { id: 69687 };
      userAddress.city = city;
      const state: IState = { id: 54456 };
      userAddress.state = state;
      const country: ICountry = { id: 21880 };
      userAddress.country = country;
      const pincode: IPincode = { id: 61520 };
      userAddress.pincode = pincode;
      const createdBy: IUser = { id: 70392 };
      userAddress.createdBy = createdBy;
      const modifiedBy: IUser = { id: 46907 };
      userAddress.modifiedBy = modifiedBy;
      const user: IUserProfile = { id: 12030 };
      userAddress.user = user;

      activatedRoute.data = of({ userAddress });
      comp.ngOnInit();

      expect(comp.citiesSharedCollection).toContain(city);
      expect(comp.statesSharedCollection).toContain(state);
      expect(comp.countriesSharedCollection).toContain(country);
      expect(comp.pincodesSharedCollection).toContain(pincode);
      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.userProfilesSharedCollection).toContain(user);
      expect(comp.userAddress).toEqual(userAddress);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IUserAddress>>();
      const userAddress = { id: 123 };
      jest.spyOn(userAddressFormService, 'getUserAddress').mockReturnValue(userAddress);
      jest.spyOn(userAddressService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ userAddress });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: userAddress }));
      saveSubject.complete();

      // THEN
      expect(userAddressFormService.getUserAddress).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(userAddressService.update).toHaveBeenCalledWith(expect.objectContaining(userAddress));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IUserAddress>>();
      const userAddress = { id: 123 };
      jest.spyOn(userAddressFormService, 'getUserAddress').mockReturnValue({ id: null });
      jest.spyOn(userAddressService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ userAddress: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: userAddress }));
      saveSubject.complete();

      // THEN
      expect(userAddressFormService.getUserAddress).toHaveBeenCalled();
      expect(userAddressService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IUserAddress>>();
      const userAddress = { id: 123 };
      jest.spyOn(userAddressService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ userAddress });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(userAddressService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareCity', () => {
      it('Should forward to cityService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(cityService, 'compareCity');
        comp.compareCity(entity, entity2);
        expect(cityService.compareCity).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareState', () => {
      it('Should forward to stateService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(stateService, 'compareState');
        comp.compareState(entity, entity2);
        expect(stateService.compareState).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareCountry', () => {
      it('Should forward to countryService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(countryService, 'compareCountry');
        comp.compareCountry(entity, entity2);
        expect(countryService.compareCountry).toHaveBeenCalledWith(entity, entity2);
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
