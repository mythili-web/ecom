import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { SupportAgentFormService } from './support-agent-form.service';
import { SupportAgentService } from '../service/support-agent.service';
import { ISupportAgent } from '../support-agent.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { ISupportTeam } from 'app/entities/support-team/support-team.model';
import { SupportTeamService } from 'app/entities/support-team/service/support-team.service';

import { SupportAgentUpdateComponent } from './support-agent-update.component';

describe('SupportAgent Management Update Component', () => {
  let comp: SupportAgentUpdateComponent;
  let fixture: ComponentFixture<SupportAgentUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let supportAgentFormService: SupportAgentFormService;
  let supportAgentService: SupportAgentService;
  let userService: UserService;
  let supportTeamService: SupportTeamService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [SupportAgentUpdateComponent],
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
      .overrideTemplate(SupportAgentUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(SupportAgentUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    supportAgentFormService = TestBed.inject(SupportAgentFormService);
    supportAgentService = TestBed.inject(SupportAgentService);
    userService = TestBed.inject(UserService);
    supportTeamService = TestBed.inject(SupportTeamService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const supportAgent: ISupportAgent = { id: 456 };
      const user: IUser = { id: 12927 };
      supportAgent.user = user;
      const createdBy: IUser = { id: 81823 };
      supportAgent.createdBy = createdBy;
      const modifiedBy: IUser = { id: 5677 };
      supportAgent.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 26131 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [user, createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ supportAgent });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call SupportTeam query and add missing value', () => {
      const supportAgent: ISupportAgent = { id: 456 };
      const team: ISupportTeam = { id: 97633 };
      supportAgent.team = team;
      const team: ISupportTeam = { id: 22274 };
      supportAgent.team = team;

      const supportTeamCollection: ISupportTeam[] = [{ id: 53267 }];
      jest.spyOn(supportTeamService, 'query').mockReturnValue(of(new HttpResponse({ body: supportTeamCollection })));
      const additionalSupportTeams = [team, team];
      const expectedCollection: ISupportTeam[] = [...additionalSupportTeams, ...supportTeamCollection];
      jest.spyOn(supportTeamService, 'addSupportTeamToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ supportAgent });
      comp.ngOnInit();

      expect(supportTeamService.query).toHaveBeenCalled();
      expect(supportTeamService.addSupportTeamToCollectionIfMissing).toHaveBeenCalledWith(
        supportTeamCollection,
        ...additionalSupportTeams.map(expect.objectContaining)
      );
      expect(comp.supportTeamsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const supportAgent: ISupportAgent = { id: 456 };
      const user: IUser = { id: 99091 };
      supportAgent.user = user;
      const createdBy: IUser = { id: 3037 };
      supportAgent.createdBy = createdBy;
      const modifiedBy: IUser = { id: 11705 };
      supportAgent.modifiedBy = modifiedBy;
      const team: ISupportTeam = { id: 54545 };
      supportAgent.team = team;
      const team: ISupportTeam = { id: 83199 };
      supportAgent.team = team;

      activatedRoute.data = of({ supportAgent });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(user);
      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.supportTeamsSharedCollection).toContain(team);
      expect(comp.supportTeamsSharedCollection).toContain(team);
      expect(comp.supportAgent).toEqual(supportAgent);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISupportAgent>>();
      const supportAgent = { id: 123 };
      jest.spyOn(supportAgentFormService, 'getSupportAgent').mockReturnValue(supportAgent);
      jest.spyOn(supportAgentService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ supportAgent });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: supportAgent }));
      saveSubject.complete();

      // THEN
      expect(supportAgentFormService.getSupportAgent).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(supportAgentService.update).toHaveBeenCalledWith(expect.objectContaining(supportAgent));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISupportAgent>>();
      const supportAgent = { id: 123 };
      jest.spyOn(supportAgentFormService, 'getSupportAgent').mockReturnValue({ id: null });
      jest.spyOn(supportAgentService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ supportAgent: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: supportAgent }));
      saveSubject.complete();

      // THEN
      expect(supportAgentFormService.getSupportAgent).toHaveBeenCalled();
      expect(supportAgentService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISupportAgent>>();
      const supportAgent = { id: 123 };
      jest.spyOn(supportAgentService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ supportAgent });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(supportAgentService.update).toHaveBeenCalled();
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

    describe('compareSupportTeam', () => {
      it('Should forward to supportTeamService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(supportTeamService, 'compareSupportTeam');
        comp.compareSupportTeam(entity, entity2);
        expect(supportTeamService.compareSupportTeam).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
