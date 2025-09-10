import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { ChatSessionFormService, ChatSessionFormGroup } from './chat-session-form.service';
import { IChatSession } from '../chat-session.model';
import { ChatSessionService } from '../service/chat-session.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { ISupportAgent } from 'app/entities/support-agent/support-agent.model';
import { SupportAgentService } from 'app/entities/support-agent/service/support-agent.service';
import { ChatStatus } from 'app/entities/enumerations/chat-status.model';
import { ChatSource } from 'app/entities/enumerations/chat-source.model';

@Component({
  selector: 'sys-chat-session-update',
  templateUrl: './chat-session-update.component.html',
})
export class ChatSessionUpdateComponent implements OnInit {
  isSaving = false;
  chatSession: IChatSession | null = null;
  chatStatusValues = Object.keys(ChatStatus);
  chatSourceValues = Object.keys(ChatSource);

  usersSharedCollection: IUser[] = [];
  userProfilesSharedCollection: IUserProfile[] = [];
  supportAgentsSharedCollection: ISupportAgent[] = [];

  editForm: ChatSessionFormGroup = this.chatSessionFormService.createChatSessionFormGroup();

  constructor(
    protected chatSessionService: ChatSessionService,
    protected chatSessionFormService: ChatSessionFormService,
    protected userService: UserService,
    protected userProfileService: UserProfileService,
    protected supportAgentService: SupportAgentService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  compareSupportAgent = (o1: ISupportAgent | null, o2: ISupportAgent | null): boolean =>
    this.supportAgentService.compareSupportAgent(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ chatSession }) => {
      this.chatSession = chatSession;
      if (chatSession) {
        this.updateForm(chatSession);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const chatSession = this.chatSessionFormService.getChatSession(this.editForm);
    if (chatSession.id !== null) {
      this.subscribeToSaveResponse(this.chatSessionService.update(chatSession));
    } else {
      this.subscribeToSaveResponse(this.chatSessionService.create(chatSession));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IChatSession>>): void {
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

  protected updateForm(chatSession: IChatSession): void {
    this.chatSession = chatSession;
    this.chatSessionFormService.resetForm(this.editForm, chatSession);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      chatSession.createdBy,
      chatSession.modifiedBy
    );
    this.userProfilesSharedCollection = this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
      this.userProfilesSharedCollection,
      chatSession.customer
    );
    this.supportAgentsSharedCollection = this.supportAgentService.addSupportAgentToCollectionIfMissing<ISupportAgent>(
      this.supportAgentsSharedCollection,
      chatSession.agent
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.chatSession?.createdBy, this.chatSession?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, this.chatSession?.customer)
        )
      )
      .subscribe((userProfiles: IUserProfile[]) => (this.userProfilesSharedCollection = userProfiles));

    this.supportAgentService
      .query()
      .pipe(map((res: HttpResponse<ISupportAgent[]>) => res.body ?? []))
      .pipe(
        map((supportAgents: ISupportAgent[]) =>
          this.supportAgentService.addSupportAgentToCollectionIfMissing<ISupportAgent>(supportAgents, this.chatSession?.agent)
        )
      )
      .subscribe((supportAgents: ISupportAgent[]) => (this.supportAgentsSharedCollection = supportAgents));
  }
}
