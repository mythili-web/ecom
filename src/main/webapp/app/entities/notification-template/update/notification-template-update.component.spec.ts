import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { NotificationTemplateFormService } from './notification-template-form.service';
import { NotificationTemplateService } from '../service/notification-template.service';
import { INotificationTemplate } from '../notification-template.model';

import { NotificationTemplateUpdateComponent } from './notification-template-update.component';

describe('NotificationTemplate Management Update Component', () => {
  let comp: NotificationTemplateUpdateComponent;
  let fixture: ComponentFixture<NotificationTemplateUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let notificationTemplateFormService: NotificationTemplateFormService;
  let notificationTemplateService: NotificationTemplateService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [NotificationTemplateUpdateComponent],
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
      .overrideTemplate(NotificationTemplateUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(NotificationTemplateUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    notificationTemplateFormService = TestBed.inject(NotificationTemplateFormService);
    notificationTemplateService = TestBed.inject(NotificationTemplateService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should update editForm', () => {
      const notificationTemplate: INotificationTemplate = { id: 456 };

      activatedRoute.data = of({ notificationTemplate });
      comp.ngOnInit();

      expect(comp.notificationTemplate).toEqual(notificationTemplate);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<INotificationTemplate>>();
      const notificationTemplate = { id: 123 };
      jest.spyOn(notificationTemplateFormService, 'getNotificationTemplate').mockReturnValue(notificationTemplate);
      jest.spyOn(notificationTemplateService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ notificationTemplate });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: notificationTemplate }));
      saveSubject.complete();

      // THEN
      expect(notificationTemplateFormService.getNotificationTemplate).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(notificationTemplateService.update).toHaveBeenCalledWith(expect.objectContaining(notificationTemplate));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<INotificationTemplate>>();
      const notificationTemplate = { id: 123 };
      jest.spyOn(notificationTemplateFormService, 'getNotificationTemplate').mockReturnValue({ id: null });
      jest.spyOn(notificationTemplateService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ notificationTemplate: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: notificationTemplate }));
      saveSubject.complete();

      // THEN
      expect(notificationTemplateFormService.getNotificationTemplate).toHaveBeenCalled();
      expect(notificationTemplateService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<INotificationTemplate>>();
      const notificationTemplate = { id: 123 };
      jest.spyOn(notificationTemplateService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ notificationTemplate });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(notificationTemplateService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
