import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { ContactFormFormService } from './contact-form-form.service';
import { ContactFormService } from '../service/contact-form.service';
import { IContactForm } from '../contact-form.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';

import { ContactFormUpdateComponent } from './contact-form-update.component';

describe('ContactForm Management Update Component', () => {
  let comp: ContactFormUpdateComponent;
  let fixture: ComponentFixture<ContactFormUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let contactFormFormService: ContactFormFormService;
  let contactFormService: ContactFormService;
  let userService: UserService;
  let userProfileService: UserProfileService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [ContactFormUpdateComponent],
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
      .overrideTemplate(ContactFormUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ContactFormUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    contactFormFormService = TestBed.inject(ContactFormFormService);
    contactFormService = TestBed.inject(ContactFormService);
    userService = TestBed.inject(UserService);
    userProfileService = TestBed.inject(UserProfileService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const contactForm: IContactForm = { id: 456 };
      const createdBy: IUser = { id: 81081 };
      contactForm.createdBy = createdBy;
      const modifiedBy: IUser = { id: 10766 };
      contactForm.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 10946 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ contactForm });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call UserProfile query and add missing value', () => {
      const contactForm: IContactForm = { id: 456 };
      const user: IUserProfile = { id: 24010 };
      contactForm.user = user;
      const assignedToUser: IUserProfile = { id: 49086 };
      contactForm.assignedToUser = assignedToUser;

      const userProfileCollection: IUserProfile[] = [{ id: 21494 }];
      jest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [user, assignedToUser];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      jest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ contactForm });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(expect.objectContaining)
      );
      expect(comp.userProfilesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const contactForm: IContactForm = { id: 456 };
      const createdBy: IUser = { id: 44069 };
      contactForm.createdBy = createdBy;
      const modifiedBy: IUser = { id: 3295 };
      contactForm.modifiedBy = modifiedBy;
      const user: IUserProfile = { id: 49464 };
      contactForm.user = user;
      const assignedToUser: IUserProfile = { id: 37959 };
      contactForm.assignedToUser = assignedToUser;

      activatedRoute.data = of({ contactForm });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.userProfilesSharedCollection).toContain(user);
      expect(comp.userProfilesSharedCollection).toContain(assignedToUser);
      expect(comp.contactForm).toEqual(contactForm);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IContactForm>>();
      const contactForm = { id: 123 };
      jest.spyOn(contactFormFormService, 'getContactForm').mockReturnValue(contactForm);
      jest.spyOn(contactFormService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ contactForm });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: contactForm }));
      saveSubject.complete();

      // THEN
      expect(contactFormFormService.getContactForm).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(contactFormService.update).toHaveBeenCalledWith(expect.objectContaining(contactForm));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IContactForm>>();
      const contactForm = { id: 123 };
      jest.spyOn(contactFormFormService, 'getContactForm').mockReturnValue({ id: null });
      jest.spyOn(contactFormService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ contactForm: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: contactForm }));
      saveSubject.complete();

      // THEN
      expect(contactFormFormService.getContactForm).toHaveBeenCalled();
      expect(contactFormService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IContactForm>>();
      const contactForm = { id: 123 };
      jest.spyOn(contactFormService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ contactForm });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(contactFormService.update).toHaveBeenCalled();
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
