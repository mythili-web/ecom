import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { NotificationTemplateFormService, NotificationTemplateFormGroup } from './notification-template-form.service';
import { INotificationTemplate } from '../notification-template.model';
import { NotificationTemplateService } from '../service/notification-template.service';
import { AlertError } from 'app/shared/alert/alert-error.model';
import { EventManager, EventWithContent } from 'app/core/util/event-manager.service';
import { DataUtils, FileLoadError } from 'app/core/util/data-util.service';
import { NotificationType } from 'app/entities/enumerations/notification-type.model';
import { NotificationChannel } from 'app/entities/enumerations/notification-channel.model';

@Component({
  selector: 'sys-notification-template-update',
  templateUrl: './notification-template-update.component.html',
})
export class NotificationTemplateUpdateComponent implements OnInit {
  isSaving = false;
  notificationTemplate: INotificationTemplate | null = null;
  notificationTypeValues = Object.keys(NotificationType);
  notificationChannelValues = Object.keys(NotificationChannel);

  editForm: NotificationTemplateFormGroup = this.notificationTemplateFormService.createNotificationTemplateFormGroup();

  constructor(
    protected dataUtils: DataUtils,
    protected eventManager: EventManager,
    protected notificationTemplateService: NotificationTemplateService,
    protected notificationTemplateFormService: NotificationTemplateFormService,
    protected activatedRoute: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ notificationTemplate }) => {
      this.notificationTemplate = notificationTemplate;
      if (notificationTemplate) {
        this.updateForm(notificationTemplate);
      }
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
    const notificationTemplate = this.notificationTemplateFormService.getNotificationTemplate(this.editForm);
    if (notificationTemplate.id !== null) {
      this.subscribeToSaveResponse(this.notificationTemplateService.update(notificationTemplate));
    } else {
      this.subscribeToSaveResponse(this.notificationTemplateService.create(notificationTemplate));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<INotificationTemplate>>): void {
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

  protected updateForm(notificationTemplate: INotificationTemplate): void {
    this.notificationTemplate = notificationTemplate;
    this.notificationTemplateFormService.resetForm(this.editForm, notificationTemplate);
  }
}
