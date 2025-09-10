import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { SupportAgentFormService, SupportAgentFormGroup } from './support-agent-form.service';
import { ISupportAgent } from '../support-agent.model';
import { SupportAgentService } from '../service/support-agent.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { ISupportTeam } from 'app/entities/support-team/support-team.model';
import { SupportTeamService } from 'app/entities/support-team/service/support-team.service';
import { AgentStatus } from 'app/entities/enumerations/agent-status.model';
import { ShiftType } from 'app/entities/enumerations/shift-type.model';

@Component({
  selector: 'sys-support-agent-update',
  templateUrl: './support-agent-update.component.html',
})
export class SupportAgentUpdateComponent implements OnInit {
  isSaving = false;
  supportAgent: ISupportAgent | null = null;
  agentStatusValues = Object.keys(AgentStatus);
  shiftTypeValues = Object.keys(ShiftType);

  usersSharedCollection: IUser[] = [];
  supportTeamsSharedCollection: ISupportTeam[] = [];

  editForm: SupportAgentFormGroup = this.supportAgentFormService.createSupportAgentFormGroup();

  constructor(
    protected supportAgentService: SupportAgentService,
    protected supportAgentFormService: SupportAgentFormService,
    protected userService: UserService,
    protected supportTeamService: SupportTeamService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareSupportTeam = (o1: ISupportTeam | null, o2: ISupportTeam | null): boolean => this.supportTeamService.compareSupportTeam(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ supportAgent }) => {
      this.supportAgent = supportAgent;
      if (supportAgent) {
        this.updateForm(supportAgent);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const supportAgent = this.supportAgentFormService.getSupportAgent(this.editForm);
    if (supportAgent.id !== null) {
      this.subscribeToSaveResponse(this.supportAgentService.update(supportAgent));
    } else {
      this.subscribeToSaveResponse(this.supportAgentService.create(supportAgent));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ISupportAgent>>): void {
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

  protected updateForm(supportAgent: ISupportAgent): void {
    this.supportAgent = supportAgent;
    this.supportAgentFormService.resetForm(this.editForm, supportAgent);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      supportAgent.user,
      supportAgent.createdBy,
      supportAgent.modifiedBy
    );
    this.supportTeamsSharedCollection = this.supportTeamService.addSupportTeamToCollectionIfMissing<ISupportTeam>(
      this.supportTeamsSharedCollection,
      supportAgent.team,
      supportAgent.team
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(
            users,
            this.supportAgent?.user,
            this.supportAgent?.createdBy,
            this.supportAgent?.modifiedBy
          )
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.supportTeamService
      .query()
      .pipe(map((res: HttpResponse<ISupportTeam[]>) => res.body ?? []))
      .pipe(
        map((supportTeams: ISupportTeam[]) =>
          this.supportTeamService.addSupportTeamToCollectionIfMissing<ISupportTeam>(
            supportTeams,
            this.supportAgent?.team,
            this.supportAgent?.team
          )
        )
      )
      .subscribe((supportTeams: ISupportTeam[]) => (this.supportTeamsSharedCollection = supportTeams));
  }
}
