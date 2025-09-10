import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { SupportTeamFormService, SupportTeamFormGroup } from './support-team-form.service';
import { ISupportTeam } from '../support-team.model';
import { SupportTeamService } from '../service/support-team.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { TeamType } from 'app/entities/enumerations/team-type.model';

@Component({
  selector: 'sys-support-team-update',
  templateUrl: './support-team-update.component.html',
})
export class SupportTeamUpdateComponent implements OnInit {
  isSaving = false;
  supportTeam: ISupportTeam | null = null;
  teamTypeValues = Object.keys(TeamType);

  usersSharedCollection: IUser[] = [];

  editForm: SupportTeamFormGroup = this.supportTeamFormService.createSupportTeamFormGroup();

  constructor(
    protected supportTeamService: SupportTeamService,
    protected supportTeamFormService: SupportTeamFormService,
    protected userService: UserService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ supportTeam }) => {
      this.supportTeam = supportTeam;
      if (supportTeam) {
        this.updateForm(supportTeam);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const supportTeam = this.supportTeamFormService.getSupportTeam(this.editForm);
    if (supportTeam.id !== null) {
      this.subscribeToSaveResponse(this.supportTeamService.update(supportTeam));
    } else {
      this.subscribeToSaveResponse(this.supportTeamService.create(supportTeam));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ISupportTeam>>): void {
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

  protected updateForm(supportTeam: ISupportTeam): void {
    this.supportTeam = supportTeam;
    this.supportTeamFormService.resetForm(this.editForm, supportTeam);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      supportTeam.createdBy,
      supportTeam.modifiedBy
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.supportTeam?.createdBy, this.supportTeam?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));
  }
}
