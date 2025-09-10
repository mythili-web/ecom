import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { SecurityLevelFormService } from './security-level-form.service';
import { SecurityLevelService } from '../service/security-level.service';
import { ISecurityLevel } from '../security-level.model';

import { SecurityLevelUpdateComponent } from './security-level-update.component';

describe('SecurityLevel Management Update Component', () => {
  let comp: SecurityLevelUpdateComponent;
  let fixture: ComponentFixture<SecurityLevelUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let securityLevelFormService: SecurityLevelFormService;
  let securityLevelService: SecurityLevelService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [SecurityLevelUpdateComponent],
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
      .overrideTemplate(SecurityLevelUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(SecurityLevelUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    securityLevelFormService = TestBed.inject(SecurityLevelFormService);
    securityLevelService = TestBed.inject(SecurityLevelService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should update editForm', () => {
      const securityLevel: ISecurityLevel = { id: 456 };

      activatedRoute.data = of({ securityLevel });
      comp.ngOnInit();

      expect(comp.securityLevel).toEqual(securityLevel);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISecurityLevel>>();
      const securityLevel = { id: 123 };
      jest.spyOn(securityLevelFormService, 'getSecurityLevel').mockReturnValue(securityLevel);
      jest.spyOn(securityLevelService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ securityLevel });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: securityLevel }));
      saveSubject.complete();

      // THEN
      expect(securityLevelFormService.getSecurityLevel).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(securityLevelService.update).toHaveBeenCalledWith(expect.objectContaining(securityLevel));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISecurityLevel>>();
      const securityLevel = { id: 123 };
      jest.spyOn(securityLevelFormService, 'getSecurityLevel').mockReturnValue({ id: null });
      jest.spyOn(securityLevelService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ securityLevel: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: securityLevel }));
      saveSubject.complete();

      // THEN
      expect(securityLevelFormService.getSecurityLevel).toHaveBeenCalled();
      expect(securityLevelService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISecurityLevel>>();
      const securityLevel = { id: 123 };
      jest.spyOn(securityLevelService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ securityLevel });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(securityLevelService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
