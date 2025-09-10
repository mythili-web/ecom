import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { KnowledgeBaseFormService } from './knowledge-base-form.service';
import { KnowledgeBaseService } from '../service/knowledge-base.service';
import { IKnowledgeBase } from '../knowledge-base.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';

import { KnowledgeBaseUpdateComponent } from './knowledge-base-update.component';

describe('KnowledgeBase Management Update Component', () => {
  let comp: KnowledgeBaseUpdateComponent;
  let fixture: ComponentFixture<KnowledgeBaseUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let knowledgeBaseFormService: KnowledgeBaseFormService;
  let knowledgeBaseService: KnowledgeBaseService;
  let userService: UserService;
  let userProfileService: UserProfileService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [KnowledgeBaseUpdateComponent],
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
      .overrideTemplate(KnowledgeBaseUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(KnowledgeBaseUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    knowledgeBaseFormService = TestBed.inject(KnowledgeBaseFormService);
    knowledgeBaseService = TestBed.inject(KnowledgeBaseService);
    userService = TestBed.inject(UserService);
    userProfileService = TestBed.inject(UserProfileService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const knowledgeBase: IKnowledgeBase = { id: 456 };
      const createdBy: IUser = { id: 95210 };
      knowledgeBase.createdBy = createdBy;

      const userCollection: IUser[] = [{ id: 7989 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ knowledgeBase });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call UserProfile query and add missing value', () => {
      const knowledgeBase: IKnowledgeBase = { id: 456 };
      const author: IUserProfile = { id: 38100 };
      knowledgeBase.author = author;
      const reviewer: IUserProfile = { id: 50987 };
      knowledgeBase.reviewer = reviewer;

      const userProfileCollection: IUserProfile[] = [{ id: 80782 }];
      jest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [author, reviewer];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      jest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ knowledgeBase });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(expect.objectContaining)
      );
      expect(comp.userProfilesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const knowledgeBase: IKnowledgeBase = { id: 456 };
      const createdBy: IUser = { id: 16131 };
      knowledgeBase.createdBy = createdBy;
      const author: IUserProfile = { id: 80696 };
      knowledgeBase.author = author;
      const reviewer: IUserProfile = { id: 67512 };
      knowledgeBase.reviewer = reviewer;

      activatedRoute.data = of({ knowledgeBase });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.userProfilesSharedCollection).toContain(author);
      expect(comp.userProfilesSharedCollection).toContain(reviewer);
      expect(comp.knowledgeBase).toEqual(knowledgeBase);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IKnowledgeBase>>();
      const knowledgeBase = { id: 123 };
      jest.spyOn(knowledgeBaseFormService, 'getKnowledgeBase').mockReturnValue(knowledgeBase);
      jest.spyOn(knowledgeBaseService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ knowledgeBase });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: knowledgeBase }));
      saveSubject.complete();

      // THEN
      expect(knowledgeBaseFormService.getKnowledgeBase).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(knowledgeBaseService.update).toHaveBeenCalledWith(expect.objectContaining(knowledgeBase));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IKnowledgeBase>>();
      const knowledgeBase = { id: 123 };
      jest.spyOn(knowledgeBaseFormService, 'getKnowledgeBase').mockReturnValue({ id: null });
      jest.spyOn(knowledgeBaseService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ knowledgeBase: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: knowledgeBase }));
      saveSubject.complete();

      // THEN
      expect(knowledgeBaseFormService.getKnowledgeBase).toHaveBeenCalled();
      expect(knowledgeBaseService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IKnowledgeBase>>();
      const knowledgeBase = { id: 123 };
      jest.spyOn(knowledgeBaseService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ knowledgeBase });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(knowledgeBaseService.update).toHaveBeenCalled();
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
