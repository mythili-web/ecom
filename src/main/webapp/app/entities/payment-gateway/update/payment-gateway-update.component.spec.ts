import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { PaymentGatewayFormService } from './payment-gateway-form.service';
import { PaymentGatewayService } from '../service/payment-gateway.service';
import { IPaymentGateway } from '../payment-gateway.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';

import { PaymentGatewayUpdateComponent } from './payment-gateway-update.component';

describe('PaymentGateway Management Update Component', () => {
  let comp: PaymentGatewayUpdateComponent;
  let fixture: ComponentFixture<PaymentGatewayUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let paymentGatewayFormService: PaymentGatewayFormService;
  let paymentGatewayService: PaymentGatewayService;
  let userService: UserService;
  let countryService: CountryService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [PaymentGatewayUpdateComponent],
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
      .overrideTemplate(PaymentGatewayUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(PaymentGatewayUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    paymentGatewayFormService = TestBed.inject(PaymentGatewayFormService);
    paymentGatewayService = TestBed.inject(PaymentGatewayService);
    userService = TestBed.inject(UserService);
    countryService = TestBed.inject(CountryService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const paymentGateway: IPaymentGateway = { id: 456 };
      const createdBy: IUser = { id: 43678 };
      paymentGateway.createdBy = createdBy;
      const modifiedBy: IUser = { id: 59595 };
      paymentGateway.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 5711 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ paymentGateway });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Country query and add missing value', () => {
      const paymentGateway: IPaymentGateway = { id: 456 };
      const country: ICountry = { id: 43872 };
      paymentGateway.country = country;

      const countryCollection: ICountry[] = [{ id: 359 }];
      jest.spyOn(countryService, 'query').mockReturnValue(of(new HttpResponse({ body: countryCollection })));
      const additionalCountries = [country];
      const expectedCollection: ICountry[] = [...additionalCountries, ...countryCollection];
      jest.spyOn(countryService, 'addCountryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ paymentGateway });
      comp.ngOnInit();

      expect(countryService.query).toHaveBeenCalled();
      expect(countryService.addCountryToCollectionIfMissing).toHaveBeenCalledWith(
        countryCollection,
        ...additionalCountries.map(expect.objectContaining)
      );
      expect(comp.countriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const paymentGateway: IPaymentGateway = { id: 456 };
      const createdBy: IUser = { id: 18527 };
      paymentGateway.createdBy = createdBy;
      const modifiedBy: IUser = { id: 79987 };
      paymentGateway.modifiedBy = modifiedBy;
      const country: ICountry = { id: 66932 };
      paymentGateway.country = country;

      activatedRoute.data = of({ paymentGateway });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.countriesSharedCollection).toContain(country);
      expect(comp.paymentGateway).toEqual(paymentGateway);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IPaymentGateway>>();
      const paymentGateway = { id: 123 };
      jest.spyOn(paymentGatewayFormService, 'getPaymentGateway').mockReturnValue(paymentGateway);
      jest.spyOn(paymentGatewayService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ paymentGateway });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: paymentGateway }));
      saveSubject.complete();

      // THEN
      expect(paymentGatewayFormService.getPaymentGateway).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(paymentGatewayService.update).toHaveBeenCalledWith(expect.objectContaining(paymentGateway));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IPaymentGateway>>();
      const paymentGateway = { id: 123 };
      jest.spyOn(paymentGatewayFormService, 'getPaymentGateway').mockReturnValue({ id: null });
      jest.spyOn(paymentGatewayService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ paymentGateway: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: paymentGateway }));
      saveSubject.complete();

      // THEN
      expect(paymentGatewayFormService.getPaymentGateway).toHaveBeenCalled();
      expect(paymentGatewayService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IPaymentGateway>>();
      const paymentGateway = { id: 123 };
      jest.spyOn(paymentGatewayService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ paymentGateway });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(paymentGatewayService.update).toHaveBeenCalled();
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

    describe('compareCountry', () => {
      it('Should forward to countryService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(countryService, 'compareCountry');
        comp.compareCountry(entity, entity2);
        expect(countryService.compareCountry).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
