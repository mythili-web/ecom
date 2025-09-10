import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { ChatSessionFormService } from './chat-session-form.service';
import { ChatSessionService } from '../service/chat-session.service';
import { IChatSession } from '../chat-session.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { ISupportAgent } from 'app/entities/support-agent/support-agent.model';
import { SupportAgentService } from 'app/entities/support-agent/service/support-agent.service';

import { ChatSessionUpdateComponent } from './chat-session-update.component';

describe('ChatSession Management Update Component', () => {
  let comp: ChatSessionUpdateComponent;
  let fixture: ComponentFixture<ChatSessionUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let chatSessionFormService: ChatSessionFormService;
  let chatSessionService: ChatSessionService;
  let userService: UserService;
  let userProfileService: UserProfileService;
  let supportAgentService: SupportAgentService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [ChatSessionUpdateComponent],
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
      .overrideTemplate(ChatSessionUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ChatSessionUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    chatSessionFormService = TestBed.inject(ChatSessionFormService);
    chatSessionService = TestBed.inject(ChatSessionService);
    userService = TestBed.inject(UserService);
    userProfileService = TestBed.inject(UserProfileService);
    supportAgentService = TestBed.inject(SupportAgentService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const chatSession: IChatSession = { id: 456 };
      const createdBy: IUser = { id: 56428 };
      chatSession.createdBy = createdBy;
      const modifiedBy: IUser = { id: 26225 };
      chatSession.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 43285 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ chatSession });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call UserProfile query and add missing value', () => {
      const chatSession: IChatSession = { id: 456 };
      const customer: IUserProfile = { id: 62946 };
      chatSession.customer = customer;

      const userProfileCollection: IUserProfile[] = [{ id: 74143 }];
      jest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [customer];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      jest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ chatSession });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(expect.objectContaining)
      );
      expect(comp.userProfilesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call SupportAgent query and add missing value', () => {
      const chatSession: IChatSession = { id: 456 };
      const agent: ISupportAgent = { id: 14811 };
      chatSession.agent = agent;

      const supportAgentCollection: ISupportAgent[] = [{ id: 57078 }];
      jest.spyOn(supportAgentService, 'query').mockReturnValue(of(new HttpResponse({ body: supportAgentCollection })));
      const additionalSupportAgents = [agent];
      const expectedCollection: ISupportAgent[] = [...additionalSupportAgents, ...supportAgentCollection];
      jest.spyOn(supportAgentService, 'addSupportAgentToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ chatSession });
      comp.ngOnInit();

      expect(supportAgentService.query).toHaveBeenCalled();
      expect(supportAgentService.addSupportAgentToCollectionIfMissing).toHaveBeenCalledWith(
        supportAgentCollection,
        ...additionalSupportAgents.map(expect.objectContaining)
      );
      expect(comp.supportAgentsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const chatSession: IChatSession = { id: 456 };
      const createdBy: IUser = { id: 63907 };
      chatSession.createdBy = createdBy;
      const modifiedBy: IUser = { id: 31289 };
      chatSession.modifiedBy = modifiedBy;
      const customer: IUserProfile = { id: 2865 };
      chatSession.customer = customer;
      const agent: ISupportAgent = { id: 27156 };
      chatSession.agent = agent;

      activatedRoute.data = of({ chatSession });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.userProfilesSharedCollection).toContain(customer);
      expect(comp.supportAgentsSharedCollection).toContain(agent);
      expect(comp.chatSession).toEqual(chatSession);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IChatSession>>();
      const chatSession = { id: 123 };
      jest.spyOn(chatSessionFormService, 'getChatSession').mockReturnValue(chatSession);
      jest.spyOn(chatSessionService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ chatSession });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: chatSession }));
      saveSubject.complete();

      // THEN
      expect(chatSessionFormService.getChatSession).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(chatSessionService.update).toHaveBeenCalledWith(expect.objectContaining(chatSession));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IChatSession>>();
      const chatSession = { id: 123 };
      jest.spyOn(chatSessionFormService, 'getChatSession').mockReturnValue({ id: null });
      jest.spyOn(chatSessionService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ chatSession: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: chatSession }));
      saveSubject.complete();

      // THEN
      expect(chatSessionFormService.getChatSession).toHaveBeenCalled();
      expect(chatSessionService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IChatSession>>();
      const chatSession = { id: 123 };
      jest.spyOn(chatSessionService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ chatSession });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(chatSessionService.update).toHaveBeenCalled();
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

    describe('compareSupportAgent', () => {
      it('Should forward to supportAgentService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(supportAgentService, 'compareSupportAgent');
        comp.compareSupportAgent(entity, entity2);
        expect(supportAgentService.compareSupportAgent).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
