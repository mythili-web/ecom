import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { ContactFormFormService, ContactFormFormGroup } from './contact-form-form.service';
import { IContactForm } from '../contact-form.model';
import { ContactFormService } from '../service/contact-form.service';
import { AlertError } from 'app/shared/alert/alert-error.model';
import { EventManager, EventWithContent } from 'app/core/util/event-manager.service';
import { DataUtils, FileLoadError } from 'app/core/util/data-util.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { ContactType } from 'app/entities/enumerations/contact-type.model';
import { ContactStatus } from 'app/entities/enumerations/contact-status.model';
import { Priority } from 'app/entities/enumerations/priority.model';

@Component({
  selector: 'sys-contact-form-update',
  templateUrl: './contact-form-update.component.html',
})
export class ContactFormUpdateComponent implements OnInit {
  isSaving = false;
  contactForm: IContactForm | null = null;
  contactTypeValues = Object.keys(ContactType);
  contactStatusValues = Object.keys(ContactStatus);
  priorityValues = Object.keys(Priority);

  usersSharedCollection: IUser[] = [];
  userProfilesSharedCollection: IUserProfile[] = [];

  editForm: ContactFormFormGroup = this.contactFormFormService.createContactFormFormGroup();

  constructor(
    protected dataUtils: DataUtils,
    protected eventManager: EventManager,
    protected contactFormService: ContactFormService,
    protected contactFormFormService: ContactFormFormService,
    protected userService: UserService,
    protected userProfileService: UserProfileService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ contactForm }) => {
      this.contactForm = contactForm;
      if (contactForm) {
        this.updateForm(contactForm);
      }

      this.loadRelationshipsOptions();
    });
  }

  byteSize(base64String: string): string {
    return this.dataUtils.byteSize(base64String);
  }

  openFile(base64String: string, contentType: string | null | undefined): void {
    this.dataUtils.openFile(base64String, contentType);
  }

  setFileData(event: Event, field: string, isImage: boolean): void {
    this.dataUtils.loadFileToForm(event, this.editForm, field, isImage).subscribe({
      error: (err: FileLoadError) =>
        this.eventManager.broadcast(new EventWithContent<AlertError>('ecomApp.error', { ...err, key: 'error.file.' + err.key })),
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const contactForm = this.contactFormFormService.getContactForm(this.editForm);
    if (contactForm.id !== null) {
      this.subscribeToSaveResponse(this.contactFormService.update(contactForm));
    } else {
      this.subscribeToSaveResponse(this.contactFormService.create(contactForm));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IContactForm>>): void {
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

  protected updateForm(contactForm: IContactForm): void {
    this.contactForm = contactForm;
    this.contactFormFormService.resetForm(this.editForm, contactForm);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      contactForm.createdBy,
      contactForm.modifiedBy
    );
    this.userProfilesSharedCollection = this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
      this.userProfilesSharedCollection,
      contactForm.user,
      contactForm.assignedToUser
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.contactForm?.createdBy, this.contactForm?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
            userProfiles,
            this.contactForm?.user,
            this.contactForm?.assignedToUser
          )
        )
      )
      .subscribe((userProfiles: IUserProfile[]) => (this.userProfilesSharedCollection = userProfiles));
  }
}
