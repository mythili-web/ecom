import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { FAQFormService } from './faq-form.service';
import { FAQService } from '../service/faq.service';
import { IFAQ } from '../faq.model';

import { FAQUpdateComponent } from './faq-update.component';

describe('FAQ Management Update Component', () => {
  let comp: FAQUpdateComponent;
  let fixture: ComponentFixture<FAQUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let fAQFormService: FAQFormService;
  let fAQService: FAQService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [FAQUpdateComponent],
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
      .overrideTemplate(FAQUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(FAQUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    fAQFormService = TestBed.inject(FAQFormService);
    fAQService = TestBed.inject(FAQService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should update editForm', () => {
      const fAQ: IFAQ = { id: 456 };

      activatedRoute.data = of({ fAQ });
      comp.ngOnInit();

      expect(comp.fAQ).toEqual(fAQ);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IFAQ>>();
      const fAQ = { id: 123 };
      jest.spyOn(fAQFormService, 'getFAQ').mockReturnValue(fAQ);
      jest.spyOn(fAQService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ fAQ });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: fAQ }));
      saveSubject.complete();

      // THEN
      expect(fAQFormService.getFAQ).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(fAQService.update).toHaveBeenCalledWith(expect.objectContaining(fAQ));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IFAQ>>();
      const fAQ = { id: 123 };
      jest.spyOn(fAQFormService, 'getFAQ').mockReturnValue({ id: null });
      jest.spyOn(fAQService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ fAQ: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: fAQ }));
      saveSubject.complete();

      // THEN
      expect(fAQFormService.getFAQ).toHaveBeenCalled();
      expect(fAQService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IFAQ>>();
      const fAQ = { id: 123 };
      jest.spyOn(fAQService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ fAQ });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(fAQService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
