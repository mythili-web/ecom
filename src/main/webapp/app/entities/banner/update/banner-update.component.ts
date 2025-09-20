import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { BannerFormService, BannerFormGroup } from './banner-form.service';
import { IBanner } from '../banner.model';
import { BannerService } from '../service/banner.service';
import { LinkType } from 'app/entities/enumerations/link-type.model';
import { BannerPosition } from 'app/entities/enumerations/banner-position.model';
import { CategoryService } from 'app/entities/category/service/category.service';
import { ICategory } from 'app/entities/category/category.model';

@Component({
  selector: 'sys-banner-update',
  templateUrl: './banner-update.component.html',
})
export class BannerUpdateComponent implements OnInit {
  isSaving = false;
  banner: IBanner | null = null;
  linkTypeValues = Object.keys(LinkType);
  bannerPositionValues = Object.keys(BannerPosition);

  categoriesSharedCollection: ICategory[] = [];

  editForm: BannerFormGroup = this.bannerFormService.createBannerFormGroup();

  constructor(
    protected bannerService: BannerService,
    protected bannerFormService: BannerFormService,
    protected categoryService: CategoryService,
    protected activatedRoute: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ banner }) => {
      this.banner = banner;
      if (banner) {
        this.updateForm(banner);
      }
    });

    this.loadRelationshipsOptions();
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const banner = this.bannerFormService.getBanner(this.editForm);
    if (banner.id !== null) {
      this.subscribeToSaveResponse(this.bannerService.update(banner));
    } else {
      this.subscribeToSaveResponse(this.bannerService.create(banner));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IBanner>>): void {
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

  protected updateForm(banner: IBanner): void {
    this.banner = banner;
    this.bannerFormService.resetForm(this.editForm, banner);
  }

  compareCategory = (o1: ICategory | null, o2: ICategory | null): boolean => this.categoryService.compareCategory(o1, o2);

  protected loadRelationshipsOptions(): void {
    this.categoryService
      .query()
      .pipe(map((res: HttpResponse<ICategory[]>) => res.body ?? []))
      .pipe(
        map((categories: ICategory[]) =>
          this.categoryService.addCategoryToCollectionIfMissing<ICategory>(categories, this.banner?.category)
        )
      )
      .subscribe((categories: ICategory[]) => (this.categoriesSharedCollection = categories));
  }
}
