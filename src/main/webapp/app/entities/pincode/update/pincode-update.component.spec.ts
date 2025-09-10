import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { PincodeFormService } from './pincode-form.service';
import { PincodeService } from '../service/pincode.service';
import { IPincode } from '../pincode.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { ICity } from 'app/entities/city/city.model';
import { CityService } from 'app/entities/city/service/city.service';

import { PincodeUpdateComponent } from './pincode-update.component';

describe('Pincode Management Update Component', () => {
  let comp: PincodeUpdateComponent;
  let fixture: ComponentFixture<PincodeUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let pincodeFormService: PincodeFormService;
  let pincodeService: PincodeService;
  let userService: UserService;
  let cityService: CityService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [PincodeUpdateComponent],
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
      .overrideTemplate(PincodeUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(PincodeUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    pincodeFormService = TestBed.inject(PincodeFormService);
    pincodeService = TestBed.inject(PincodeService);
    userService = TestBed.inject(UserService);
    cityService = TestBed.inject(CityService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const pincode: IPincode = { id: 456 };
      const createdBy: IUser = { id: 21115 };
      pincode.createdBy = createdBy;
      const modifiedBy: IUser = { id: 45107 };
      pincode.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 49308 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ pincode });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call City query and add missing value', () => {
      const pincode: IPincode = { id: 456 };
      const city: ICity = { id: 83421 };
      pincode.city = city;

      const cityCollection: ICity[] = [{ id: 23039 }];
      jest.spyOn(cityService, 'query').mockReturnValue(of(new HttpResponse({ body: cityCollection })));
      const additionalCities = [city];
      const expectedCollection: ICity[] = [...additionalCities, ...cityCollection];
      jest.spyOn(cityService, 'addCityToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ pincode });
      comp.ngOnInit();

      expect(cityService.query).toHaveBeenCalled();
      expect(cityService.addCityToCollectionIfMissing).toHaveBeenCalledWith(
        cityCollection,
        ...additionalCities.map(expect.objectContaining)
      );
      expect(comp.citiesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const pincode: IPincode = { id: 456 };
      const createdBy: IUser = { id: 76562 };
      pincode.createdBy = createdBy;
      const modifiedBy: IUser = { id: 12146 };
      pincode.modifiedBy = modifiedBy;
      const city: ICity = { id: 40040 };
      pincode.city = city;

      activatedRoute.data = of({ pincode });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.citiesSharedCollection).toContain(city);
      expect(comp.pincode).toEqual(pincode);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IPincode>>();
      const pincode = { id: 123 };
      jest.spyOn(pincodeFormService, 'getPincode').mockReturnValue(pincode);
      jest.spyOn(pincodeService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ pincode });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: pincode }));
      saveSubject.complete();

      // THEN
      expect(pincodeFormService.getPincode).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(pincodeService.update).toHaveBeenCalledWith(expect.objectContaining(pincode));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IPincode>>();
      const pincode = { id: 123 };
      jest.spyOn(pincodeFormService, 'getPincode').mockReturnValue({ id: null });
      jest.spyOn(pincodeService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ pincode: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: pincode }));
      saveSubject.complete();

      // THEN
      expect(pincodeFormService.getPincode).toHaveBeenCalled();
      expect(pincodeService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IPincode>>();
      const pincode = { id: 123 };
      jest.spyOn(pincodeService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ pincode });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(pincodeService.update).toHaveBeenCalled();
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

    describe('compareCity', () => {
      it('Should forward to cityService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(cityService, 'compareCity');
        comp.compareCity(entity, entity2);
        expect(cityService.compareCity).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
