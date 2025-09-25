import { Component, OnInit } from '@angular/core';
import { CategoryFormService } from 'app/entities/category/update/category-form.service';
import { CategoryService } from 'app/entities/category/service/category.service';
import { ICategory } from 'app/entities/category/category.model';
import { HttpResponse } from '@angular/common/http';
import { finalize, map } from 'rxjs/operators';
import { CategoryType } from 'app/entities/enumerations/category-type.model';
import { Router } from '@angular/router';
import { VENDOR_CATEGORY_ROUTES } from 'app/ecom-vendor/ecom-vendor.constants';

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
  saveErrorMessage?: string;

  // Form control getters for template convenience (used for validation classes)
  get name() {
    return this.editForm.get('name');
  }

  get description() {
    return this.editForm.get('description');
  }

  get image() {
    return this.editForm.get('image');
  }

  get isActiveControl() {
    return this.editForm.get('isActive');
  }

  get categoryTypeControl() {
    return this.editForm.get('categoryType');
  }

  get parentControl() {
    return this.editForm.get('parent');
  }

  compareCategory = (o1: ICategory | null, o2: ICategory | null): boolean => this.categoryService.compareCategory(o1, o2);

  constructor(protected categoryService: CategoryService, protected categoryFormService: CategoryFormService, protected router: Router) {}

  ngOnInit(): void {
    // initialize parent categories dropdown
    this.categoryService
      .query()
      .pipe(map((res: HttpResponse<ICategory[]>) => res.body ?? []))
      .subscribe({
        next: (categories: ICategory[]) => {
          this.categoriesSharedCollection = categories;
          console.log('Loaded categories:', categories);
        },
        error: error => console.error('Error loading categories:', error),
      });

    // set defaults: isActive true
    this.editForm.controls.isActive.setValue(true);

    // debug category types
    console.log('CategoryType enum:', CategoryType);
    console.log('CategoryType keys:', Object.keys(CategoryType));
    console.log('categoryTypeValues:', this.categoryTypeValues);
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
    // navigate to vendor category list after create
    this.router.navigateByUrl(VENDOR_CATEGORY_ROUTES.LIST);
  }

  protected onSaveError(): void {
    // placeholder for error handling
  }

  cancel(): void {
    // Navigate explicitly to vendor category list
    this.router.navigateByUrl(VENDOR_CATEGORY_ROUTES.LIST);
  }
}
