import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { PaymentMethodTypeFormService, PaymentMethodTypeFormGroup } from './payment-method-type-form.service';
import { IPaymentMethodType } from '../payment-method-type.model';
import { PaymentMethodTypeService } from '../service/payment-method-type.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IPaymentCategory } from 'app/entities/payment-category/payment-category.model';
import { PaymentCategoryService } from 'app/entities/payment-category/service/payment-category.service';
import { ISecurityLevel } from 'app/entities/security-level/security-level.model';
import { SecurityLevelService } from 'app/entities/security-level/service/security-level.service';

@Component({
  selector: 'sys-payment-method-type-update',
  templateUrl: './payment-method-type-update.component.html',
})
export class PaymentMethodTypeUpdateComponent implements OnInit {
  isSaving = false;
  paymentMethodType: IPaymentMethodType | null = null;

  usersSharedCollection: IUser[] = [];
  paymentCategoriesSharedCollection: IPaymentCategory[] = [];
  securityLevelsSharedCollection: ISecurityLevel[] = [];

  editForm: PaymentMethodTypeFormGroup = this.paymentMethodTypeFormService.createPaymentMethodTypeFormGroup();

  constructor(
    protected paymentMethodTypeService: PaymentMethodTypeService,
    protected paymentMethodTypeFormService: PaymentMethodTypeFormService,
    protected userService: UserService,
    protected paymentCategoryService: PaymentCategoryService,
    protected securityLevelService: SecurityLevelService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  comparePaymentCategory = (o1: IPaymentCategory | null, o2: IPaymentCategory | null): boolean =>
    this.paymentCategoryService.comparePaymentCategory(o1, o2);

  compareSecurityLevel = (o1: ISecurityLevel | null, o2: ISecurityLevel | null): boolean =>
    this.securityLevelService.compareSecurityLevel(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ paymentMethodType }) => {
      this.paymentMethodType = paymentMethodType;
      if (paymentMethodType) {
        this.updateForm(paymentMethodType);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const paymentMethodType = this.paymentMethodTypeFormService.getPaymentMethodType(this.editForm);
    if (paymentMethodType.id !== null) {
      this.subscribeToSaveResponse(this.paymentMethodTypeService.update(paymentMethodType));
    } else {
      this.subscribeToSaveResponse(this.paymentMethodTypeService.create(paymentMethodType));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IPaymentMethodType>>): void {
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

  protected updateForm(paymentMethodType: IPaymentMethodType): void {
    this.paymentMethodType = paymentMethodType;
    this.paymentMethodTypeFormService.resetForm(this.editForm, paymentMethodType);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      paymentMethodType.createdBy,
      paymentMethodType.modifiedBy
    );
    this.paymentCategoriesSharedCollection = this.paymentCategoryService.addPaymentCategoryToCollectionIfMissing<IPaymentCategory>(
      this.paymentCategoriesSharedCollection,
      paymentMethodType.category
    );
    this.securityLevelsSharedCollection = this.securityLevelService.addSecurityLevelToCollectionIfMissing<ISecurityLevel>(
      this.securityLevelsSharedCollection,
      paymentMethodType.securityLevel
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.paymentMethodType?.createdBy, this.paymentMethodType?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.paymentCategoryService
      .query()
      .pipe(map((res: HttpResponse<IPaymentCategory[]>) => res.body ?? []))
      .pipe(
        map((paymentCategories: IPaymentCategory[]) =>
          this.paymentCategoryService.addPaymentCategoryToCollectionIfMissing<IPaymentCategory>(
            paymentCategories,
            this.paymentMethodType?.category
          )
        )
      )
      .subscribe((paymentCategories: IPaymentCategory[]) => (this.paymentCategoriesSharedCollection = paymentCategories));

    this.securityLevelService
      .query()
      .pipe(map((res: HttpResponse<ISecurityLevel[]>) => res.body ?? []))
      .pipe(
        map((securityLevels: ISecurityLevel[]) =>
          this.securityLevelService.addSecurityLevelToCollectionIfMissing<ISecurityLevel>(
            securityLevels,
            this.paymentMethodType?.securityLevel
          )
        )
      )
      .subscribe((securityLevels: ISecurityLevel[]) => (this.securityLevelsSharedCollection = securityLevels));
  }
}
