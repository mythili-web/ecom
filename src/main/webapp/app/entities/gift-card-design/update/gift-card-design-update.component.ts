import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { GiftCardDesignFormService, GiftCardDesignFormGroup } from './gift-card-design-form.service';
import { IGiftCardDesign } from '../gift-card-design.model';
import { GiftCardDesignService } from '../service/gift-card-design.service';
import { IGiftCard } from 'app/entities/gift-card/gift-card.model';
import { GiftCardService } from 'app/entities/gift-card/service/gift-card.service';
import { GiftCardCategory } from 'app/entities/enumerations/gift-card-category.model';

@Component({
  selector: 'sys-gift-card-design-update',
  templateUrl: './gift-card-design-update.component.html',
})
export class GiftCardDesignUpdateComponent implements OnInit {
  isSaving = false;
  giftCardDesign: IGiftCardDesign | null = null;
  giftCardCategoryValues = Object.keys(GiftCardCategory);

  giftCardsSharedCollection: IGiftCard[] = [];

  editForm: GiftCardDesignFormGroup = this.giftCardDesignFormService.createGiftCardDesignFormGroup();

  constructor(
    protected giftCardDesignService: GiftCardDesignService,
    protected giftCardDesignFormService: GiftCardDesignFormService,
    protected giftCardService: GiftCardService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareGiftCard = (o1: IGiftCard | null, o2: IGiftCard | null): boolean => this.giftCardService.compareGiftCard(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ giftCardDesign }) => {
      this.giftCardDesign = giftCardDesign;
      if (giftCardDesign) {
        this.updateForm(giftCardDesign);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const giftCardDesign = this.giftCardDesignFormService.getGiftCardDesign(this.editForm);
    if (giftCardDesign.id !== null) {
      this.subscribeToSaveResponse(this.giftCardDesignService.update(giftCardDesign));
    } else {
      this.subscribeToSaveResponse(this.giftCardDesignService.create(giftCardDesign));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IGiftCardDesign>>): void {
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

  protected updateForm(giftCardDesign: IGiftCardDesign): void {
    this.giftCardDesign = giftCardDesign;
    this.giftCardDesignFormService.resetForm(this.editForm, giftCardDesign);

    this.giftCardsSharedCollection = this.giftCardService.addGiftCardToCollectionIfMissing<IGiftCard>(
      this.giftCardsSharedCollection,
      giftCardDesign.giftCard
    );
  }

  protected loadRelationshipsOptions(): void {
    this.giftCardService
      .query()
      .pipe(map((res: HttpResponse<IGiftCard[]>) => res.body ?? []))
      .pipe(
        map((giftCards: IGiftCard[]) =>
          this.giftCardService.addGiftCardToCollectionIfMissing<IGiftCard>(giftCards, this.giftCardDesign?.giftCard)
        )
      )
      .subscribe((giftCards: IGiftCard[]) => (this.giftCardsSharedCollection = giftCards));
  }
}
