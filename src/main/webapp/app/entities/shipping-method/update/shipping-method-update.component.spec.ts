import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { ShippingMethodFormService } from './shipping-method-form.service';
import { ShippingMethodService } from '../service/shipping-method.service';
import { IShippingMethod } from '../shipping-method.model';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';

import { ShippingMethodUpdateComponent } from './shipping-method-update.component';

describe('ShippingMethod Management Update Component', () => {
  let comp: ShippingMethodUpdateComponent;
  let fixture: ComponentFixture<ShippingMethodUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let shippingMethodFormService: ShippingMethodFormService;
  let shippingMethodService: ShippingMethodService;
  let countryService: CountryService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [ShippingMethodUpdateComponent],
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
      .overrideTemplate(ShippingMethodUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ShippingMethodUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    shippingMethodFormService = TestBed.inject(ShippingMethodFormService);
    shippingMethodService = TestBed.inject(ShippingMethodService);
    countryService = TestBed.inject(CountryService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call Country query and add missing value', () => {
      const shippingMethod: IShippingMethod = { id: 456 };
      const country: ICountry = { id: 19576 };
      shippingMethod.country = country;

      const countryCollection: ICountry[] = [{ id: 56991 }];
      jest.spyOn(countryService, 'query').mockReturnValue(of(new HttpResponse({ body: countryCollection })));
      const additionalCountries = [country];
      const expectedCollection: ICountry[] = [...additionalCountries, ...countryCollection];
      jest.spyOn(countryService, 'addCountryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ shippingMethod });
      comp.ngOnInit();

      expect(countryService.query).toHaveBeenCalled();
      expect(countryService.addCountryToCollectionIfMissing).toHaveBeenCalledWith(
        countryCollection,
        ...additionalCountries.map(expect.objectContaining)
      );
      expect(comp.countriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const shippingMethod: IShippingMethod = { id: 456 };
      const country: ICountry = { id: 12811 };
      shippingMethod.country = country;

      activatedRoute.data = of({ shippingMethod });
      comp.ngOnInit();

      expect(comp.countriesSharedCollection).toContain(country);
      expect(comp.shippingMethod).toEqual(shippingMethod);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IShippingMethod>>();
      const shippingMethod = { id: 123 };
      jest.spyOn(shippingMethodFormService, 'getShippingMethod').mockReturnValue(shippingMethod);
      jest.spyOn(shippingMethodService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ shippingMethod });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: shippingMethod }));
      saveSubject.complete();

      // THEN
      expect(shippingMethodFormService.getShippingMethod).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(shippingMethodService.update).toHaveBeenCalledWith(expect.objectContaining(shippingMethod));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IShippingMethod>>();
      const shippingMethod = { id: 123 };
      jest.spyOn(shippingMethodFormService, 'getShippingMethod').mockReturnValue({ id: null });
      jest.spyOn(shippingMethodService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ shippingMethod: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: shippingMethod }));
      saveSubject.complete();

      // THEN
      expect(shippingMethodFormService.getShippingMethod).toHaveBeenCalled();
      expect(shippingMethodService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IShippingMethod>>();
      const shippingMethod = { id: 123 };
      jest.spyOn(shippingMethodService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ shippingMethod });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(shippingMethodService.update).toHaveBeenCalled();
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
  });
});
