import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ICategory, NewCategory } from '../category.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ICategory for edit and NewCategoryFormGroupInput for create.
 */
type CategoryFormGroupInput = ICategory | PartialWithRequiredKeyOf<NewCategory>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ICategory | NewCategory> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type CategoryFormRawValue = FormValueOf<ICategory>;

type NewCategoryFormRawValue = FormValueOf<NewCategory>;

type CategoryFormDefaults = Pick<NewCategory, 'id' | 'isActive' | 'createdDate' | 'modifiedDate'>;

type CategoryFormGroupContent = {
  id: FormControl<CategoryFormRawValue['id'] | NewCategory['id']>;
  name: FormControl<CategoryFormRawValue['name']>;
  description: FormControl<CategoryFormRawValue['description']>;
  slug: FormControl<CategoryFormRawValue['slug']>;
  image: FormControl<CategoryFormRawValue['image']>;
  icon: FormControl<CategoryFormRawValue['icon']>;
  isActive: FormControl<CategoryFormRawValue['isActive']>;
  sortOrder: FormControl<CategoryFormRawValue['sortOrder']>;
  metaTitle: FormControl<CategoryFormRawValue['metaTitle']>;
  metaDescription: FormControl<CategoryFormRawValue['metaDescription']>;
  metaKeywords: FormControl<CategoryFormRawValue['metaKeywords']>;
  level: FormControl<CategoryFormRawValue['level']>;
  path: FormControl<CategoryFormRawValue['path']>;
  categoryType: FormControl<CategoryFormRawValue['categoryType']>;
  status: FormControl<CategoryFormRawValue['status']>;
  createdDate: FormControl<CategoryFormRawValue['createdDate']>;
  modifiedDate: FormControl<CategoryFormRawValue['modifiedDate']>;
  createdBy: FormControl<CategoryFormRawValue['createdBy']>;
  modifiedBy: FormControl<CategoryFormRawValue['modifiedBy']>;
  parent: FormControl<CategoryFormRawValue['parent']>;
};

export type CategoryFormGroup = FormGroup<CategoryFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class CategoryFormService {
  createCategoryFormGroup(category: CategoryFormGroupInput = { id: null }): CategoryFormGroup {
    const categoryRawValue = this.convertCategoryToCategoryRawValue({
      ...this.getFormDefaults(),
      ...category,
    });
    return new FormGroup<CategoryFormGroupContent>({
      id: new FormControl(
        { value: categoryRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      name: new FormControl(categoryRawValue.name, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      description: new FormControl(categoryRawValue.description, {
        validators: [Validators.required, Validators.maxLength(500)],
      }),
      slug: new FormControl(categoryRawValue.slug, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      image: new FormControl(categoryRawValue.image),
      icon: new FormControl(categoryRawValue.icon),
      isActive: new FormControl(categoryRawValue.isActive, {
        validators: [Validators.required],
      }),
      sortOrder: new FormControl(categoryRawValue.sortOrder),
      metaTitle: new FormControl(categoryRawValue.metaTitle, {
        validators: [Validators.maxLength(160)],
      }),
      metaDescription: new FormControl(categoryRawValue.metaDescription, {
        validators: [Validators.maxLength(320)],
      }),
      metaKeywords: new FormControl(categoryRawValue.metaKeywords, {
        validators: [Validators.maxLength(500)],
      }),
      level: new FormControl(categoryRawValue.level),
      path: new FormControl(categoryRawValue.path),
      categoryType: new FormControl(categoryRawValue.categoryType, {
        validators: [Validators.required],
      }),
      status: new FormControl(categoryRawValue.status),
      createdDate: new FormControl(categoryRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(categoryRawValue.modifiedDate),
      createdBy: new FormControl(categoryRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(categoryRawValue.modifiedBy),
      parent: new FormControl(categoryRawValue.parent),
    });
  }

  getCategory(form: CategoryFormGroup): ICategory | NewCategory {
    return this.convertCategoryRawValueToCategory(form.getRawValue() as CategoryFormRawValue | NewCategoryFormRawValue);
  }

  resetForm(form: CategoryFormGroup, category: CategoryFormGroupInput): void {
    const categoryRawValue = this.convertCategoryToCategoryRawValue({ ...this.getFormDefaults(), ...category });
    form.reset(
      {
        ...categoryRawValue,
        id: { value: categoryRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): CategoryFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isActive: false,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertCategoryRawValueToCategory(rawCategory: CategoryFormRawValue | NewCategoryFormRawValue): ICategory | NewCategory {
    return {
      ...rawCategory,
      createdDate: dayjs(rawCategory.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawCategory.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertCategoryToCategoryRawValue(
    category: ICategory | (Partial<NewCategory> & CategoryFormDefaults)
  ): CategoryFormRawValue | PartialWithRequiredKeyOf<NewCategoryFormRawValue> {
    return {
      ...category,
      createdDate: category.createdDate ? category.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: category.modifiedDate ? category.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
