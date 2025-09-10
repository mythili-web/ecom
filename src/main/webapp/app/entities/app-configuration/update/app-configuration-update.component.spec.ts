import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { AppConfigurationFormService } from './app-configuration-form.service';
import { AppConfigurationService } from '../service/app-configuration.service';
import { IAppConfiguration } from '../app-configuration.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';

import { AppConfigurationUpdateComponent } from './app-configuration-update.component';

describe('AppConfiguration Management Update Component', () => {
  let comp: AppConfigurationUpdateComponent;
  let fixture: ComponentFixture<AppConfigurationUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let appConfigurationFormService: AppConfigurationFormService;
  let appConfigurationService: AppConfigurationService;
  let userService: UserService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [AppConfigurationUpdateComponent],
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
      .overrideTemplate(AppConfigurationUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(AppConfigurationUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    appConfigurationFormService = TestBed.inject(AppConfigurationFormService);
    appConfigurationService = TestBed.inject(AppConfigurationService);
    userService = TestBed.inject(UserService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const appConfiguration: IAppConfiguration = { id: 456 };
      const createdBy: IUser = { id: 81654 };
      appConfiguration.createdBy = createdBy;
      const modifiedBy: IUser = { id: 608 };
      appConfiguration.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 86216 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ appConfiguration });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const appConfiguration: IAppConfiguration = { id: 456 };
      const createdBy: IUser = { id: 6439 };
      appConfiguration.createdBy = createdBy;
      const modifiedBy: IUser = { id: 45708 };
      appConfiguration.modifiedBy = modifiedBy;

      activatedRoute.data = of({ appConfiguration });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.appConfiguration).toEqual(appConfiguration);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAppConfiguration>>();
      const appConfiguration = { id: 123 };
      jest.spyOn(appConfigurationFormService, 'getAppConfiguration').mockReturnValue(appConfiguration);
      jest.spyOn(appConfigurationService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ appConfiguration });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: appConfiguration }));
      saveSubject.complete();

      // THEN
      expect(appConfigurationFormService.getAppConfiguration).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(appConfigurationService.update).toHaveBeenCalledWith(expect.objectContaining(appConfiguration));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAppConfiguration>>();
      const appConfiguration = { id: 123 };
      jest.spyOn(appConfigurationFormService, 'getAppConfiguration').mockReturnValue({ id: null });
      jest.spyOn(appConfigurationService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ appConfiguration: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: appConfiguration }));
      saveSubject.complete();

      // THEN
      expect(appConfigurationFormService.getAppConfiguration).toHaveBeenCalled();
      expect(appConfigurationService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAppConfiguration>>();
      const appConfiguration = { id: 123 };
      jest.spyOn(appConfigurationService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ appConfiguration });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(appConfigurationService.update).toHaveBeenCalled();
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
