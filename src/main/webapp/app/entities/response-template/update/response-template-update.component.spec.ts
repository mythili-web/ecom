import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { ResponseTemplateFormService } from './response-template-form.service';
import { ResponseTemplateService } from '../service/response-template.service';
import { IResponseTemplate } from '../response-template.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';

import { ResponseTemplateUpdateComponent } from './response-template-update.component';

describe('ResponseTemplate Management Update Component', () => {
  let comp: ResponseTemplateUpdateComponent;
  let fixture: ComponentFixture<ResponseTemplateUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let responseTemplateFormService: ResponseTemplateFormService;
  let responseTemplateService: ResponseTemplateService;
  let userService: UserService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [ResponseTemplateUpdateComponent],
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
      .overrideTemplate(ResponseTemplateUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ResponseTemplateUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    responseTemplateFormService = TestBed.inject(ResponseTemplateFormService);
    responseTemplateService = TestBed.inject(ResponseTemplateService);
    userService = TestBed.inject(UserService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const responseTemplate: IResponseTemplate = { id: 456 };
      const createdBy: IUser = { id: 24130 };
      responseTemplate.createdBy = createdBy;
      const modifiedBy: IUser = { id: 16444 };
      responseTemplate.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 29018 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ responseTemplate });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const responseTemplate: IResponseTemplate = { id: 456 };
      const createdBy: IUser = { id: 31378 };
      responseTemplate.createdBy = createdBy;
      const modifiedBy: IUser = { id: 21812 };
      responseTemplate.modifiedBy = modifiedBy;

      activatedRoute.data = of({ responseTemplate });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.responseTemplate).toEqual(responseTemplate);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IResponseTemplate>>();
      const responseTemplate = { id: 123 };
      jest.spyOn(responseTemplateFormService, 'getResponseTemplate').mockReturnValue(responseTemplate);
      jest.spyOn(responseTemplateService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ responseTemplate });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: responseTemplate }));
      saveSubject.complete();

      // THEN
      expect(responseTemplateFormService.getResponseTemplate).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(responseTemplateService.update).toHaveBeenCalledWith(expect.objectContaining(responseTemplate));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IResponseTemplate>>();
      const responseTemplate = { id: 123 };
      jest.spyOn(responseTemplateFormService, 'getResponseTemplate').mockReturnValue({ id: null });
      jest.spyOn(responseTemplateService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ responseTemplate: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: responseTemplate }));
      saveSubject.complete();

      // THEN
      expect(responseTemplateFormService.getResponseTemplate).toHaveBeenCalled();
      expect(responseTemplateService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IResponseTemplate>>();
      const responseTemplate = { id: 123 };
      jest.spyOn(responseTemplateService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ responseTemplate });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(responseTemplateService.update).toHaveBeenCalled();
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
  });
});
