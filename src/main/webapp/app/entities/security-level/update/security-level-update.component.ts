import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { SecurityLevelFormService, SecurityLevelFormGroup } from './security-level-form.service';
import { ISecurityLevel } from '../security-level.model';
import { SecurityLevelService } from '../service/security-level.service';

@Component({
  selector: 'sys-security-level-update',
  templateUrl: './security-level-update.component.html',
})
export class SecurityLevelUpdateComponent implements OnInit {
  isSaving = false;
  securityLevel: ISecurityLevel | null = null;

  editForm: SecurityLevelFormGroup = this.securityLevelFormService.createSecurityLevelFormGroup();

  constructor(
    protected securityLevelService: SecurityLevelService,
    protected securityLevelFormService: SecurityLevelFormService,
    protected activatedRoute: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ securityLevel }) => {
      this.securityLevel = securityLevel;
      if (securityLevel) {
        this.updateForm(securityLevel);
      }
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const securityLevel = this.securityLevelFormService.getSecurityLevel(this.editForm);
    if (securityLevel.id !== null) {
      this.subscribeToSaveResponse(this.securityLevelService.update(securityLevel));
    } else {
      this.subscribeToSaveResponse(this.securityLevelService.create(securityLevel));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ISecurityLevel>>): void {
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

  protected updateForm(securityLevel: ISecurityLevel): void {
    this.securityLevel = securityLevel;
    this.securityLevelFormService.resetForm(this.editForm, securityLevel);
  }
}
