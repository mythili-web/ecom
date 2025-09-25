import { Component, OnInit } from '@angular/core';
import { CategoryFormService } from 'app/entities/category/update/category-form.service';
import { CategoryService } from 'app/entities/category/service/category.service';
import { ICategory } from 'app/entities/category/category.model';
import { HttpResponse, HttpClient } from '@angular/common/http';
import { finalize, map, debounceTime, distinctUntilChanged, switchMap, catchError } from 'rxjs/operators';
import { of } from 'rxjs';
import { CategoryType } from 'app/entities/enumerations/category-type.model';
import { Router } from '@angular/router';
import { VENDOR_CATEGORY_ROUTES } from 'app/ecom-vendor/ecom-vendor.constants';
import { AlertService } from 'app/core/util/alert.service';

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

  constructor(
    protected categoryService: CategoryService,
    protected categoryFormService: CategoryFormService,
    protected router: Router,
    protected alertService: AlertService,
    protected http: HttpClient
  ) {}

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

    // Remove required validator for slug since it's not in the form
    this.editForm.get('slug')?.clearValidators();
    this.editForm.get('slug')?.updateValueAndValidity();

    // Remove required validators for audit fields since they are set by backend
    this.editForm.get('createdBy')?.clearValidators();
    this.editForm.get('createdBy')?.updateValueAndValidity();
    this.editForm.get('modifiedBy')?.clearValidators();
    this.editForm.get('modifiedBy')?.updateValueAndValidity();

    // debug category types
    console.log('CategoryType enum:', CategoryType);
    console.log('CategoryType keys:', Object.keys(CategoryType));
    console.log('categoryTypeValues:', this.categoryTypeValues);

    // Setup name uniqueness validation
    this.setupNameValidation();
  }

  private setupNameValidation(): void {
    this.name?.valueChanges
      .pipe(
        debounceTime(500),
        distinctUntilChanged(),
        switchMap(name => {
          if (!name || name.trim().length === 0) {
            this.name?.setErrors({ ...this.name?.errors, nameExists: null });
            return of(false);
          }
          return this.http.get<boolean>(`/api/categories/exists?name=${encodeURIComponent(name)}`).pipe(catchError(() => of(false)));
        })
      )
      .subscribe(exists => {
        if (exists) {
          this.name?.setErrors({ ...this.name?.errors, nameExists: true });
        } else {
          this.name?.setErrors({ ...this.name?.errors, nameExists: null });
        }
      });
  }

  save(): void {
    this.isSaving = true;
    const category = this.categoryFormService.getCategory(this.editForm);
    const toCreate = { ...category, id: null } as any;
    this.categoryService
      .createAdmin(toCreate)
      .pipe(finalize(() => (this.isSaving = false)))
      .subscribe({ next: () => this.onSaveSuccess(), error: () => this.onSaveError() });
  }

  protected onSaveSuccess(): void {
    this.alertService.addAlert({ type: 'success', message: 'Category created successfully!' });
    this.editForm.reset();
    // Reset isActive to true as default
    this.editForm.controls.isActive.setValue(true);
  }

  protected onSaveError(): void {
    // placeholder for error handling
  }

  cancel(): void {
    // Navigate explicitly to vendor category list
    this.router.navigateByUrl(VENDOR_CATEGORY_ROUTES.LIST);
  }
}
