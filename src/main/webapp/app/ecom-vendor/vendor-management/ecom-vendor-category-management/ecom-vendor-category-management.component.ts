import { Component, OnInit } from '@angular/core';
import { HttpHeaders } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';
import { combineLatest, Observable, tap } from 'rxjs';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';

import { ICategory } from 'app/entities/category/category.model';
import { ITEMS_PER_PAGE, PAGE_HEADER, TOTAL_COUNT_RESPONSE_HEADER } from 'app/config/pagination.constants';
import { ASC, DESC, SORT, ITEM_DELETED_EVENT, DEFAULT_SORT_DATA } from 'app/config/navigation.constants';
import { EntityArrayResponseType, CategoryService } from 'app/entities/category/service/category.service';
import { CategoryDeleteDialogComponent } from 'app/entities/category/delete/category-delete-dialog.component';
import { CategoryFormService } from 'app/entities/category/update/category-form.service';
import { HttpResponse, HttpClient } from '@angular/common/http';
import { finalize, map, debounceTime, distinctUntilChanged, switchMap, catchError } from 'rxjs/operators';
import { of } from 'rxjs';
import { CategoryType } from 'app/entities/enumerations/category-type.model';
import { VENDOR_CATEGORY_ROUTES, ECOM_VENDOR_SIGNIN_ROUTES } from 'app/ecom-vendor/ecom-vendor.constants';
import { AlertService } from 'app/core/util/alert.service';

@Component({
  selector: 'ecom-vendor-category-management',
  templateUrl: './ecom-vendor-category-management.component.html',
  styleUrls: ['./ecom-vendor-category-management.component.scss'],
})
export class EcomVendorCategoryManagementComponent implements OnInit {
  // List functionality
  categories?: ICategory[];
  isLoading = false;
  predicate = 'id';
  ascending = true;
  currentSearch = '';
  itemsPerPage = ITEMS_PER_PAGE;
  totalItems = 0;
  page = 1;

  // Form functionality
  isSaving = false;
  editForm = this.categoryFormService.createCategoryFormGroup();
  categoryTypeValues = Object.keys(CategoryType);
  categoriesSharedCollection: ICategory[] = [];
  saveErrorMessage?: string;
  isEditMode = false;
  currentCategoryId?: number;

  // UI state
  showForm = false;
  openDropdownId: number | null = null;

  // Form control getters for template convenience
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
    protected activatedRoute: ActivatedRoute,
    protected router: Router,
    protected modalService: NgbModal,
    protected alertService: AlertService,
    protected http: HttpClient
  ) {}

  ngOnInit(): void {
    this.load();
    this.loadCategoriesForDropdown();
    this.setupNameValidation();
  }

  // List methods
  load(): void {
    this.loadFromBackend().subscribe({
      next: (res: EntityArrayResponseType) => {
        this.onResponseSuccess(res);
      },
    });
  }

  navigateToPage(page = this.page): void {
    this.page = page;
    this.load();
  }

  search(query: string): void {
    this.currentSearch = query;
    this.page = 1;
    this.load();
  }

  protected loadFromBackend(): Observable<EntityArrayResponseType> {
    this.isLoading = true;
    const queryObject: any = {
      page: this.page - 1,
      size: this.itemsPerPage,
      sort: this.getSortQueryParam(),
    };
    if (this.currentSearch) {
      queryObject['name.contains'] = this.currentSearch;
    }
    return this.categoryService.query(queryObject).pipe(tap(() => (this.isLoading = false)));
  }

  protected onResponseSuccess(response: EntityArrayResponseType): void {
    this.fillComponentAttributesFromResponseHeader(response.headers);
    const dataFromBody = this.fillComponentAttributesFromResponseBody(response.body);
    this.categories = dataFromBody;
  }

  protected fillComponentAttributesFromResponseBody(data: ICategory[] | null): ICategory[] {
    return data ?? [];
  }

  protected fillComponentAttributesFromResponseHeader(headers: HttpHeaders): void {
    this.totalItems = Number(headers.get(TOTAL_COUNT_RESPONSE_HEADER));
  }

  trackId = (_index: number, item: ICategory): number => this.categoryService.getCategoryIdentifier(item);

  protected getSortQueryParam(): string[] {
    const ascendingQueryParam = this.ascending ? ASC : DESC;
    return [this.predicate + ',' + ascendingQueryParam];
  }

  delete(category: ICategory): void {
    const modalRef = this.modalService.open(CategoryDeleteDialogComponent, { size: 'lg', backdrop: 'static' });
    modalRef.componentInstance.category = category;
    modalRef.closed.subscribe(reason => {
      if (reason === 'deleted') {
        this.load();
      }
    });
  }

  toggleDropdown(categoryId: number): void {
    this.openDropdownId = this.openDropdownId === categoryId ? null : categoryId;
  }

  // Form methods
  private loadCategoriesForDropdown(): void {
    this.categoryService
      .query()
      .pipe(map((res: HttpResponse<ICategory[]>) => res.body ?? []))
      .subscribe({
        next: (categories: ICategory[]) => {
          this.categoriesSharedCollection = categories;
        },
        error: error => console.error('Error loading categories:', error),
      });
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

  createNew(): void {
    this.isEditMode = false;
    this.currentCategoryId = undefined;
    this.editForm.reset();
    this.editForm.controls.isActive.setValue(true);
    this.showForm = true;

    // Remove required validator for slug since it's not in the form
    this.editForm.get('slug')?.clearValidators();
    this.editForm.get('slug')?.updateValueAndValidity();

    // Remove required validators for audit fields since they are set by backend
    this.editForm.get('createdBy')?.clearValidators();
    this.editForm.get('createdBy')?.updateValueAndValidity();
    this.editForm.get('modifiedBy')?.clearValidators();
    this.editForm.get('modifiedBy')?.updateValueAndValidity();
  }

  edit(category: ICategory): void {
    this.isEditMode = true;
    this.currentCategoryId = category.id;
    this.categoryFormService.resetForm(this.editForm, category);
    this.showForm = true;
  }

  save(): void {
    this.isSaving = true;
    const category = this.categoryFormService.getCategory(this.editForm);

    if (this.isEditMode && this.currentCategoryId) {
      // Update existing category
      this.categoryService
        .update(category as ICategory)
        .pipe(finalize(() => (this.isSaving = false)))
        .subscribe({
          next: () => this.onSaveSuccess(),
          error: () => this.onSaveError(),
        });
    } else {
      // Create new category
      const toCreate = { ...category, id: null } as any;
      this.categoryService
        .createAdmin(toCreate)
        .pipe(finalize(() => (this.isSaving = false)))
        .subscribe({
          next: () => this.onSaveSuccess(),
          error: () => this.onSaveError(),
        });
    }
  }

  protected onSaveSuccess(): void {
    const message = this.isEditMode ? 'Category updated successfully!' : 'Category created successfully!';
    this.alertService.addAlert({ type: 'success', message });
    this.showForm = false;
    this.load();
  }

  protected onSaveError(): void {
    // placeholder for error handling
  }

  cancel(): void {
    this.showForm = false;
  }

  // Navigation methods
  goHome(): void {
    this.router.navigate([ECOM_VENDOR_SIGNIN_ROUTES.DASHBOARD]);
  }

  goBack(): void {
    this.router.navigate(['../'], { relativeTo: this.activatedRoute });
  }
}
