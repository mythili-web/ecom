import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { SupportMetricsFormService } from './support-metrics-form.service';
import { SupportMetricsService } from '../service/support-metrics.service';
import { ISupportMetrics } from '../support-metrics.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { ISupportAgent } from 'app/entities/support-agent/support-agent.model';
import { SupportAgentService } from 'app/entities/support-agent/service/support-agent.service';
import { ISupportTeam } from 'app/entities/support-team/support-team.model';
import { SupportTeamService } from 'app/entities/support-team/service/support-team.service';

import { SupportMetricsUpdateComponent } from './support-metrics-update.component';

describe('SupportMetrics Management Update Component', () => {
  let comp: SupportMetricsUpdateComponent;
  let fixture: ComponentFixture<SupportMetricsUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let supportMetricsFormService: SupportMetricsFormService;
  let supportMetricsService: SupportMetricsService;
  let userService: UserService;
  let supportAgentService: SupportAgentService;
  let supportTeamService: SupportTeamService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [SupportMetricsUpdateComponent],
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
      .overrideTemplate(SupportMetricsUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(SupportMetricsUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    supportMetricsFormService = TestBed.inject(SupportMetricsFormService);
    supportMetricsService = TestBed.inject(SupportMetricsService);
    userService = TestBed.inject(UserService);
    supportAgentService = TestBed.inject(SupportAgentService);
    supportTeamService = TestBed.inject(SupportTeamService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const supportMetrics: ISupportMetrics = { id: 456 };
      const createdBy: IUser = { id: 1116 };
      supportMetrics.createdBy = createdBy;
      const modifiedBy: IUser = { id: 42556 };
      supportMetrics.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 36416 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ supportMetrics });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call SupportAgent query and add missing value', () => {
      const supportMetrics: ISupportMetrics = { id: 456 };
      const agent: ISupportAgent = { id: 65414 };
      supportMetrics.agent = agent;

      const supportAgentCollection: ISupportAgent[] = [{ id: 37763 }];
      jest.spyOn(supportAgentService, 'query').mockReturnValue(of(new HttpResponse({ body: supportAgentCollection })));
      const additionalSupportAgents = [agent];
      const expectedCollection: ISupportAgent[] = [...additionalSupportAgents, ...supportAgentCollection];
      jest.spyOn(supportAgentService, 'addSupportAgentToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ supportMetrics });
      comp.ngOnInit();

      expect(supportAgentService.query).toHaveBeenCalled();
      expect(supportAgentService.addSupportAgentToCollectionIfMissing).toHaveBeenCalledWith(
        supportAgentCollection,
        ...additionalSupportAgents.map(expect.objectContaining)
      );
      expect(comp.supportAgentsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call SupportTeam query and add missing value', () => {
      const supportMetrics: ISupportMetrics = { id: 456 };
      const team: ISupportTeam = { id: 91432 };
      supportMetrics.team = team;

      const supportTeamCollection: ISupportTeam[] = [{ id: 24511 }];
      jest.spyOn(supportTeamService, 'query').mockReturnValue(of(new HttpResponse({ body: supportTeamCollection })));
      const additionalSupportTeams = [team];
      const expectedCollection: ISupportTeam[] = [...additionalSupportTeams, ...supportTeamCollection];
      jest.spyOn(supportTeamService, 'addSupportTeamToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ supportMetrics });
      comp.ngOnInit();

      expect(supportTeamService.query).toHaveBeenCalled();
      expect(supportTeamService.addSupportTeamToCollectionIfMissing).toHaveBeenCalledWith(
        supportTeamCollection,
        ...additionalSupportTeams.map(expect.objectContaining)
      );
      expect(comp.supportTeamsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const supportMetrics: ISupportMetrics = { id: 456 };
      const createdBy: IUser = { id: 31384 };
      supportMetrics.createdBy = createdBy;
      const modifiedBy: IUser = { id: 37811 };
      supportMetrics.modifiedBy = modifiedBy;
      const agent: ISupportAgent = { id: 43125 };
      supportMetrics.agent = agent;
      const team: ISupportTeam = { id: 47955 };
      supportMetrics.team = team;

      activatedRoute.data = of({ supportMetrics });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.supportAgentsSharedCollection).toContain(agent);
      expect(comp.supportTeamsSharedCollection).toContain(team);
      expect(comp.supportMetrics).toEqual(supportMetrics);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISupportMetrics>>();
      const supportMetrics = { id: 123 };
      jest.spyOn(supportMetricsFormService, 'getSupportMetrics').mockReturnValue(supportMetrics);
      jest.spyOn(supportMetricsService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ supportMetrics });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: supportMetrics }));
      saveSubject.complete();

      // THEN
      expect(supportMetricsFormService.getSupportMetrics).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(supportMetricsService.update).toHaveBeenCalledWith(expect.objectContaining(supportMetrics));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISupportMetrics>>();
      const supportMetrics = { id: 123 };
      jest.spyOn(supportMetricsFormService, 'getSupportMetrics').mockReturnValue({ id: null });
      jest.spyOn(supportMetricsService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ supportMetrics: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: supportMetrics }));
      saveSubject.complete();

      // THEN
      expect(supportMetricsFormService.getSupportMetrics).toHaveBeenCalled();
      expect(supportMetricsService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISupportMetrics>>();
      const supportMetrics = { id: 123 };
      jest.spyOn(supportMetricsService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ supportMetrics });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(supportMetricsService.update).toHaveBeenCalled();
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

    describe('compareSupportAgent', () => {
      it('Should forward to supportAgentService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(supportAgentService, 'compareSupportAgent');
        comp.compareSupportAgent(entity, entity2);
        expect(supportAgentService.compareSupportAgent).toHaveBeenCalledWith(entity, entity2);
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
