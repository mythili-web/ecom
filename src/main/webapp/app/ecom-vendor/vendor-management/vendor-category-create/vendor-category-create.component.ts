import { Component, OnInit } from '@angular/core';
import { CategoryFormService } from 'app/entities/category/update/category-form.service';
import { CategoryService } from 'app/entities/category/service/category.service';
import { ICategory } from 'app/entities/category/category.model';
import { HttpResponse } from '@angular/common/http';
import { finalize, map } from 'rxjs/operators';
import { CategoryType } from 'app/entities/enumerations/category-type.model';

@Component({
  selector: 'ecom-vendor-category-create',
  templateUrl: './vendor-category-create.component.html',
  styleUrls: ['./vendor-category-create.component.scss'],
})
export class VendorCategoryCreateComponent implements OnInit {
  isSaving = false;

  editForm = this.categoryFormService.createCategoryFormGroup();

  categoryTypeValues = Object.keys(CategoryType);

  categoriesSharedCollection: ICategory[] = [];

  constructor(protected categoryService: CategoryService, protected categoryFormService: CategoryFormService) {}

  ngOnInit(): void {
    // initialize parent categories dropdown
    this.categoryService
      .query()
      .pipe(map((res: HttpResponse<ICategory[]>) => res.body ?? []))
      .subscribe((categories: ICategory[]) => (this.categoriesSharedCollection = categories));

    // set defaults: isActive true
    this.editForm.controls.isActive.setValue(true);
  }

  save(): void {
    this.isSaving = true;
    const category = this.categoryFormService.getCategory(this.editForm);
    const toCreate = { ...category, id: null } as any;
    this.categoryService
      .create(toCreate)
      .pipe(finalize(() => (this.isSaving = false)))
      .subscribe({ next: () => this.onSaveSuccess(), error: () => this.onSaveError() });
  }

  protected onSaveSuccess(): void {
    // navigate back to list after create
    window.history.back();
  }

  protected onSaveError(): void {
    // placeholder for error handling
  }

  cancel(): void {
    // Use browser history to go back; keep behavior consistent with minimal navigation assumptions
    history.back();
  }
}
