import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { FAQFormService, FAQFormGroup } from './faq-form.service';
import { IFAQ } from '../faq.model';
import { FAQService } from '../service/faq.service';
import { AlertError } from 'app/shared/alert/alert-error.model';
import { EventManager, EventWithContent } from 'app/core/util/event-manager.service';
import { DataUtils, FileLoadError } from 'app/core/util/data-util.service';

@Component({
  selector: 'sys-faq-update',
  templateUrl: './faq-update.component.html',
})
export class FAQUpdateComponent implements OnInit {
  isSaving = false;
  fAQ: IFAQ | null = null;

  editForm: FAQFormGroup = this.fAQFormService.createFAQFormGroup();

  constructor(
    protected dataUtils: DataUtils,
    protected eventManager: EventManager,
    protected fAQService: FAQService,
    protected fAQFormService: FAQFormService,
    protected activatedRoute: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ fAQ }) => {
      this.fAQ = fAQ;
      if (fAQ) {
        this.updateForm(fAQ);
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
    const fAQ = this.fAQFormService.getFAQ(this.editForm);
    if (fAQ.id !== null) {
      this.subscribeToSaveResponse(this.fAQService.update(fAQ));
    } else {
      this.subscribeToSaveResponse(this.fAQService.create(fAQ));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IFAQ>>): void {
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

  protected updateForm(fAQ: IFAQ): void {
    this.fAQ = fAQ;
    this.fAQFormService.resetForm(this.editForm, fAQ);
  }
}
