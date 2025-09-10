import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { SupportMetricsFormService, SupportMetricsFormGroup } from './support-metrics-form.service';
import { ISupportMetrics } from '../support-metrics.model';
import { SupportMetricsService } from '../service/support-metrics.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { ISupportAgent } from 'app/entities/support-agent/support-agent.model';
import { SupportAgentService } from 'app/entities/support-agent/service/support-agent.service';
import { ISupportTeam } from 'app/entities/support-team/support-team.model';
import { SupportTeamService } from 'app/entities/support-team/service/support-team.service';

@Component({
  selector: 'sys-support-metrics-update',
  templateUrl: './support-metrics-update.component.html',
})
export class SupportMetricsUpdateComponent implements OnInit {
  isSaving = false;
  supportMetrics: ISupportMetrics | null = null;

  usersSharedCollection: IUser[] = [];
  supportAgentsSharedCollection: ISupportAgent[] = [];
  supportTeamsSharedCollection: ISupportTeam[] = [];

  editForm: SupportMetricsFormGroup = this.supportMetricsFormService.createSupportMetricsFormGroup();

  constructor(
    protected supportMetricsService: SupportMetricsService,
    protected supportMetricsFormService: SupportMetricsFormService,
    protected userService: UserService,
    protected supportAgentService: SupportAgentService,
    protected supportTeamService: SupportTeamService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareSupportAgent = (o1: ISupportAgent | null, o2: ISupportAgent | null): boolean =>
    this.supportAgentService.compareSupportAgent(o1, o2);

  compareSupportTeam = (o1: ISupportTeam | null, o2: ISupportTeam | null): boolean => this.supportTeamService.compareSupportTeam(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ supportMetrics }) => {
      this.supportMetrics = supportMetrics;
      if (supportMetrics) {
        this.updateForm(supportMetrics);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const supportMetrics = this.supportMetricsFormService.getSupportMetrics(this.editForm);
    if (supportMetrics.id !== null) {
      this.subscribeToSaveResponse(this.supportMetricsService.update(supportMetrics));
    } else {
      this.subscribeToSaveResponse(this.supportMetricsService.create(supportMetrics));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ISupportMetrics>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(supportMetrics: ISupportMetrics): void {
    this.supportMetrics = supportMetrics;
    this.supportMetricsFormService.resetForm(this.editForm, supportMetrics);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      supportMetrics.createdBy,
      supportMetrics.modifiedBy
    );
    this.supportAgentsSharedCollection = this.supportAgentService.addSupportAgentToCollectionIfMissing<ISupportAgent>(
      this.supportAgentsSharedCollection,
      supportMetrics.agent
    );
    this.supportTeamsSharedCollection = this.supportTeamService.addSupportTeamToCollectionIfMissing<ISupportTeam>(
      this.supportTeamsSharedCollection,
      supportMetrics.team
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.supportMetrics?.createdBy, this.supportMetrics?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.supportAgentService
      .query()
      .pipe(map((res: HttpResponse<ISupportAgent[]>) => res.body ?? []))
      .pipe(
        map((supportAgents: ISupportAgent[]) =>
          this.supportAgentService.addSupportAgentToCollectionIfMissing<ISupportAgent>(supportAgents, this.supportMetrics?.agent)
        )
      )
      .subscribe((supportAgents: ISupportAgent[]) => (this.supportAgentsSharedCollection = supportAgents));

    this.supportTeamService
      .query()
      .pipe(map((res: HttpResponse<ISupportTeam[]>) => res.body ?? []))
      .pipe(
        map((supportTeams: ISupportTeam[]) =>
          this.supportTeamService.addSupportTeamToCollectionIfMissing<ISupportTeam>(supportTeams, this.supportMetrics?.team)
        )
      )
      .subscribe((supportTeams: ISupportTeam[]) => (this.supportTeamsSharedCollection = supportTeams));
  }
}
