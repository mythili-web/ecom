import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { ResponseTemplateFormService, ResponseTemplateFormGroup } from './response-template-form.service';
import { IResponseTemplate } from '../response-template.model';
import { ResponseTemplateService } from '../service/response-template.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { TemplateType } from 'app/entities/enumerations/template-type.model';
import { SupportCategory } from 'app/entities/enumerations/support-category.model';

@Component({
  selector: 'sys-response-template-update',
  templateUrl: './response-template-update.component.html',
})
export class ResponseTemplateUpdateComponent implements OnInit {
  isSaving = false;
  responseTemplate: IResponseTemplate | null = null;
  templateTypeValues = Object.keys(TemplateType);
  supportCategoryValues = Object.keys(SupportCategory);

  usersSharedCollection: IUser[] = [];

  editForm: ResponseTemplateFormGroup = this.responseTemplateFormService.createResponseTemplateFormGroup();

  constructor(
    protected responseTemplateService: ResponseTemplateService,
    protected responseTemplateFormService: ResponseTemplateFormService,
    protected userService: UserService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ responseTemplate }) => {
      this.responseTemplate = responseTemplate;
      if (responseTemplate) {
        this.updateForm(responseTemplate);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const responseTemplate = this.responseTemplateFormService.getResponseTemplate(this.editForm);
    if (responseTemplate.id !== null) {
      this.subscribeToSaveResponse(this.responseTemplateService.update(responseTemplate));
    } else {
      this.subscribeToSaveResponse(this.responseTemplateService.create(responseTemplate));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IResponseTemplate>>): void {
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

  protected updateForm(responseTemplate: IResponseTemplate): void {
    this.responseTemplate = responseTemplate;
    this.responseTemplateFormService.resetForm(this.editForm, responseTemplate);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      responseTemplate.createdBy,
      responseTemplate.modifiedBy
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.responseTemplate?.createdBy, this.responseTemplate?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));
  }
}
